package com.pharmacie.model;

/**
 * Représente un médicament dans le système.
 */
public class Medicament extends AbstractEntity {

    private String nomCommercial;
    private String principeActif;
    private String formeGalenique;
    private String dosage;
    private double prixPublic;
    private boolean necessiteOrdonnance;

    /**
     * Constructeur par défaut
     */
    public Medicament() {
        super();
    }

    /**
     * Constructeur complet
     * @param id l'identifiant
     * @param nomCommercial le nom commercial
     * @param principeActif le principe actif
     * @param formeGalenique la forme galénique (comprimé, sirop, crème...)
     * @param dosage le dosage
     * @param prixPublic le prix public (doit être >= 0)
     * @param necessiteOrdonnance true si le médicament nécessite une ordonnance
     */
    public Medicament(Integer id, String nomCommercial, String principeActif,
                      String formeGalenique, String dosage, double prixPublic,
                      boolean necessiteOrdonnance) {
        super(id);
        this.nomCommercial = nomCommercial;
        this.principeActif = principeActif;
        this.formeGalenique = formeGalenique;
        this.dosage = dosage;
        setPrixPublic(prixPublic);
        this.necessiteOrdonnance = necessiteOrdonnance;
    }

    // Getters et Setters

    public String getNomCommercial() {
        return nomCommercial;
    }

    public void setNomCommercial(String nomCommercial) {
        if (nomCommercial == null || nomCommercial.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom commercial ne peut pas être vide");
        }
        this.nomCommercial = nomCommercial;
    }

    public String getPrincipeActif() {
        return principeActif;
    }

    public void setPrincipeActif(String principeActif) {
        if (principeActif == null || principeActif.trim().isEmpty()) {
            throw new IllegalArgumentException("Le principe actif ne peut pas être vide");
        }
        this.principeActif = principeActif;
    }

    public String getFormeGalenique() {
        return formeGalenique;
    }

    public void setFormeGalenique(String formeGalenique) {
        if (formeGalenique == null || formeGalenique.trim().isEmpty()) {
            throw new IllegalArgumentException("La forme galénique ne peut pas être vide");
        }
        this.formeGalenique = formeGalenique;
    }

    public String getDosage() {
        return dosage;
    }

    public void setDosage(String dosage) {
        if (dosage == null || dosage.trim().isEmpty()) {
            throw new IllegalArgumentException("Le dosage ne peut pas être vide");
        }
        this.dosage = dosage;
    }

    public double getPrixPublic() {
        return prixPublic;
    }

    /**
     * Définit le prix public du médicament
     * @param prixPublic le prix (doit être >= 0)
     * @throws IllegalArgumentException si le prix est négatif
     */
    public void setPrixPublic(double prixPublic) {
        if (prixPublic < 0) {
            throw new IllegalArgumentException("Le prix public ne peut pas être négatif");
        }
        this.prixPublic = prixPublic;
    }

    public boolean isNecessiteOrdonnance() {
        return necessiteOrdonnance;
    }

    public void setNecessiteOrdonnance(boolean necessiteOrdonnance) {
        this.necessiteOrdonnance = necessiteOrdonnance;
    }

    @Override
    public String toString() {
        return "Medicament{" +
                "id=" + id +
                ", nomCommercial='" + nomCommercial + '\'' +
                ", principeActif='" + principeActif + '\'' +
                ", formeGalenique='" + formeGalenique + '\'' +
                ", dosage='" + dosage + '\'' +
                ", prixPublic=" + prixPublic +
                ", necessiteOrdonnance=" + necessiteOrdonnance +
                '}';
    }
}
