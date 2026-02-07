package com.pharmacie.controller.service;

import com.pharmacie.controller.service.dto.LigneCommandeDto;
import com.pharmacie.exception.DroitsInsuffisantsException;
import com.pharmacie.model.Commande;
import com.pharmacie.model.Fournisseur;
import com.pharmacie.model.LigneCommande;
import com.pharmacie.model.Medicament;
import com.pharmacie.model.Stock;
import com.pharmacie.model.Utilisateur;
import com.pharmacie.model.dao.CommandeDao;
import com.pharmacie.model.dao.LigneCommandeDao;
import com.pharmacie.model.dao.MedicamentDao;
import com.pharmacie.model.dao.StockDao;
import com.pharmacie.util.DatabaseConnection;
import com.pharmacie.util.SessionManager;

import java.sql.Connection;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * Service de gestion des commandes fournisseurs.
 */
public class CommandeService {

    private CommandeDao commandeDao;
    private LigneCommandeDao ligneCommandeDao;
    private StockDao stockDao;
    private MedicamentDao medicamentDao;
    private SessionManager sessionManager;
    private static final SimpleDateFormat FORMAT_DATE = new SimpleDateFormat("yyyy-MM-dd");

    public CommandeService() {
        this.commandeDao = new CommandeDao();
        this.ligneCommandeDao = new LigneCommandeDao();
        this.stockDao = new StockDao();
        this.medicamentDao = new MedicamentDao();
        this.sessionManager = SessionManager.getInstance();
    }

    /**
     * Vérifie que l'utilisateur courant est un Pharmacien.
     *
     * @throws DroitsInsuffisantsException si l'utilisateur n'est pas Pharmacien
     */
    private void verifierDroitsPharmacien() throws DroitsInsuffisantsException {
        Utilisateur utilisateur = sessionManager.getUtilisateur();

        if (utilisateur == null) {
            throw new DroitsInsuffisantsException("Vous devez être connecté");
        }

        if (!utilisateur.getRole().equals("PHARMACIEN")) {
            throw new DroitsInsuffisantsException("Seul un Pharmacien peut gérer les commandes");
        }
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

        verifierDroitsPharmacien();
        return commandeDao.create(commande);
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

        verifierDroitsPharmacien();
        return ligneCommandeDao.create(ligneCommande);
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

        verifierDroitsPharmacien();
        return ligneCommandeDao.update(ligneCommande);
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

        verifierDroitsPharmacien();
        return ligneCommandeDao.delete(id);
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

        verifierDroitsPharmacien();

        Commande commande = commandeDao.findById(commandeId);
        if (commande == null) {
            throw new IllegalArgumentException("Commande introuvable pour l'ID: " + commandeId);
        }

        if ("RECUE".equals(commande.getStatut()) || "RECEPTIONNEE".equals(commande.getStatut())) {
            throw new IllegalArgumentException("La commande a déjà été réceptionnée");
        }

        if (lignes == null || lignes.isEmpty()) {
            throw new IllegalArgumentException("Aucune ligne de réception fournie");
        }

        Connection connexion = DatabaseConnection.getInstance().getConnexion();

        try {
            connexion.setAutoCommit(false);

            // Mettre à jour le statut de la commande
            commande.setDateReception(new Date());
            commande.setStatut("RECUE");
            commandeDao.update(commande);

            // Ajouter/incrémenter le stock pour chaque ligne
            for (LigneCommandeDto ligneDto : lignes) {
                Medicament medicament = medicamentDao.findById(ligneDto.getMedicamentId());
                if (medicament == null) {
                    throw new IllegalArgumentException("Médicament introuvable: " + ligneDto.getMedicamentId());
                }

                Date datePeremption = ligneDto.getDatePeremption();
                String newDateStr = FORMAT_DATE.format(datePeremption);

                // Chercher un stock existant avec la même date de péremption
                List<Stock> existingStocks = stockDao.findAllByMedicamentId(medicament.getId());
                boolean found = false;

                for (Stock existing : existingStocks) {
                    String existingDateStr = FORMAT_DATE.format(existing.getDatePeremption());
                    if (existingDateStr.equals(newDateStr)) {
                        // Incrémenter le stock existant
                        stockDao.incrementerQuantite(existing.getId(), ligneDto.getQuantite());
                        found = true;
                        break;
                    }
                }

                if (!found) {
                    // Créer une nouvelle entrée de stock
                    Stock newStock = new Stock(
                        null,
                        medicament,
                        ligneDto.getQuantite(),
                        ligneDto.getSeuilMinimum(),
                        datePeremption
                    );
                    stockDao.create(newStock);
                }
            }

            connexion.commit();

        } catch (SQLException e) {
            try {
                connexion.rollback();
            } catch (SQLException ex) {
                // Ignorer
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
     * Récupère toutes les commandes.
     *
     * @return la liste de toutes les commandes
     * @throws SQLException erreur technique lors de la récupération
     */
    public List<Commande> listerCommandes() throws SQLException {
        return commandeDao.findAll();
    }

    /**
     * Récupère une commande par son identifiant.
     *
     * @param id l'identifiant de la commande
     * @return la commande trouvée, ou null si aucun résultat
     * @throws SQLException erreur technique lors de la recherche
     */
    public Commande trouverCommandeParId(Integer id) throws SQLException {
        return commandeDao.findById(id);
    }

    /**
     * Récupère les lignes de commande pour une commande donnée.
     *
     * @param commandeId l'identifiant de la commande
     * @return la liste des lignes de commande
     * @throws SQLException erreur technique lors de la récupération
     */
    public List<LigneCommande> listerLignesCommande(Integer commandeId) throws SQLException {
        return ligneCommandeDao.findByCommandeId(commandeId);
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
        verifierDroitsPharmacien();
        return commandeDao.update(commande);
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
        verifierDroitsPharmacien();
        return commandeDao.delete(id);
    }
}
