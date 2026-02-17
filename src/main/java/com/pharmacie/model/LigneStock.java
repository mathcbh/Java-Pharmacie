package com.pharmacie.model;

import java.util.Date;

/**
 * Wrapper immutable pour le TreeTableView du stock.
 * Encapsule soit un StockResume (ligne parent = médicament agrégé),
 * soit un Stock (ligne enfant = lot individuel).
 */
public class LigneStock {

    private final StockResume resume;
    private final Stock lot;

    /** Constructeur parent (résumé agrégé d'un médicament). */
    public LigneStock(StockResume resume) {
        this.resume = resume;
        this.lot = null;
    }

    /** Constructeur enfant (lot individuel). */
    public LigneStock(Stock lot) {
        this.resume = null;
        this.lot = lot;
    }

    public boolean estResume() {
        return resume != null;
    }

    public boolean estLot() {
        return lot != null;
    }

    public StockResume getResume() {
        return resume;
    }

    public Stock getLot() {
        return lot;
    }

    // ==================== Getters unifiés pour les colonnes ====================

    public String getNomMedicament() {
        if (estResume()) {
            return resume.getMedicament().getNomCommercial();
        }
        return "Lot #" + lot.getId();
    }

    public String getDosage() {
        if (estResume()) {
            return resume.getMedicament().getDosage();
        }
        return "";
    }

    public String getForme() {
        if (estResume()) {
            return resume.getMedicament().getFormeGalenique();
        }
        return "";
    }

    public int getQuantite() {
        if (estResume()) {
            return resume.getQuantiteTotale();
        }
        return lot.getQuantite();
    }

    public int getSeuilMinimum() {
        if (estResume()) {
            return resume.getSeuilMinimum();
        }
        return lot.getSeuilMinimum();
    }

    public StatutStock evaluerStatutStock() {
        if (estResume()) {
            return resume.evaluerStatutStock();
        }
        return lot.evaluerStatutStock();
    }

    public int getNombreLots() {
        if (estResume()) {
            return resume.getNombreLots();
        }
        return 0;
    }

    public Date getDatePeremption() {
        if (estResume()) {
            return resume.getProchainePeremption();
        }
        return lot.getDatePeremption();
    }
}
