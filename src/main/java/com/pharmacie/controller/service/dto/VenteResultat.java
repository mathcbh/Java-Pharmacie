package com.pharmacie.controller.service.dto;

import com.pharmacie.model.Vente;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO contenant le résultat d'une vente avec les alertes éventuelles.
 */
public class VenteResultat {

    private Vente vente;
    private List<String> alertesStockBas;

    public VenteResultat(Vente vente) {
        this.vente = vente;
        this.alertesStockBas = new ArrayList<String>();
    }

    public Vente getVente() {
        return vente;
    }

    public void setVente(Vente vente) {
        this.vente = vente;
    }

    public List<String> getAlertesStockBas() {
        return alertesStockBas;
    }

    public void addAlerteStockBas(String nomMedicament) {
        this.alertesStockBas.add(nomMedicament);
    }

    public boolean hasAlertes() {
        return !alertesStockBas.isEmpty();
    }
}
