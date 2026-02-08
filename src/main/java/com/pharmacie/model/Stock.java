package com.pharmacie.model;

import java.util.Date;

/**
 * Représente un lot de stock pour un médicament avec sa date de péremption.
 */
public class Stock extends AbstractEntity {

    private Medicament medicament;
    private int quantite;
    private int seuilMinimum;
    private Date datePeremption;

    public Stock() {
        super();
    }

    public Stock(Integer id, Medicament medicament, int quantite, int seuilMinimum, Date datePeremption) {
        super(id);
        setMedicament(medicament);
        setQuantite(quantite);
        setSeuilMinimum(seuilMinimum);
        setDatePeremption(datePeremption);
    }

    public Medicament getMedicament() {
        return medicament;
    }

    public void setMedicament(Medicament medicament) {
        if (medicament == null) {
            throw new IllegalArgumentException("Le médicament ne peut pas être null");
        }
        this.medicament = medicament;
    }

    public int getQuantite() {
        return quantite;
    }

    public void setQuantite(int quantite) {
        if (quantite < 0) {
            throw new IllegalArgumentException("La quantité ne peut pas être négative");
        }
        this.quantite = quantite;
    }

    public int getSeuilMinimum() {
        return seuilMinimum;
    }

    public void setSeuilMinimum(int seuilMinimum) {
        if (seuilMinimum < 0) {
            throw new IllegalArgumentException("Le seuil minimum ne peut pas être négatif");
        }
        this.seuilMinimum = seuilMinimum;
    }

    public Date getDatePeremption() {
        return datePeremption != null ? new Date(datePeremption.getTime()) : null;
    }

    public void setDatePeremption(Date datePeremption) {
        if (datePeremption == null) {
            throw new IllegalArgumentException("La date de péremption ne peut pas être null");
        }
        this.datePeremption = new Date(datePeremption.getTime());
    }

    /**
     * Vérifie si le stock est en alerte (quantité atteint ou est sous le seuil minimum).
     */
    public boolean estEnAlerte() {
        return quantite <= seuilMinimum;
    }

    /**
     * Évalue le statut du stock : RUPTURE si quantité nulle, BAS si en alerte, OK sinon.
     */
    public StatutStock evaluerStatutStock() {
        if (quantite == 0) {
            return StatutStock.RUPTURE;
        } else if (estEnAlerte()) {
            return StatutStock.BAS;
        } else {
            return StatutStock.OK;
        }
    }

    @Override
    public String toString() {
        return "Stock{" +
                "id=" + id +
                ", medicament=" + (medicament != null ? medicament.getNomCommercial() : "null") +
                ", quantite=" + quantite +
                ", seuilMinimum=" + seuilMinimum +
                ", datePeremption=" + datePeremption +
                '}';
    }
}
