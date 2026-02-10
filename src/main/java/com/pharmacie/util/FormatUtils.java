package com.pharmacie.util;

public class FormatUtils {

    /** 42.5 → "42.50 €" */
    public static String formaterMonnaie(double montant) {
        return String.format("%.2f €", montant);
    }

    /** 1250.0 → "1250 €" */
    public static String formaterMonnaieEntiere(double montant) {
        return String.format("%.0f €", montant);
    }

    /** 42.5 → "Total: 42.50 €" */
    public static String formaterTotal(double montant) {
        return "Total: " + formaterMonnaie(montant);
    }
}
