package com.pharmacie.controller;

import com.pharmacie.model.LigneCommande;

import java.util.List;

/**
 * Callback CRUD pour les lignes de commande (contrôleur vers dialog).
 */
public interface LignesCommandeActions {

    List<LigneCommande> chargerLignes();

    boolean creerLigne(LigneCommande ligne);

    boolean modifierLigne(LigneCommande ligne);

    boolean supprimerLigne(int ligneId);

    /** Retourne le nombre ajouté, ou -1 en cas d'erreur. */
    int ajouterProduitsEnAlerte(List<LigneCommande> lignesExistantes);
}
