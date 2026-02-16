package com.pharmacie.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * DTO résumant le stock agrégé d'un médicament (tous lots confondus).
 * Utilisé par la vue maître du stock pour afficher une ligne par médicament.
 */
public class StockResume {

    private Medicament medicament;
    private int quantiteTotale;
    private int seuilMinimum;
    private int nombreLots;
    private int nombreLotsValides;
    private Date prochainePeremption;
    private List<Stock> lots;

    public StockResume() {
        this.lots = new ArrayList<Stock>();
    }

    public StockResume(Medicament medicament, int quantiteTotale, int seuilMinimum,
                       int nombreLots, int nombreLotsValides, Date prochainePeremption) {
        this.medicament = medicament;
        this.quantiteTotale = quantiteTotale;
        this.seuilMinimum = seuilMinimum;
        this.nombreLots = nombreLots;
        this.nombreLotsValides = nombreLotsValides;
        this.prochainePeremption = prochainePeremption != null ? new Date(prochainePeremption.getTime()) : null;
        this.lots = new ArrayList<Stock>();
    }

    public Medicament getMedicament() {
        return medicament;
    }

    public void setMedicament(Medicament medicament) {
        this.medicament = medicament;
    }

    public int getQuantiteTotale() {
        return quantiteTotale;
    }

    public void setQuantiteTotale(int quantiteTotale) {
        this.quantiteTotale = quantiteTotale;
    }

    public int getSeuilMinimum() {
        return seuilMinimum;
    }

    public void setSeuilMinimum(int seuilMinimum) {
        this.seuilMinimum = seuilMinimum;
    }

    public int getNombreLots() {
        return nombreLots;
    }

    public void setNombreLots(int nombreLots) {
        this.nombreLots = nombreLots;
    }

    public int getNombreLotsValides() {
        return nombreLotsValides;
    }

    public void setNombreLotsValides(int nombreLotsValides) {
        this.nombreLotsValides = nombreLotsValides;
    }

    public Date getProchainePeremption() {
        return prochainePeremption != null ? new Date(prochainePeremption.getTime()) : null;
    }

    public void setProchainePeremption(Date prochainePeremption) {
        this.prochainePeremption = prochainePeremption != null ? new Date(prochainePeremption.getTime()) : null;
    }

    public List<Stock> getLots() {
        return lots;
    }

    public void setLots(List<Stock> lots) {
        this.lots = lots != null ? lots : new ArrayList<Stock>();
    }

    /**
     * Évalue le statut du stock agrégé : RUPTURE si quantité totale nulle,
     * BAS si en alerte, OK sinon.
     */
    public StatutStock evaluerStatutStock() {
        if (quantiteTotale == 0) {
            return StatutStock.RUPTURE;
        } else if (estEnAlerte()) {
            return StatutStock.BAS;
        } else {
            return StatutStock.OK;
        }
    }

    /**
     * Vérifie si le stock agrégé est en alerte (quantité totale ≤ seuil minimum).
     */
    public boolean estEnAlerte() {
        return quantiteTotale <= seuilMinimum;
    }

    @Override
    public String toString() {
        return "StockResume{" +
                "medicament=" + (medicament != null ? medicament.getNomCommercial() : "null") +
                ", quantiteTotale=" + quantiteTotale +
                ", seuilMinimum=" + seuilMinimum +
                ", nombreLots=" + nombreLots +
                ", nombreLotsValides=" + nombreLotsValides +
                ", prochainePeremption=" + prochainePeremption +
                '}';
    }
}
