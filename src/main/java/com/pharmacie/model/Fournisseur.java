package com.pharmacie.model;

/**
 * Représente un fournisseur de médicaments.
 */
public class Fournisseur extends AbstractEntity {

    private String nom;
    private String contact;
    private String adresse;

    /**
     * Constructeur par défaut
     */
    public Fournisseur() {
        super();
    }

    /**
     * Constructeur complet
     * @param id l'identifiant
     * @param nom le nom du fournisseur
     * @param contact les coordonnées de contact
     * @param adresse l'adresse du fournisseur
     */
    public Fournisseur(Integer id, String nom, String contact, String adresse) {
        super(id);
        this.nom = nom;
        this.contact = contact;
        this.adresse = adresse;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        if (nom == null || nom.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom du fournisseur ne peut pas être vide");
        }
        this.nom = nom;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        if (contact == null || contact.trim().isEmpty()) {
            throw new IllegalArgumentException("Le contact ne peut pas être vide");
        }
        this.contact = contact;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        if (adresse == null || adresse.trim().isEmpty()) {
            throw new IllegalArgumentException("L'adresse ne peut pas être vide");
        }
        this.adresse = adresse;
    }

    @Override
    public String toString() {
        return "Fournisseur{" +
                "id=" + id +
                ", nom='" + nom + '\'' +
                ", contact='" + contact + '\'' +
                ", adresse='" + adresse + '\'' +
                '}';
    }
}
