package com.pharmacie.util;

import javafx.geometry.Insets;

/**
 * Constantes de spacing basées sur une grille de 4px.
 * Utilisées pour uniformiser les paddings/spacings dans le code Java.
 */
public final class Spacing {

    private Spacing() {
        // Utility class
    }

    /** 4px */
    public static final double XS = 4;
    /** 8px */
    public static final double SM = 8;
    /** 12px */
    public static final double MD = 12;
    /** 16px */
    public static final double LG = 16;
    /** 20px */
    public static final double XL = 20;
    /** 24px */
    public static final double XXL = 24;
    /** 32px */
    public static final double XXXL = 32;
    /** 40px */
    public static final double XXXXL = 40;

    /** Insets uniformes de 4px */
    public static final Insets INSETS_XS = new Insets(XS);
    /** Insets uniformes de 8px */
    public static final Insets INSETS_SM = new Insets(SM);
    /** Insets uniformes de 12px */
    public static final Insets INSETS_MD = new Insets(MD);
    /** Insets uniformes de 16px */
    public static final Insets INSETS_LG = new Insets(LG);
    /** Insets uniformes de 20px */
    public static final Insets INSETS_XL = new Insets(XL);
    /** Insets uniformes de 24px */
    public static final Insets INSETS_XXL = new Insets(XXL);
}
