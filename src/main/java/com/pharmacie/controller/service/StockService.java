package com.pharmacie.controller.service;

import com.pharmacie.exception.DroitsInsuffisantsException;
import com.pharmacie.model.Stock;
import com.pharmacie.model.Utilisateur;
import com.pharmacie.model.dao.StockDao;
import com.pharmacie.util.SessionManager;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Service de gestion du stock.
 */
public class StockService {

    private StockDao stockDao;
    private SessionManager sessionManager;

    public StockService() {
        this.stockDao = new StockDao();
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
            throw new DroitsInsuffisantsException("Seul un Pharmacien peut modifier le stock");
        }
    }

    /**
     * Crée une nouvelle entrée de stock (Pharmacien only).
     *
     * @param stock l'entrée de stock à créer
     * @return true si la création a réussi
     * @throws SQLException erreur technique lors de la création
     * @throws DroitsInsuffisantsException si l'utilisateur n'est pas Pharmacien
     */
    public boolean creerStock(Stock stock) throws SQLException, DroitsInsuffisantsException {
        verifierDroitsPharmacien();
        return stockDao.create(stock);
    }

    /**
     * Met à jour une entrée de stock (Pharmacien only).
     *
     * @param stock l'entrée de stock à mettre à jour
     * @return true si la mise à jour a réussi
     * @throws SQLException erreur technique lors de la mise à jour
     * @throws DroitsInsuffisantsException si l'utilisateur n'est pas Pharmacien
     */
    public boolean modifierStock(Stock stock) throws SQLException, DroitsInsuffisantsException {
        verifierDroitsPharmacien();
        return stockDao.update(stock);
    }

    /**
     * Supprime une entrée de stock (Pharmacien only).
     *
     * @param id l'identifiant de l'entrée de stock à supprimer
     * @return true si la suppression a réussi
     * @throws SQLException erreur technique lors de la suppression
     * @throws DroitsInsuffisantsException si l'utilisateur n'est pas Pharmacien
     */
    public boolean supprimerStock(Integer id) throws SQLException, DroitsInsuffisantsException {
        verifierDroitsPharmacien();
        return stockDao.delete(id);
    }

    /**
     * Récupère toutes les entrées de stock.
     *
     * @return la liste de toutes les entrées de stock
     * @throws SQLException erreur technique lors de la récupération
     */
    public List<Stock> listerStock() throws SQLException {
        return stockDao.findAll();
    }

    /**
     * Récupère une entrée de stock par son identifiant.
     *
     * @param id l'identifiant de l'entrée de stock
     * @return l'entrée de stock trouvée, ou null si aucun résultat
     * @throws SQLException erreur technique lors de la recherche
     */
    public Stock trouverStockParId(Integer id) throws SQLException {
        return stockDao.findById(id);
    }

    /**
     * Récupère les stocks avec quantité inférieure au seuil minimum.
     *
     * @return la liste des stocks en alerte
     * @throws SQLException erreur technique lors de la récupération
     */
    public List<Stock> listerStocksBas() throws SQLException {
        List<Stock> tousLesStocks = stockDao.findAll();
        List<Stock> stocksBas = new ArrayList<Stock>();

        for (Stock stock : tousLesStocks) {
            if (stock.getQuantite() < stock.getSeuilMinimum()) {
                stocksBas.add(stock);
            }
        }

        return stocksBas;
    }

    /**
     * Récupère les stocks dont la date de péremption est inférieure à 3 mois.
     *
     * @return la liste des stocks bientôt périmés
     * @throws SQLException erreur technique lors de la récupération
     */
    public List<Stock> listerStocksPeremptionProche() throws SQLException {
        List<Stock> tousLesStocks = stockDao.findAll();
        List<Stock> stocksPeremptionProche = new ArrayList<Stock>();

        Date maintenant = new Date();
        long troismoisEnMillis = 90L * 24L * 60L * 60L * 1000L;
        Date dansTroisMois = new Date(maintenant.getTime() + troismoisEnMillis);

        for (Stock stock : tousLesStocks) {
            Date datePeremption = stock.getDatePeremption();
            if (datePeremption.before(dansTroisMois)) {
                stocksPeremptionProche.add(stock);
            }
        }

        return stocksPeremptionProche;
    }

    /**
     * Décrémente la quantité en stock (utilisé lors d'une vente).
     *
     * @param stockId l'identifiant de l'entrée de stock
     * @param quantite la quantité à décrémenter
     * @throws SQLException erreur technique lors de la mise à jour
     */
    public void decrementerStock(Integer stockId, int quantite) throws SQLException {
        Stock stock = stockDao.findById(stockId);
        if (stock != null) {
            stock.setQuantite(stock.getQuantite() - quantite);
            stockDao.update(stock);
        }
    }

    /**
     * Incrémente la quantité en stock (utilisé lors d'une réception de commande).
     *
     * @param stockId l'identifiant de l'entrée de stock
     * @param quantite la quantité à incrémenter
     * @throws SQLException erreur technique lors de la mise à jour
     */
    public void incrementerStock(Integer stockId, int quantite) throws SQLException {
        Stock stock = stockDao.findById(stockId);
        if (stock != null) {
            stock.setQuantite(stock.getQuantite() + quantite);
            stockDao.update(stock);
        }
    }

    /**
     * Récupère la quantité totale disponible (non périmée) pour un médicament.
     *
     * @param medicamentId l'identifiant du médicament
     * @return la quantité totale disponible
     * @throws SQLException erreur technique lors de la récupération
     */
    public int getQuantiteTotaleDisponible(Integer medicamentId) throws SQLException {
        return stockDao.getQuantiteTotaleDisponible(medicamentId);
    }

    /**
     * Récupère tous les lots non périmés pour un médicament, triés FIFO.
     *
     * @param medicamentId l'identifiant du médicament
     * @return liste des stocks triés par date de péremption croissante
     * @throws SQLException erreur technique lors de la récupération
     */
    public List<Stock> listerStocksNonPerimes(Integer medicamentId) throws SQLException {
        return stockDao.findNonPerimesByMedicamentId(medicamentId);
    }

    /**
     * Décrémente le stock en utilisant FIFO (premier périmé, premier sorti).
     *
     * @param medicamentId l'identifiant du médicament
     * @param quantite la quantité à décrémenter
     * @return true si le décrément a réussi
     * @throws SQLException erreur technique lors de la mise à jour
     */
    public boolean decrementerStockFIFO(Integer medicamentId, int quantite) throws SQLException {
        return stockDao.decrementerQuantiteFIFO(medicamentId, quantite);
    }

    /**
     * Vérifie si le stock total d'un médicament est sous le seuil d'alerte.
     *
     * @param medicamentId l'identifiant du médicament
     * @return true si le stock est en alerte
     * @throws SQLException erreur technique lors de la vérification
     */
    public boolean isEnAlerte(Integer medicamentId) throws SQLException {
        return stockDao.isEnAlerte(medicamentId);
    }

    /**
     * Récupère tous les lots pour un médicament.
     *
     * @param medicamentId l'identifiant du médicament
     * @return liste des stocks
     * @throws SQLException erreur technique lors de la récupération
     */
    public List<Stock> listerStocksParMedicament(Integer medicamentId) throws SQLException {
        return stockDao.findAllByMedicamentId(medicamentId);
    }
}
