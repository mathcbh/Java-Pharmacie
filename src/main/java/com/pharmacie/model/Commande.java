package com.pharmacie.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * Représente une commande passée auprès d'un fournisseur.
 */
public class Commande extends AbstractEntity {

    private Fournisseur fournisseur;
    private Date dateCommande;
    private Date dateReception;
    private String statut;
    private List<LigneCommande> lignes;

    public Commande() {
        super();
        this.lignes = new ArrayList<LigneCommande>();
        this.statut = StatutCommande.EN_COURS.name();
    }

    public Commande(Integer id, Fournisseur fournisseur, Date dateCommande, Date dateReception, String statut) {
        super(id);
        setFournisseur(fournisseur);
        setDateCommande(dateCommande);
        setDateReception(dateReception);
        setStatut(statut);
        this.lignes = new ArrayList<LigneCommande>();
    }

    public Fournisseur getFournisseur() {
        return fournisseur;
    }

    public void setFournisseur(Fournisseur fournisseur) {
        if (fournisseur == null) {
            throw new IllegalArgumentException("Le fournisseur ne peut pas être null");
        }
        this.fournisseur = fournisseur;
    }

    public Date getDateCommande() {
        return dateCommande != null ? new Date(dateCommande.getTime()) : null;
    }

    public void setDateCommande(Date dateCommande) {
        if (dateCommande == null) {
            throw new IllegalArgumentException("La date de commande ne peut pas être null");
        }
        this.dateCommande = new Date(dateCommande.getTime());
    }

    public Date getDateReception() {
        return dateReception != null ? new Date(dateReception.getTime()) : null;
    }

    public void setDateReception(Date dateReception) {
        this.dateReception = dateReception != null ? new Date(dateReception.getTime()) : null;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        try {
            StatutCommande.valueOf(statut);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Le statut doit être EN_COURS, RECUE ou ANNULEE");
        } catch (NullPointerException e) {
            throw new IllegalArgumentException("Le statut doit être EN_COURS, RECUE ou ANNULEE");
        }
        this.statut = statut;
    }

    public List<LigneCommande> getLignes() {
        return Collections.unmodifiableList(lignes);
    }

    public void setLignes(List<LigneCommande> lignes) {
        if (lignes == null) {
            throw new IllegalArgumentException("La liste des lignes ne peut pas être null");
        }
        this.lignes = new ArrayList<LigneCommande>(lignes);
    }

    public void ajouterLigne(LigneCommande ligne) {
        if (ligne == null) {
            throw new IllegalArgumentException("La ligne de commande ne peut pas être null");
        }
        this.lignes.add(ligne);
    }

    @Override
    public String toString() {
        return "Commande{" +
                "id=" + id +
                ", fournisseur=" + (fournisseur != null ? fournisseur.getNom() : "null") +
                ", dateCommande=" + dateCommande +
                ", dateReception=" + dateReception +
                ", statut='" + statut + '\'' +
                ", nombreLignes=" + lignes.size() +
                '}';
    }
}
