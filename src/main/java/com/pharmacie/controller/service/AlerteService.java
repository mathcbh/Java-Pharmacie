package com.pharmacie.controller.service;

import com.pharmacie.model.Stock;
import com.pharmacie.util.DateFormatConstants;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Service de gestion des alertes stock.
 * Peut être exécuté dans un Thread au démarrage de l'application.
 * Utilise un moniteur dédié pour la synchronisation (wait/notifyAll).
 */
public class AlerteService implements Runnable {

    private static final Logger LOGGER = Logger.getLogger(AlerteService.class.getName());
    private final Object monitor = new Object();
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
            LOGGER.log(Level.SEVERE, "Erreur lors du calcul des alertes", e);
        }
    }

    /**
     * Calcule les alertes (stock bas et péremption proche).
     * Utilise le moniteur dédié pour notifier les threads en attente.
     *
     * @throws SQLException erreur technique lors du calcul
     */
    public void calculerAlertes() throws SQLException {
        synchronized (monitor) {
            alertesStockBas = stockService.listerStocksBas();
            alertesPeremption = stockService.listerStocksPeremptionProche();
            alertesCalculees = true;
            monitor.notifyAll();
        }
    }

    /**
     * Attend que les alertes soient calculées.
     * Utilise une boucle while pour gérer les réveils intempestifs (spurious wakeups).
     */
    public void attendreCalcul() {
        synchronized (monitor) {
            while (!alertesCalculees) {
                try {
                    monitor.wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }
    }

    /**
     * Récupère les alertes de stock bas.
     *
     * @return la liste des stocks en dessous du seuil minimum
     */
    public List<Stock> getAlertesStockBas() {
        synchronized (monitor) {
            return new ArrayList<Stock>(alertesStockBas);
        }
    }

    /**
     * Récupère les alertes de péremption proche.
     *
     * @return la liste des stocks expirant dans moins de 3 mois
     */
    public List<Stock> getAlertesPeremption() {
        synchronized (monitor) {
            return new ArrayList<Stock>(alertesPeremption);
        }
    }

    /**
     * Réinitialise l'état du service pour permettre un nouveau calcul.
     */
    public void reset() {
        synchronized (monitor) {
            alertesCalculees = false;
        }
    }

    /**
     * Vérifie si les alertes ont été calculées.
     *
     * @return true si les alertes ont été calculées
     */
    public boolean sontAlertesCalculees() {
        synchronized (monitor) {
            return alertesCalculees;
        }
    }

    /**
     * Récupère le nombre total d'alertes.
     *
     * @return le nombre total d'alertes (stock bas + péremption)
     */
    public int getNombreAlertes() {
        synchronized (monitor) {
            return alertesStockBas.size() + alertesPeremption.size();
        }
    }

    /**
     * Vérifie si un stock spécifique est en alerte de stock bas.
     *
     * @param stock l'entrée de stock à vérifier
     * @return true si le stock est en dessous du seuil minimum
     */
    public boolean estStockBas(Stock stock) {
        return stock.getQuantite() <= stock.getSeuilMinimum();
    }

    /**
     * Vérifie si un stock spécifique est en alerte de péremption proche.
     *
     * @param stock l'entrée de stock à vérifier
     * @return true si la date de péremption est dans moins de 3 mois
     */
    public boolean estPeremptionProche(Stock stock) {
        Date maintenant = new Date();
        Date dansTroisMois = new Date(maintenant.getTime() + DateFormatConstants.SEUIL_PEREMPTION_MILLIS);

        return stock.getDatePeremption().before(dansTroisMois);
    }
}
