package com.pharmacie.controller.service.validation;

import com.pharmacie.exception.MedicamentPerimeException;
import com.pharmacie.exception.OrdonnanceRequiseException;
import com.pharmacie.exception.StockInsuffisantException;
import com.pharmacie.model.Stock;

import java.util.Date;

/**
 * Handler de validation de la date de péremption.
 */
public class PeremptionHandler extends ValidationHandler {

    @Override
    public void valider(Stock stock, int quantite, boolean avecOrdonnance)
            throws StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException {

        Date maintenant = new Date();
        Date datePeremption = stock.getDatePeremption();

        if (datePeremption.before(maintenant)) {
            throw new MedicamentPerimeException(
                "Le médicament " + stock.getMedicament().getNomCommercial() +
                " est périmé (date de péremption: " + datePeremption + ")"
            );
        }

        if (suivant != null) {
            suivant.valider(stock, quantite, avecOrdonnance);
        }
    }
}
