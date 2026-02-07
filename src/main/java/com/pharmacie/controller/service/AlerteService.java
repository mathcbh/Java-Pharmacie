package com.pharmacie.controller.service;

import com.pharmacie.model.Stock;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Service de gestion des alertes stock.
 * Peut être exécuté dans un Thread au démarrage de l'application.
 */
public class AlerteService implements Runnable {

    private StockService stockService;
    private List<Stock> alertesStockBas;
    private List<Stock> alertesPeremption;
    private boolean alertesCalculees;

    public AlerteService() {
        this.stockService = new StockService();
        this.alertesStockBas = new ArrayList<Stock>();
        this.alertesPeremption = new ArrayList<Stock>();
        this.alertesCalculees = false;
    }

    /**
     * Méthode exécutée par le Thread.
     * Calcule les alertes au démarrage de l'application.
     */
    @Override
    public void run() {
        try {
            calculerAlertes();
        } catch (SQLException e) {
            System.err.println("Erreur lors du calcul des alertes: " + e.getMessage());
        }
    }

    /**
     * Calcule les alertes (stock bas et péremption proche).
     *
     * @throws SQLException erreur technique lors du calcul
     */
    public synchronized void calculerAlertes() throws SQLException {
        alertesStockBas = stockService.listerStocksBas();
        alertesPeremption = stockService.listerStocksPeremptionProche();
        alertesCalculees = true;
        notifyAll();
    }

    /**
     * Récupère les alertes de stock bas.
     *
     * @return la liste des stocks en dessous du seuil minimum
     */
    public synchronized List<Stock> getAlertesStockBas() {
        return new ArrayList<Stock>(alertesStockBas);
    }

    /**
     * Récupère les alertes de péremption proche.
     *
     * @return la liste des stocks expirant dans moins de 3 mois
     */
    public synchronized List<Stock> getAlertesPeremption() {
        return new ArrayList<Stock>(alertesPeremption);
    }

    /**
     * Réinitialise l'état du service pour permettre un nouveau calcul.
     */
    public synchronized void reset() {
        alertesCalculees = false;
    }

    /**
     * Vérifie si les alertes ont été calculées.
     *
     * @return true si les alertes ont été calculées
     */
    public synchronized boolean sontAlertesCalculees() {
        return alertesCalculees;
    }

    /**
     * Récupère le nombre total d'alertes.
     *
     * @return le nombre total d'alertes (stock bas + péremption)
     */
    public synchronized int getNombreAlertes() {
        return alertesStockBas.size() + alertesPeremption.size();
    }

    /**
     * Vérifie si un stock spécifique est en alerte de stock bas.
     *
     * @param stock l'entrée de stock à vérifier
     * @return true si le stock est en dessous du seuil minimum
     */
    public boolean estStockBas(Stock stock) {
        return stock.getQuantite() < stock.getSeuilMinimum();
    }

    /**
     * Vérifie si un stock spécifique est en alerte de péremption proche.
     *
     * @param stock l'entrée de stock à vérifier
     * @return true si la date de péremption est dans moins de 3 mois
     */
    public boolean estPeremptionProche(Stock stock) {
        Date maintenant = new Date();
        long troismoisEnMillis = 90L * 24L * 60L * 60L * 1000L;
        Date dansTroisMois = new Date(maintenant.getTime() + troismoisEnMillis);

        return stock.getDatePeremption().before(dansTroisMois);
    }
}
