package com.pharmacie.controller.service.validation;

import com.pharmacie.exception.MedicamentPerimeException;
import com.pharmacie.exception.OrdonnanceRequiseException;
import com.pharmacie.exception.StockInsuffisantException;
import com.pharmacie.model.Stock;

/**
 * Handler de validation du stock disponible.
 */
public class StockHandler extends ValidationHandler {

    @Override
    public void valider(Stock stock, int quantite, boolean avecOrdonnance)
            throws StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException {

        if (stock.getQuantite() < quantite) {
            throw new StockInsuffisantException(
                "Stock insuffisant pour " + stock.getMedicament().getNomCommercial() +
                ". Disponible: " + stock.getQuantite() + ", Demandé: " + quantite
            );
        }

        if (suivant != null) {
            suivant.valider(stock, quantite, avecOrdonnance);
        }
    }
}
