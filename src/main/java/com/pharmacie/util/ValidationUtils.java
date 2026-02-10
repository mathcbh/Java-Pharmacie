package com.pharmacie.util;

public class ValidationUtils {

    /** Accepte la virgule comme séparateur décimal. */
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

    /** Accepte la virgule comme séparateur décimal. */
    public static double extrairePrix(String text) {
        return Double.parseDouble(text.replace(",", "."));
    }
}
