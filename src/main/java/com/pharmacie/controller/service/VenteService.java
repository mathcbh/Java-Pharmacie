package com.pharmacie.controller.service;

import com.pharmacie.controller.service.dto.LigneVenteDto;
import com.pharmacie.controller.service.dto.VenteResultat;
import com.pharmacie.controller.service.validation.OrdonnanceHandler;
import com.pharmacie.controller.service.validation.PeremptionHandler;
import com.pharmacie.controller.service.validation.StockHandler;
import com.pharmacie.controller.service.validation.ValidationHandler;
import com.pharmacie.exception.MedicamentPerimeException;
import com.pharmacie.exception.OrdonnanceRequiseException;
import com.pharmacie.exception.StockInsuffisantException;
import com.pharmacie.model.LigneVente;
import com.pharmacie.model.Medicament;
import com.pharmacie.model.Stock;
import com.pharmacie.model.Vente;
import com.pharmacie.model.dao.LigneVenteDao;
import com.pharmacie.model.dao.StockDao;
import com.pharmacie.model.dao.VenteDao;
import com.pharmacie.exception.AuthentificationException;
import com.pharmacie.util.DatabaseConnection;
import com.pharmacie.util.SessionManager;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

/**
 * Service de gestion des ventes.
 * Contient la logique métier pour la création et validation des ventes.
 */
public class VenteService {

    private VenteDao venteDao;
    private LigneVenteDao ligneVenteDao;
    private StockDao stockDao;

    public VenteService() {
        this.venteDao = new VenteDao();
        this.ligneVenteDao = new LigneVenteDao();
        this.stockDao = new StockDao();
    }

    /**
     * Crée la chaîne de validation : Ordonnance → Péremption → Stock.
     *
     * @return le premier handler de la chaîne
     */
    private ValidationHandler creerChaineValidation() {
        ValidationHandler ordonnanceHandler = new OrdonnanceHandler();
        ValidationHandler peremptionHandler = new PeremptionHandler();
        ValidationHandler stockHandler = new StockHandler();

        ordonnanceHandler.setSuivant(peremptionHandler).setSuivant(stockHandler);

        return ordonnanceHandler;
    }

    /**
     * Valide le panier avant création de la vente.
     * Utilise la chaîne de responsabilité (CoR) pour valider chaque lot de stock.
     *
     * @param lignes les lignes du panier
     * @param surOrdonnance true si une ordonnance est présentée
     * @throws StockInsuffisantException si le stock est insuffisant
     * @throws MedicamentPerimeException si un médicament est périmé
     * @throws OrdonnanceRequiseException si une ordonnance est requise
     * @throws SQLException erreur technique
     */
    public void validerPanier(List<LigneVenteDto> lignes, boolean surOrdonnance)
            throws SQLException, StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException {

        if (lignes == null || lignes.isEmpty()) {
            throw new IllegalArgumentException("Le panier est vide");
        }

        ValidationHandler chaineValidation = creerChaineValidation();

        for (LigneVenteDto ligne : lignes) {
            Medicament medicament = ligne.getMedicament();

            // Récupérer les stocks non périmés via le DAO
            List<Stock> stocksNonPerimes = stockDao.trouverNonPerimesParMedicamentId(medicament.getId());

            if (stocksNonPerimes.isEmpty()) {
                throw new MedicamentPerimeException(
                    "Le médicament \"" + medicament.getNomCommercial() + "\" n'est pas en stock ou est périmé");
            }

            // Valider chaque lot via la chaîne et accumuler la quantité disponible
            int quantiteDisponible = 0;
            for (Stock stock : stocksNonPerimes) {
                chaineValidation.valider(stock, ligne.getQuantite(), surOrdonnance);
                quantiteDisponible += stock.getQuantite();
            }

            // Vérifier que le total couvre la demande
            if (quantiteDisponible < ligne.getQuantite()) {
                throw new StockInsuffisantException(
                    "Stock insuffisant pour \"" + medicament.getNomCommercial() +
                    "\". Disponible: " + quantiteDisponible + ", Demandé: " + ligne.getQuantite());
            }
        }
    }

    /**
     * Crée une nouvelle vente avec validation et gestion transactionnelle.
     * Utilise FIFO pour le décrément du stock.
     *
     * @param lignes les lignes du panier
     * @param surOrdonnance true si une ordonnance est présentée
     * @return le résultat de la vente avec alertes éventuelles
     * @throws SQLException erreur technique
     * @throws StockInsuffisantException si le stock est insuffisant
     * @throws MedicamentPerimeException si un médicament est périmé
     * @throws OrdonnanceRequiseException si une ordonnance est requise
     */
    public VenteResultat creerVente(List<LigneVenteDto> lignes, boolean surOrdonnance)
            throws SQLException, StockInsuffisantException, MedicamentPerimeException,
                   OrdonnanceRequiseException, AuthentificationException {

        // Vérifier que l'utilisateur est connecté
        if (!SessionManager.obtenirInstance().estConnecte()) {
            throw new AuthentificationException("Vous devez être connecté pour effectuer une vente");
        }

        // Validation préalable
        validerPanier(lignes, surOrdonnance);

        // Calcul du montant total
        double montantTotal = 0.0;
        for (LigneVenteDto ligne : lignes) {
            montantTotal = montantTotal + ligne.getSousTotal();
        }

        Connection connexion = DatabaseConnection.obtenirInstance().getConnexion();
        VenteResultat resultat = null;

        try {
            // Démarrer la transaction
            connexion.setAutoCommit(false);

            // Créer la vente
            Vente vente = new Vente(null, new Date(), montantTotal, surOrdonnance);
            boolean venteCreee = venteDao.creer(vente);

            if (!venteCreee) {
                throw new SQLException("Échec de la création de la vente");
            }

            resultat = new VenteResultat(vente);

            // Créer les lignes et décrémenter le stock
            for (LigneVenteDto ligneDto : lignes) {
                Medicament medicament = ligneDto.getMedicament();

                // Créer la ligne de vente
                LigneVente ligneVente = new LigneVente(
                    null,
                    vente,
                    medicament,
                    ligneDto.getQuantite(),
                    ligneDto.getPrixUnitaire(),
                    ligneDto.getSousTotal()
                );
                ligneVenteDao.creer(ligneVente);

                // Décrémenter le stock en FIFO
                boolean decrementOk = stockDao.decrementerQuantiteFIFO(medicament.getId(), ligneDto.getQuantite());
                if (!decrementOk) {
                    throw new StockInsuffisantException(
                        "Échec du décrément FIFO pour \"" + medicament.getNomCommercial() + "\"");
                }

                // Vérifier si le stock est maintenant sous le seuil d'alerte
                if (stockDao.estEnAlerte(medicament.getId())) {
                    resultat.ajouterAlerteStockBas(medicament.getNomCommercial());
                }
            }

            // Valider la transaction
            connexion.commit();

            return resultat;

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
     * Récupère toutes les ventes.
     *
     * @return la liste de toutes les ventes
     * @throws SQLException erreur technique lors de la récupération
     */
    public List<Vente> listerVentes() throws SQLException {
        return venteDao.listerTous();
    }

    /**
     * Récupère une vente par son identifiant.
     *
     * @param id l'identifiant de la vente
     * @return la vente trouvée, ou null si aucun résultat
     * @throws SQLException erreur technique lors de la recherche
     */
    public Vente trouverVenteParId(Integer id) throws SQLException {
        return venteDao.trouverParId(id);
    }

    /**
     * Récupère les lignes de vente pour une vente donnée.
     *
     * @param venteId l'identifiant de la vente
     * @return la liste des lignes de vente
     * @throws SQLException erreur technique lors de la récupération
     */
    public List<LigneVente> listerLignesVente(Integer venteId) throws SQLException {
        return ligneVenteDao.trouverParVenteId(venteId);
    }
}
