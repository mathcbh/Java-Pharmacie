package com.pharmacie.controller.service.validation;

import com.pharmacie.exception.MedicamentPerimeException;
import com.pharmacie.exception.OrdonnanceRequiseException;
import com.pharmacie.exception.StockInsuffisantException;
import com.pharmacie.model.Stock;

/**
 * Valide les conditions pour une vente de médicament.
 */
public abstract class ValidationHandler {

    protected ValidationHandler suivant;

    /**
     * Définit le prochain handler dans la chaîne.
     *
     * @param suivant le handler suivant
     * @return le handler suivant (pour chaînage)
     */
    public ValidationHandler setSuivant(ValidationHandler suivant) {
        this.suivant = suivant;
        return suivant;
    }

    /**
     * Valide une vente et passe au handler suivant si validation réussie.
     *
     * @param stock l'entrée de stock concernée
     * @param quantite la quantité demandée
     * @param avecOrdonnance true si une ordonnance est fournie
     * @throws StockInsuffisantException si le stock est insuffisant
     * @throws MedicamentPerimeException si le médicament est périmé
     * @throws OrdonnanceRequiseException si une ordonnance est requise mais non fournie
     */
    public abstract void valider(Stock stock, int quantite, boolean avecOrdonnance)
            throws StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException;
}
