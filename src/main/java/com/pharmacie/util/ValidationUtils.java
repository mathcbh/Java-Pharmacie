package com.pharmacie.util;

/**
 * Utilitaires de validation partagés entre les vues.
 */
public class ValidationUtils {

    /**
     * Vérifie qu'un texte représente un prix valide (nombre >= 0).
     * Accepte la virgule comme séparateur décimal.
     *
     * @param text le texte à valider
     * @return true si le texte est un prix valide
     */
    public static boolean estPrixValide(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }
        try {
            double price = Double.parseDouble(text.replace(",", "."));
            return price >= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Parse un texte de prix en double.
     * Accepte la virgule comme séparateur décimal.
     *
     * @param text le texte à parser
     * @return le prix en double
     * @throws NumberFormatException si le texte n'est pas un nombre valide
     */
    public static double extrairePrix(String text) {
        return Double.parseDouble(text.replace(",", "."));
    }
}
