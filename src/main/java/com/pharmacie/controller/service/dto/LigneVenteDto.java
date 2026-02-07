package com.pharmacie.controller.service.dto;

import com.pharmacie.model.Medicament;

/**
 * DTO pour une ligne de vente (panier).
 */
public class LigneVenteDto {

    private Medicament medicament;
    private int quantite;
    private double prixUnitaire;

    public LigneVenteDto(Medicament medicament, int quantite, double prixUnitaire) {
        this.medicament = medicament;
        this.quantite = quantite;
        this.prixUnitaire = prixUnitaire;
    }

    public Medicament getMedicament() {
        return medicament;
    }

    public void setMedicament(Medicament medicament) {
        this.medicament = medicament;
    }

    public int getQuantite() {
        return quantite;
    }

    public void setQuantite(int quantite) {
        this.quantite = quantite;
    }

    public double getPrixUnitaire() {
        return prixUnitaire;
    }

    public void setPrixUnitaire(double prixUnitaire) {
        this.prixUnitaire = prixUnitaire;
    }

    public double getSousTotal() {
        return prixUnitaire * quantite;
    }
}
