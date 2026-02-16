package com.pharmacie.controller.service;

import com.pharmacie.model.Stock;
import com.pharmacie.util.DateFormatUtils;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Calcul des alertes stock (bas + péremption proche).
 * Peut tourner dans un Thread au démarrage ; utilise un moniteur dédié pour wait/notifyAll.
 */
public class AlerteService implements Runnable {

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

    @Override
    public void run() {
        try {
            calculerAlertes();
        } catch (SQLException e) {
            System.err.println("Erreur lors du calcul des alertes: " + e.getMessage());
        }
    }

    /** Calcule les alertes et notifie les threads en attente via le moniteur. */
    public void calculerAlertes() throws SQLException {
        synchronized (monitor) {
            alertesStockBas = stockService.listerStocksBas();
            alertesPeremption = stockService.listerStocksPeremptionProche();
            alertesCalculees = true;
            monitor.notifyAll();
        }
    }

    /** Bloque jusqu'à ce que les alertes soient calculées (gère les spurious wakeups). */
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

    public List<Stock> getAlertesStockBas() {
        synchronized (monitor) {
            return new ArrayList<Stock>(alertesStockBas);
        }
    }

    public List<Stock> getAlertesPeremption() {
        synchronized (monitor) {
            return new ArrayList<Stock>(alertesPeremption);
        }
    }

    public void reinitialiser() {
        synchronized (monitor) {
            alertesCalculees = false;
        }
    }

    public boolean sontAlertesCalculees() {
        synchronized (monitor) {
            return alertesCalculees;
        }
    }

    public int getNombreMedicamentsStockBas() {
        synchronized (monitor) {
            Set<Integer> medicamentIds = new HashSet<Integer>();
            for (Stock stock : alertesStockBas) {
                medicamentIds.add(stock.getMedicament().getId());
            }
            return medicamentIds.size();
        }
    }

    public int getNombreAlertes() {
        synchronized (monitor) {
            return getNombreMedicamentsStockBas() + alertesPeremption.size();
        }
    }

    public boolean estStockBas(Stock stock) {
        return stock.getQuantite() <= stock.getSeuilMinimum();
    }

    public boolean estPeremptionProche(Stock stock) {
        Date maintenant = new Date();
        Date dansTroisMois = new Date(maintenant.getTime() + DateFormatUtils.SEUIL_PEREMPTION_MILLIS);

        return stock.getDatePeremption().before(dansTroisMois);
    }
}
