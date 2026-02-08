package com.pharmacie.controller;

import com.pharmacie.model.LigneCommande;

import java.util.List;

/**
 * Interface callback pour les actions CRUD sur les lignes de commande.
 * Implémentée par le contrôleur, utilisée par le dialog.
 * Les exceptions sont gérées par le contrôleur, pas par la vue.
 */
public interface LignesCommandeActions {

    /**
     * Charge les lignes de commande. Retourne une liste vide en cas d'erreur.
     */
    List<LigneCommande> chargerLignes();

    /**
     * Crée une ligne de commande. Retourne true si succès, false sinon.
     */
    boolean creerLigne(LigneCommande ligne);

    /**
     * Modifie une ligne de commande. Retourne true si succès, false sinon.
     */
    boolean modifierLigne(LigneCommande ligne);

    /**
     * Supprime une ligne de commande. Retourne true si succès, false sinon.
     */
    boolean supprimerLigne(int ligneId);

    /**
     * Ajoute les produits en alerte de stock bas. Retourne le nombre ajouté (-1 en cas d'erreur).
     */
    int ajouterProduitsEnAlerte(List<LigneCommande> lignesExistantes);
}
