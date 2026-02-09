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
import com.pharmacie.util.DatabaseConnection;
import com.pharmacie.util.DateFormatConstants;
import com.pharmacie.util.SecurityUtils;

import java.sql.Connection;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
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
    private static final String FORMAT_DATE_PATTERN = DateFormatConstants.FORMAT_DATE_BD;

    public CommandeService() {
        this.commandeDao = new CommandeDao();
        this.ligneCommandeDao = new LigneCommandeDao();
        this.stockDao = new StockDao();
        this.medicamentDao = new MedicamentDao();
    }

    /**
     * Crée une nouvelle commande (Pharmacien only).
     *
     * @param commande la commande à créer
     * @return true si la création a réussi
     * @throws SQLException erreur technique lors de la création
     * @throws DroitsInsuffisantsException si l'utilisateur n'est pas Pharmacien
     */
    public boolean creerCommande(Commande commande)
            throws SQLException, DroitsInsuffisantsException {

        SecurityUtils.verifierDroitsPharmacien(SecurityContext.COMMANDES);

        if (commande.getDateCommande() == null) {
            commande.setDateCommande(new Date());
        }
        if (commande.getStatut() == null) {
            commande.setStatut(StatutCommande.EN_COURS.name());
        }

        return commandeDao.creer(commande);
    }

    /**
     * Crée une ligne de commande (Pharmacien only).
     *
     * @param ligneCommande la ligne de commande à créer
     * @return true si la création a réussi
     * @throws SQLException erreur technique lors de la création
     * @throws DroitsInsuffisantsException si l'utilisateur n'est pas Pharmacien
     */
    public boolean creerLigneCommande(LigneCommande ligneCommande)
            throws SQLException, DroitsInsuffisantsException {

        SecurityUtils.verifierDroitsPharmacien(SecurityContext.COMMANDES);
        return ligneCommandeDao.creer(ligneCommande);
    }

    /**
     * Met à jour une ligne de commande (Pharmacien only).
     *
     * @param ligneCommande la ligne de commande à mettre à jour
     * @return true si la mise à jour a réussi
     * @throws SQLException erreur technique lors de la mise à jour
     * @throws DroitsInsuffisantsException si l'utilisateur n'est pas Pharmacien
     */
    public boolean modifierLigneCommande(LigneCommande ligneCommande)
            throws SQLException, DroitsInsuffisantsException {

        SecurityUtils.verifierDroitsPharmacien(SecurityContext.COMMANDES);
        return ligneCommandeDao.modifier(ligneCommande);
    }

    /**
     * Supprime une ligne de commande (Pharmacien only).
     *
     * @param id l'identifiant de la ligne de commande à supprimer
     * @return true si la suppression a réussi
     * @throws SQLException erreur technique lors de la suppression
     * @throws DroitsInsuffisantsException si l'utilisateur n'est pas Pharmacien
     */
    public boolean supprimerLigneCommande(Integer id)
            throws SQLException, DroitsInsuffisantsException {

        SecurityUtils.verifierDroitsPharmacien(SecurityContext.COMMANDES);
        return ligneCommandeDao.supprimer(id);
    }

    /**
     * Réceptionne une commande et met à jour le stock (Pharmacien only).
     * Crée ou incrémente les entrées de stock selon les dates de péremption.
     *
     * @param commandeId l'identifiant de la commande
     * @param lignes la liste des lignes de commande avec quantités et dates de péremption
     * @throws SQLException erreur technique lors de la réception
     * @throws DroitsInsuffisantsException si l'utilisateur n'est pas Pharmacien
     */
    public void receptionnerCommande(Integer commandeId, List<LigneCommandeDto> lignes)
            throws SQLException, DroitsInsuffisantsException {

        SecurityUtils.verifierDroitsPharmacien(SecurityContext.COMMANDES);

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

        Connection connexion = DatabaseConnection.obtenirInstance().getConnexion();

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
     * Ajoute automatiquement des lignes de commande pour les produits en alerte de stock bas.
     * Ignore les médicaments déjà présents dans les lignes existantes.
     *
     * @param commande la commande cible
     * @param lignesExistantes les lignes déjà présentes dans la commande
     * @param stocksBas la liste des stocks en alerte
     * @return le nombre de lignes ajoutées
     * @throws SQLException erreur technique
     * @throws DroitsInsuffisantsException si l'utilisateur n'est pas Pharmacien
     */
    public int ajouterProduitsEnAlerte(Commande commande, List<LigneCommande> lignesExistantes, List<Stock> stocksBas)
            throws SQLException, DroitsInsuffisantsException {

        SecurityUtils.verifierDroitsPharmacien(SecurityContext.COMMANDES);

        int ajoutees = 0;
        for (Stock stock : stocksBas) {
            Medicament medicament = stock.getMedicament();

            boolean dejaPresent = false;
            for (LigneCommande lc : lignesExistantes) {
                if (lc.getMedicament().getId().equals(medicament.getId())) {
                    dejaPresent = true;
                    break;
                }
            }

            if (!dejaPresent) {
                int quantiteManquante = stock.getSeuilMinimum() - stock.getQuantite();
                if (quantiteManquante <= 0) {
                    quantiteManquante = stock.getSeuilMinimum();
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

    /**
     * Récupère toutes les commandes.
     *
     * @return la liste de toutes les commandes
     * @throws SQLException erreur technique lors de la récupération
     */
    public List<Commande> listerCommandes() throws SQLException {
        return commandeDao.listerTous();
    }

    /**
     * Récupère une commande par son identifiant.
     *
     * @param id l'identifiant de la commande
     * @return la commande trouvée, ou null si aucun résultat
     * @throws SQLException erreur technique lors de la recherche
     */
    public Commande trouverCommandeParId(Integer id) throws SQLException {
        return commandeDao.trouverParId(id);
    }

    /**
     * Récupère les lignes de commande pour une commande donnée.
     *
     * @param commandeId l'identifiant de la commande
     * @return la liste des lignes de commande
     * @throws SQLException erreur technique lors de la récupération
     */
    public List<LigneCommande> listerLignesCommande(Integer commandeId) throws SQLException {
        return ligneCommandeDao.trouverParCommandeId(commandeId);
    }

    /**
     * Met à jour une commande (Pharmacien only).
     *
     * @param commande la commande à mettre à jour
     * @return true si la mise à jour a réussi
     * @throws SQLException erreur technique lors de la mise à jour
     * @throws DroitsInsuffisantsException si l'utilisateur n'est pas Pharmacien
     */
    public boolean modifierCommande(Commande commande) throws SQLException, DroitsInsuffisantsException {
        SecurityUtils.verifierDroitsPharmacien(SecurityContext.COMMANDES);
        return commandeDao.modifier(commande);
    }

    /**
     * Supprime une commande (Pharmacien only).
     *
     * @param id l'identifiant de la commande à supprimer
     * @return true si la suppression a réussi
     * @throws SQLException erreur technique lors de la suppression
     * @throws DroitsInsuffisantsException si l'utilisateur n'est pas Pharmacien
     */
    public boolean supprimerCommande(Integer id) throws SQLException, DroitsInsuffisantsException {
        SecurityUtils.verifierDroitsPharmacien(SecurityContext.COMMANDES);
        return commandeDao.supprimer(id);
    }
}
