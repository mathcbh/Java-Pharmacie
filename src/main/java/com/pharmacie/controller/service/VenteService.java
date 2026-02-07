package com.pharmacie.controller.service;

import com.pharmacie.controller.service.dto.LigneVenteDto;
import com.pharmacie.controller.service.dto.VenteResultat;
import com.pharmacie.exception.MedicamentPerimeException;
import com.pharmacie.exception.OrdonnanceRequiseException;
import com.pharmacie.exception.StockInsuffisantException;
import com.pharmacie.model.LigneVente;
import com.pharmacie.model.Medicament;
import com.pharmacie.model.Vente;
import com.pharmacie.model.dao.LigneVenteDao;
import com.pharmacie.model.dao.StockDao;
import com.pharmacie.model.dao.VenteDao;
import com.pharmacie.util.DatabaseConnection;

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
     * Valide le panier avant création de la vente.
     * Vérifie: stock disponible, péremption, ordonnance.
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

        for (LigneVenteDto ligne : lignes) {
            Medicament medicament = ligne.getMedicament();

            // Vérifier ordonnance
            if (medicament.isNecessiteOrdonnance() && !surOrdonnance) {
                throw new OrdonnanceRequiseException(
                    "Le médicament \"" + medicament.getNomCommercial() + "\" nécessite une ordonnance");
            }

            // Vérifier stock disponible (exclut périmés automatiquement)
            int quantiteDisponible = stockDao.getQuantiteTotaleDisponible(medicament.getId());

            if (quantiteDisponible == 0) {
                throw new MedicamentPerimeException(
                    "Le médicament \"" + medicament.getNomCommercial() + "\" n'est pas en stock ou est périmé");
            }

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
            throws SQLException, StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException {

        // Validation préalable
        validerPanier(lignes, surOrdonnance);

        // Calcul du montant total
        double montantTotal = 0.0;
        for (LigneVenteDto ligne : lignes) {
            montantTotal = montantTotal + ligne.getSousTotal();
        }

        Connection connexion = DatabaseConnection.getInstance().getConnexion();
        VenteResultat resultat = null;

        try {
            // Démarrer la transaction
            connexion.setAutoCommit(false);

            // Créer la vente
            Vente vente = new Vente(null, new Date(), montantTotal, surOrdonnance);
            boolean venteCreee = venteDao.create(vente);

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
                ligneVenteDao.create(ligneVente);

                // Décrémenter le stock en FIFO
                stockDao.decrementerQuantiteFIFO(medicament.getId(), ligneDto.getQuantite());

                // Vérifier si le stock est maintenant sous le seuil d'alerte
                if (stockDao.isEnAlerte(medicament.getId())) {
                    resultat.addAlerteStockBas(medicament.getNomCommercial());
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
        return venteDao.findAll();
    }

    /**
     * Récupère une vente par son identifiant.
     *
     * @param id l'identifiant de la vente
     * @return la vente trouvée, ou null si aucun résultat
     * @throws SQLException erreur technique lors de la recherche
     */
    public Vente trouverVenteParId(Integer id) throws SQLException {
        return venteDao.findById(id);
    }

    /**
     * Récupère les lignes de vente pour une vente donnée.
     *
     * @param venteId l'identifiant de la vente
     * @return la liste des lignes de vente
     * @throws SQLException erreur technique lors de la récupération
     */
    public List<LigneVente> listerLignesVente(Integer venteId) throws SQLException {
        return ligneVenteDao.findByVenteId(venteId);
    }
}
