package com.pharmacie.model;

/**
 * Représente une ligne dans une commande fournisseur.
 */
public class LigneCommande extends AbstractEntity {

    private Commande commande;
    private Medicament medicament;
    private int quantite;
    private double prixAchat;

    public LigneCommande() {
        super();
    }

    public LigneCommande(Integer id, Commande commande, Medicament medicament, int quantite, double prixAchat) {
        super(id);
        setCommande(commande);
        setMedicament(medicament);
        setQuantite(quantite);
        setPrixAchat(prixAchat);
    }

    public Commande getCommande() {
        return commande;
    }

    public void setCommande(Commande commande) {
        this.commande = commande;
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

    public double getPrixAchat() {
        return prixAchat;
    }

    public void setPrixAchat(double prixAchat) {
        if (prixAchat < 0) {
            throw new IllegalArgumentException("Le prix d'achat ne peut pas être négatif");
        }
        this.prixAchat = prixAchat;
    }

    public double getSousTotal() {
        return quantite * prixAchat;
    }

    @Override
    public String toString() {
        return "LigneCommande{" +
                "id=" + id +
                ", medicament=" + (medicament != null ? medicament.getNomCommercial() : "null") +
                ", quantite=" + quantite +
                ", prixAchat=" + prixAchat +
                '}';
    }
}
