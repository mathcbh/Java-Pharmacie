package com.pharmacie.util;

/**
 * Classe utilitaire pour le formatage centralisé des valeurs monétaires.
 * Assure un affichage cohérent dans toute l'application.
 */
public class FormatUtils {

    /**
     * Formate un montant en euros avec 2 décimales.
     * Exemple : 42.5 → "42.50 €"
     *
     * @param montant le montant à formater
     * @return la chaîne formatée
     */
    public static String formaterMonnaie(double montant) {
        return String.format("%.2f €", montant);
    }

    /**
     * Formate un montant en euros sans décimales.
     * Exemple : 1250.0 → "1250 €"
     *
     * @param montant le montant à formater
     * @return la chaîne formatée
     */
    public static String formaterMonnaieEntiere(double montant) {
        return String.format("%.0f €", montant);
    }

    /**
     * Formate un montant comme total avec le préfixe "Total: ".
     * Exemple : 42.5 → "Total: 42.50 €"
     *
     * @param montant le montant à formater
     * @return la chaîne formatée avec préfixe
     */
    public static String formaterTotal(double montant) {
        return "Total: " + formaterMonnaie(montant);
    }
}
