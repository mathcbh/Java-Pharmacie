package com.pharmacie.controller.service.dto;

import com.pharmacie.model.Vente;

import java.util.HashSet;
import java.util.Set;

/**
 * DTO contenant le résultat d'une vente avec les alertes éventuelles.
 */
public class VenteResultat {

    private Vente vente;
    private Set<String> alertesStockBas;

    public VenteResultat(Vente vente) {
        this.vente = vente;
        this.alertesStockBas = new HashSet<String>();
    }

    public Vente getVente() {
        return vente;
    }

    public void setVente(Vente vente) {
        this.vente = vente;
    }

    public Set<String> getAlertesStockBas() {
        return alertesStockBas;
    }

    public void ajouterAlerteStockBas(String nomMedicament) {
        this.alertesStockBas.add(nomMedicament);
    }

    public boolean aDesAlertes() {
        return !alertesStockBas.isEmpty();
    }
}
