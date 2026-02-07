package com.pharmacie.model;

/**
 * Contextes de sécurité pour les vérifications de droits.
 * Chaque valeur correspond à un module fonctionnel protégé.
 */
public enum SecurityContext {

    MEDICAMENTS("les médicaments"),
    FOURNISSEURS("les fournisseurs"),
    UTILISATEURS("les utilisateurs"),
    COMMANDES("les commandes"),
    STOCK("le stock");

    private final String label;

    SecurityContext(String label) {
        this.label = label;
    }

    /**
     * Retourne le libellé utilisé dans les messages d'erreur.
     *
     * @return le libellé du contexte (ex: "les médicaments")
     */
    public String getLabel() {
        return label;
    }
}
