package com.pharmacie.controller.service;

import com.pharmacie.controller.service.dto.LigneCommandeDto;
import com.pharmacie.exception.DroitsInsuffisantsException;
import com.pharmacie.model.Commande;
import com.pharmacie.model.SecurityContext;
import com.pharmacie.model.StatutCommande;
import com.pharmacie.model.Fournisseur;
import com.pharmacie.model.LigneCommande;
import com.pharmacie.model.Medicament;
import com.pharmacie.model.Stock;
import com.pharmacie.model.dao.CommandeDao;
import com.pharmacie.model.dao.LigneCommandeDao;
import com.pharmacie.model.dao.MedicamentDao;
import com.pharmacie.model.dao.StockDao;
import com.pharmacie.util.ConnexionUtils;
import com.pharmacie.util.DateFormatUtils;
import com.pharmacie.util.SecuriteUtils;

import java.sql.Connection;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Service de gestion des commandes fournisseurs.
 */
public class CommandeService {

    private CommandeDao commandeDao;
    private LigneCommandeDao ligneCommandeDao;
    private StockDao stockDao;
    private MedicamentDao medicamentDao;
    private static final String FORMAT_DATE_PATTERN = DateFormatUtils.FORMAT_DATE_BD;

    public CommandeService() {
        this.commandeDao = new CommandeDao();
        this.ligneCommandeDao = new LigneCommandeDao();
        this.stockDao = new StockDao();
        this.medicamentDao = new MedicamentDao();
    }

    /** Applique les valeurs par défaut (date, statut EN_COURS) si absentes. */
    public boolean creerCommande(Commande commande)
            throws SQLException, DroitsInsuffisantsException {

        SecuriteUtils.verifierDroitsPharmacien(SecurityContext.COMMANDES);

        if (commande.getDateCommande() == null) {
            commande.setDateCommande(new Date());
        }
        if (commande.getStatut() == null) {
            commande.setStatut(StatutCommande.EN_COURS.name());
        }

        return commandeDao.creer(commande);
    }

    public boolean creerLigneCommande(LigneCommande ligneCommande)
            throws SQLException, DroitsInsuffisantsException {

        SecuriteUtils.verifierDroitsPharmacien(SecurityContext.COMMANDES);
        return ligneCommandeDao.creer(ligneCommande);
    }

    public boolean modifierLigneCommande(LigneCommande ligneCommande)
            throws SQLException, DroitsInsuffisantsException {

        SecuriteUtils.verifierDroitsPharmacien(SecurityContext.COMMANDES);
        return ligneCommandeDao.modifier(ligneCommande);
    }

    public boolean supprimerLigneCommande(Integer id)
            throws SQLException, DroitsInsuffisantsException {

        SecuriteUtils.verifierDroitsPharmacien(SecurityContext.COMMANDES);
        return ligneCommandeDao.supprimer(id);
    }

    /**
     * Réceptionne une commande dans une transaction.
     * Crée ou incrémente les entrées de stock selon les dates de péremption
     * (lookup par HashMap pour regrouper les lots de même date).
     * Rejette les commandes déjà reçues ou annulées.
     */
    public void receptionnerCommande(Integer commandeId, List<LigneCommandeDto> lignes)
            throws SQLException, DroitsInsuffisantsException {

        SecuriteUtils.verifierDroitsPharmacien(SecurityContext.COMMANDES);

        Commande commande = commandeDao.trouverParId(commandeId);
        if (commande == null) {
            throw new IllegalArgumentException("Commande introuvable pour l'ID: " + commandeId);
        }

        if (StatutCommande.RECUE.name().equals(commande.getStatut())) {
            throw new IllegalArgumentException("La commande a déjà été réceptionnée");
        }

        if (StatutCommande.ANNULEE.name().equals(commande.getStatut())) {
            throw new IllegalArgumentException("Impossible de réceptionner une commande annulée");
        }

        if (lignes == null || lignes.isEmpty()) {
            throw new IllegalArgumentException("Aucune ligne de réception fournie");
        }

        Connection connexion = ConnexionUtils.obtenirInstance().getConnexion();

        try {
            connexion.setAutoCommit(false);

            // Mettre à jour le statut de la commande
            commande.setDateReception(new Date());
            commande.setStatut(StatutCommande.RECUE.name());
            commandeDao.modifier(commande);

            // Ajouter/incrémenter le stock pour chaque ligne
            SimpleDateFormat formatDate = new SimpleDateFormat(FORMAT_DATE_PATTERN);

            for (LigneCommandeDto ligneDto : lignes) {
                Medicament medicament = medicamentDao.trouverParId(ligneDto.getMedicamentId());
                if (medicament == null) {
                    throw new IllegalArgumentException("Médicament introuvable: " + ligneDto.getMedicamentId());
                }

                Date datePeremption = ligneDto.getDatePeremption();
                String newDateStr = formatDate.format(datePeremption);

                // Chercher un stock existant avec la même date de péremption (lookup par HashMap O(1))
                List<Stock> existingStocks = stockDao.listerParMedicamentId(medicament.getId());
                Map<String, Stock> stockParDate = new HashMap<String, Stock>();
                for (Stock existing : existingStocks) {
                    stockParDate.put(formatDate.format(existing.getDatePeremption()), existing);
                }
                Stock existant = stockParDate.get(newDateStr);
                if (existant != null) {
                    stockDao.incrementerQuantite(existant.getId(), ligneDto.getQuantite());
                } else {
                    // Créer une nouvelle entrée de stock
                    Stock newStock = new Stock(
                        null,
                        medicament,
                        ligneDto.getQuantite(),
                        ligneDto.getSeuilMinimum(),
                        datePeremption
                    );
                    stockDao.creer(newStock);
                }
            }

            connexion.commit();

        } catch (SQLException e) {
            try {
                connexion.rollback();
            } catch (SQLException ex) {
                // Ignorer l'erreur de rollback
            }
            throw e;
        } catch (RuntimeException e) {
            try {
                connexion.rollback();
            } catch (SQLException ex) {
                // Ignorer l'erreur de rollback
            }
            throw e;
        } finally {
            try {
                connexion.setAutoCommit(true);
            } catch (SQLException e) {
                // Ignorer
            }
        }
    }

    /**
     * Ajoute des lignes de commande pour les produits en alerte de stock bas.
     * Ignore les médicaments déjà présents dans les lignes existantes.
     * @return le nombre de lignes ajoutées
     */
    public int ajouterProduitsEnAlerte(Commande commande, List<LigneCommande> lignesExistantes, List<Stock> stocksBas)
            throws SQLException, DroitsInsuffisantsException {

        SecuriteUtils.verifierDroitsPharmacien(SecurityContext.COMMANDES);

        // Agréger par médicament
        Map<Integer, Integer> quantiteTotale = new HashMap<Integer, Integer>();
        Map<Integer, Integer> seuilMax = new HashMap<Integer, Integer>();
        Map<Integer, Medicament> medicaments = new LinkedHashMap<Integer, Medicament>();

        for (Stock stock : stocksBas) {
            int medId = stock.getMedicament().getId();
            Integer ancienneQuantite = quantiteTotale.get(medId);
            quantiteTotale.put(medId, (ancienneQuantite != null ? ancienneQuantite : 0) + stock.getQuantite());
            Integer ancienSeuil = seuilMax.get(medId);
            seuilMax.put(medId, Math.max(ancienSeuil != null ? ancienSeuil : 0, stock.getSeuilMinimum()));
            if (!medicaments.containsKey(medId)) {
                medicaments.put(medId, stock.getMedicament());
            }
        }

        int ajoutees = 0;
        for (Map.Entry<Integer, Medicament> entry : medicaments.entrySet()) {
            int medId = entry.getKey();
            Medicament medicament = entry.getValue();

            boolean dejaPresent = false;
            for (LigneCommande lc : lignesExistantes) {
                if (lc.getMedicament().getId().equals(medId)) {
                    dejaPresent = true;
                    break;
                }
            }

            if (!dejaPresent) {
                int quantiteManquante = seuilMax.get(medId) - quantiteTotale.get(medId);
                if (quantiteManquante <= 0) {
                    quantiteManquante = seuilMax.get(medId);
                }

                LigneCommande ligne = new LigneCommande();
                ligne.setCommande(commande);
                ligne.setMedicament(medicament);
                ligne.setQuantite(quantiteManquante);
                ligne.setPrixAchat(medicament.getPrixPublic() * 0.7);

                ligneCommandeDao.creer(ligne);
                ajoutees++;
            }
        }
        return ajoutees;
    }

    public List<Commande> listerCommandes() throws SQLException {
        return commandeDao.listerTous();
    }

    public Commande trouverCommandeParId(Integer id) throws SQLException {
        return commandeDao.trouverParId(id);
    }

    public List<LigneCommande> listerLignesCommande(Integer commandeId) throws SQLException {
        return ligneCommandeDao.trouverParCommandeId(commandeId);
    }

    public boolean modifierCommande(Commande commande) throws SQLException, DroitsInsuffisantsException {
        SecuriteUtils.verifierDroitsPharmacien(SecurityContext.COMMANDES);
        return commandeDao.modifier(commande);
    }

    public boolean supprimerCommande(Integer id) throws SQLException, DroitsInsuffisantsException {
        SecuriteUtils.verifierDroitsPharmacien(SecurityContext.COMMANDES);
        return commandeDao.supprimer(id);
    }
}
