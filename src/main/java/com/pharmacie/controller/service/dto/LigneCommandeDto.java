package com.pharmacie.controller.service.dto;

import java.util.Date;

/**
 * Objet de transfert de données pour une ligne de commande.
 */
public class LigneCommandeDto {

    /** Seuil minimum par défaut pour une nouvelle entrée de stock. */
    private static final int SEUIL_MINIMUM_DEFAUT = 10;

    private Integer medicamentId;
    private int quantite;
    private double prixAchat;
    private Date datePeremption;
    private int seuilMinimum;

    public LigneCommandeDto(Integer medicamentId, int quantite, double prixAchat, Date datePeremption) {
        this.medicamentId = medicamentId;
        this.quantite = quantite;
        this.prixAchat = prixAchat;
        this.datePeremption = datePeremption;
        this.seuilMinimum = SEUIL_MINIMUM_DEFAUT;
    }

    public LigneCommandeDto(Integer medicamentId, int quantite, double prixAchat, Date datePeremption, int seuilMinimum) {
        this.medicamentId = medicamentId;
        this.quantite = quantite;
        this.prixAchat = prixAchat;
        this.datePeremption = datePeremption;
        this.seuilMinimum = seuilMinimum;
    }

    public Integer getMedicamentId() {
        return medicamentId;
    }

    public void setMedicamentId(Integer medicamentId) {
        this.medicamentId = medicamentId;
    }

    public int getQuantite() {
        return quantite;
    }

    public void setQuantite(int quantite) {
        this.quantite = quantite;
    }

    public double getPrixAchat() {
        return prixAchat;
    }

    public void setPrixAchat(double prixAchat) {
        this.prixAchat = prixAchat;
    }

    public Date getDatePeremption() {
        return datePeremption;
    }

    public void setDatePeremption(Date datePeremption) {
        this.datePeremption = datePeremption;
    }

    public int getSeuilMinimum() {
        return seuilMinimum;
    }

    public void setSeuilMinimum(int seuilMinimum) {
        this.seuilMinimum = seuilMinimum;
    }
}
