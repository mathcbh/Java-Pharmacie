package com.pharmacie.controller.service.validation;

import com.pharmacie.exception.MedicamentPerimeException;
import com.pharmacie.exception.OrdonnanceRequiseException;
import com.pharmacie.exception.StockInsuffisantException;
import com.pharmacie.model.Stock;

/**
 * Rejette la vente si le médicament nécessite une ordonnance non fournie.
 */
public class OrdonnanceHandler extends ValidationHandler {

    @Override
    public void valider(Stock stock, int quantite, boolean avecOrdonnance)
            throws StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException {

        if (stock.getMedicament().isNecessiteOrdonnance() && !avecOrdonnance) {
            throw new OrdonnanceRequiseException(
                "Le médicament " + stock.getMedicament().getNomCommercial() +
                " nécessite une ordonnance"
            );
        }

        if (suivant != null) {
            suivant.valider(stock, quantite, avecOrdonnance);
        }
    }
}
