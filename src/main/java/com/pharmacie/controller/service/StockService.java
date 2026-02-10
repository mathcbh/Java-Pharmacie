package com.pharmacie.controller.service;

import com.pharmacie.exception.DroitsInsuffisantsException;
import com.pharmacie.model.SecurityContext;
import com.pharmacie.model.Stock;
import com.pharmacie.model.dao.StockDao;
import com.pharmacie.util.SecurityUtils;

import com.pharmacie.util.DateFormatConstants;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

/**
 * Service de gestion du stock.
 */
public class StockService {

    private StockDao stockDao;

    public StockService() {
        this.stockDao = new StockDao();
    }

    public boolean creerStock(Stock stock) throws SQLException, DroitsInsuffisantsException {
        SecurityUtils.verifierDroitsPharmacien(SecurityContext.STOCK);
        return stockDao.creer(stock);
    }

    public boolean modifierStock(Stock stock) throws SQLException, DroitsInsuffisantsException {
        SecurityUtils.verifierDroitsPharmacien(SecurityContext.STOCK);
        return stockDao.modifier(stock);
    }

    public boolean supprimerStock(Integer id) throws SQLException, DroitsInsuffisantsException {
        SecurityUtils.verifierDroitsPharmacien(SecurityContext.STOCK);
        return stockDao.supprimer(id);
    }

    public List<Stock> listerStock() throws SQLException {
        return stockDao.listerTous();
    }

    public Stock trouverStockParId(Integer id) throws SQLException {
        return stockDao.trouverParId(id);
    }

    /** Filtre les stocks dont la quantité est sous le seuil minimum. */
    public List<Stock> listerStocksBas() throws SQLException {
        List<Stock> stocksBas = new ArrayList<Stock>(stockDao.listerTous());
        Iterator<Stock> it = stocksBas.iterator();
        while (it.hasNext()) {
            Stock stock = it.next();
            if (stock.getQuantite() > stock.getSeuilMinimum()) {
                it.remove();
            }
        }
        return stocksBas;
    }

    /** Filtre les stocks dont la péremption est à moins de 3 mois, triés par date croissante. */
    public List<Stock> listerStocksPeremptionProche() throws SQLException {
        List<Stock> tousLesStocks = stockDao.listerTous();
        List<Stock> stocksPeremptionProche = new ArrayList<Stock>();

        Date maintenant = new Date();
        Date dansTroisMois = new Date(maintenant.getTime() + DateFormatConstants.SEUIL_PEREMPTION_MILLIS);

        for (Stock stock : tousLesStocks) {
            Date datePeremption = stock.getDatePeremption();
            if (datePeremption.before(dansTroisMois)) {
                stocksPeremptionProche.add(stock);
            }
        }

        Collections.sort(stocksPeremptionProche, new Comparator<Stock>() {
            @Override
            public int compare(Stock s1, Stock s2) {
                return s1.getDatePeremption().compareTo(s2.getDatePeremption());
            }
        });

        return stocksPeremptionProche;
    }

    public void decrementerStock(Integer stockId, int quantite) throws SQLException {
        Stock stock = stockDao.trouverParId(stockId);
        if (stock != null) {
            stock.setQuantite(stock.getQuantite() - quantite);
            stockDao.modifier(stock);
        }
    }

    public void incrementerStock(Integer stockId, int quantite) throws SQLException {
        Stock stock = stockDao.trouverParId(stockId);
        if (stock != null) {
            stock.setQuantite(stock.getQuantite() + quantite);
            stockDao.modifier(stock);
        }
    }

    public int getQuantiteTotaleDisponible(Integer medicamentId) throws SQLException {
        return stockDao.getQuantiteTotaleDisponible(medicamentId);
    }

    /** Lots non périmés triés FIFO (date de péremption croissante). */
    public List<Stock> listerStocksNonPerimes(Integer medicamentId) throws SQLException {
        return stockDao.trouverNonPerimesParMedicamentId(medicamentId);
    }

    /** Décrément FIFO : consomme les lots les plus proches de la péremption en premier. */
    public boolean decrementerStockFIFO(Integer medicamentId, int quantite) throws SQLException {
        return stockDao.decrementerQuantiteFIFO(medicamentId, quantite);
    }

    public boolean estEnAlerte(Integer medicamentId) throws SQLException {
        return stockDao.estEnAlerte(medicamentId);
    }

    public List<Stock> listerStocksParMedicament(Integer medicamentId) throws SQLException {
        return stockDao.listerParMedicamentId(medicamentId);
    }
}
