package com.pharmacie.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * Représente une transaction de vente de médicaments.
 */
public class Vente extends AbstractEntity {

    private Date dateHeure;
    private double montantTotal;
    private boolean surOrdonnance;
    private List<LigneVente> lignes;

    public Vente() {
        super();
        this.lignes = new ArrayList<LigneVente>();
    }

    public Vente(Integer id, Date dateHeure, double montantTotal, boolean surOrdonnance) {
        super(id);
        setDateHeure(dateHeure);
        setMontantTotal(montantTotal);
        this.surOrdonnance = surOrdonnance;
        this.lignes = new ArrayList<LigneVente>();
    }

    public Date getDateHeure() {
        return dateHeure != null ? new Date(dateHeure.getTime()) : null;
    }

    public void setDateHeure(Date dateHeure) {
        if (dateHeure == null) {
            throw new IllegalArgumentException("La date et l'heure ne peuvent pas être null");
        }
        this.dateHeure = new Date(dateHeure.getTime());
    }

    public double getMontantTotal() {
        return montantTotal;
    }

    public void setMontantTotal(double montantTotal) {
        if (montantTotal < 0) {
            throw new IllegalArgumentException("Le montant total ne peut pas être négatif");
        }
        this.montantTotal = montantTotal;
    }

    public boolean isSurOrdonnance() {
        return surOrdonnance;
    }

    public void setSurOrdonnance(boolean surOrdonnance) {
        this.surOrdonnance = surOrdonnance;
    }

    public List<LigneVente> getLignes() {
        return Collections.unmodifiableList(lignes);
    }

    public void setLignes(List<LigneVente> lignes) {
        if (lignes == null) {
            throw new IllegalArgumentException("La liste des lignes ne peut pas être null");
        }
        this.lignes = new ArrayList<LigneVente>(lignes);
    }

    public void ajouterLigne(LigneVente ligne) {
        if (ligne == null) {
            throw new IllegalArgumentException("La ligne de vente ne peut pas être null");
        }
        this.lignes.add(ligne);
    }

    @Override
    public String toString() {
        return "Vente{" +
                "id=" + id +
                ", dateHeure=" + dateHeure +
                ", montantTotal=" + montantTotal +
                ", surOrdonnance=" + surOrdonnance +
                ", nombreLignes=" + lignes.size() +
                '}';
    }
}
