package com.pharmacie.controller.service.validation;

import com.pharmacie.exception.MedicamentPerimeException;
import com.pharmacie.exception.OrdonnanceRequiseException;
import com.pharmacie.exception.StockInsuffisantException;
import com.pharmacie.model.Stock;

/**
 * Rejette la vente si le lot a une quantité <= 0.
 * NB: la vérification agrégée (quantité totale vs demandée) est dans VenteService.validerPanier().
 */
public class StockHandler extends ValidationHandler {

    @Override
    public void valider(Stock stock, int quantite, boolean avecOrdonnance)
            throws StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException {

        if (stock.getQuantite() <= 0) {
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
