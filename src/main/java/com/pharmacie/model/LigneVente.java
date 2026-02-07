package com.pharmacie.model;

/**
 * Représente une ligne dans une vente (médicament, quantité, prix).
 */
public class LigneVente extends AbstractEntity {

    private Vente vente;
    private Medicament medicament;
    private int quantite;
    private double prixUnitaire;
    private double sousTotal;

    public LigneVente() {
        super();
    }

    public LigneVente(Integer id, Vente vente, Medicament medicament, int quantite, double prixUnitaire, double sousTotal) {
        super(id);
        setVente(vente);
        setMedicament(medicament);
        setQuantite(quantite);
        setPrixUnitaire(prixUnitaire);
        setSousTotal(sousTotal);
    }

    public Vente getVente() {
        return vente;
    }

    public void setVente(Vente vente) {
        this.vente = vente;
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
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité doit être supérieure à 0");
        }
        this.quantite = quantite;
    }

    public double getPrixUnitaire() {
        return prixUnitaire;
    }

    public void setPrixUnitaire(double prixUnitaire) {
        if (prixUnitaire < 0) {
            throw new IllegalArgumentException("Le prix unitaire ne peut pas être négatif");
        }
        this.prixUnitaire = prixUnitaire;
    }

    public double getSousTotal() {
        return sousTotal;
    }

    public void setSousTotal(double sousTotal) {
        if (sousTotal < 0) {
            throw new IllegalArgumentException("Le sous-total ne peut pas être négatif");
        }
        this.sousTotal = sousTotal;
    }

    @Override
    public String toString() {
        return "LigneVente{" +
                "id=" + id +
                ", medicament=" + (medicament != null ? medicament.getNomCommercial() : "null") +
                ", quantite=" + quantite +
                ", prixUnitaire=" + prixUnitaire +
                ", sousTotal=" + sousTotal +
                '}';
    }
}
