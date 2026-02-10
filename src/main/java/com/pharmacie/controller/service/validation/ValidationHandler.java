package com.pharmacie.controller.service.validation;

import com.pharmacie.exception.MedicamentPerimeException;
import com.pharmacie.exception.OrdonnanceRequiseException;
import com.pharmacie.exception.StockInsuffisantException;
import com.pharmacie.model.Stock;

/**
 * Base de la chaîne de responsabilité (CoR) pour la validation des ventes.
 */
public abstract class ValidationHandler {

    protected ValidationHandler suivant;

    /** @return le handler suivant (pour chaînage fluent) */
    public ValidationHandler setSuivant(ValidationHandler suivant) {
        this.suivant = suivant;
        return suivant;
    }

    public abstract void valider(Stock stock, int quantite, boolean avecOrdonnance)
            throws StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException;
}
