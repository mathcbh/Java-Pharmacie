package com.pharmacie.controller.service;

import com.pharmacie.exception.DroitsInsuffisantsException;
import com.pharmacie.model.SecurityContext;
import com.pharmacie.model.Stock;
import com.pharmacie.model.StockResume;
import com.pharmacie.model.dao.StockDao;
import com.pharmacie.util.SecuriteUtils;

import com.pharmacie.util.DateFormatUtils;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Service de gestion du stock.
 */
public class StockService {

    private StockDao stockDao;

    public StockService() {
        this.stockDao = new StockDao();
    }

    public boolean creerStock(Stock stock) throws SQLException, DroitsInsuffisantsException {
        SecuriteUtils.verifierDroitsPharmacien(SecurityContext.STOCK);
        return stockDao.creer(stock);
    }

    public boolean modifierStock(Stock stock) throws SQLException, DroitsInsuffisantsException {
        SecuriteUtils.verifierDroitsPharmacien(SecurityContext.STOCK);
        return stockDao.modifier(stock);
    }

    public boolean supprimerStock(Integer id) throws SQLException, DroitsInsuffisantsException {
        SecuriteUtils.verifierDroitsPharmacien(SecurityContext.STOCK);
        return stockDao.supprimer(id);
    }

    public List<Stock> listerStock() throws SQLException {
        return stockDao.listerTous();
    }

    public Stock trouverStockParId(Integer id) throws SQLException {
        return stockDao.trouverParId(id);
    }

    /** Agrège par médicament (hors périmés) et retourne les lots non-périmés des médicaments en alerte. */
    public List<Stock> listerStocksBas() throws SQLException {
        List<Stock> tousLesStocks = stockDao.listerTous();
        Date maintenant = new Date();

        // Agréger quantité totale et seuil max par médicament (hors périmés)
        Map<Integer, Integer> quantiteTotale = new HashMap<Integer, Integer>();
        Map<Integer, Integer> seuilMax = new HashMap<Integer, Integer>();

        for (Stock stock : tousLesStocks) {
            if (stock.getDatePeremption().before(maintenant)) {
                continue; // Ignorer les lots périmés
            }
            int medId = stock.getMedicament().getId();
            Integer ancienneQuantite = quantiteTotale.get(medId);
            quantiteTotale.put(medId, (ancienneQuantite != null ? ancienneQuantite : 0) + stock.getQuantite());
            Integer ancienSeuil = seuilMax.get(medId);
            seuilMax.put(medId, Math.max(ancienSeuil != null ? ancienSeuil : 0, stock.getSeuilMinimum()));
        }

        // Identifier les médicaments en alerte (quantité totale ≤ seuil max)
        Set<Integer> medicamentsEnAlerte = new HashSet<Integer>();
        for (Map.Entry<Integer, Integer> entry : quantiteTotale.entrySet()) {
            if (entry.getValue() <= seuilMax.get(entry.getKey())) {
                medicamentsEnAlerte.add(entry.getKey());
            }
        }

        // Retourner les lots non-périmés des médicaments en alerte
        List<Stock> stocksBas = new ArrayList<Stock>();
        for (Stock stock : tousLesStocks) {
            if (!stock.getDatePeremption().before(maintenant)
                    && medicamentsEnAlerte.contains(stock.getMedicament().getId())) {
                stocksBas.add(stock);
            }
        }

        return stocksBas;
    }

    /** Filtre les stocks dont la péremption est à moins de 3 mois, triés par date croissante. */
    public List<Stock> listerStocksPeremptionProche() throws SQLException {
        List<Stock> tousLesStocks = stockDao.listerTous();
        List<Stock> stocksPeremptionProche = new ArrayList<Stock>();

        Date maintenant = new Date();
        Date dansTroisMois = new Date(maintenant.getTime() + DateFormatUtils.SEUIL_PEREMPTION_MILLIS);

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

    /**
     * Retourne les résumés agrégés du stock avec les lots individuels rattachés.
     * Effectue 2 requêtes (pas de N+1) : une pour les résumés, une pour tous les lots.
     */
    public List<StockResume> listerResumesStock() throws SQLException {
        List<StockResume> resumes = stockDao.listerResumes();
        List<Stock> tousLesLots = stockDao.listerTous();

        // Indexer les résumés par ID médicament
        Map<Integer, StockResume> parMedicament = new HashMap<Integer, StockResume>();
        for (StockResume resume : resumes) {
            parMedicament.put(resume.getMedicament().getId(), resume);
        }

        // Rattacher les lots à leur résumé
        for (Stock lot : tousLesLots) {
            StockResume resume = parMedicament.get(lot.getMedicament().getId());
            if (resume != null) {
                resume.getLots().add(lot);
            }
        }

        return resumes;
    }
}
