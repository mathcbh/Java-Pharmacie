package com.pharmacie.util;

import javafx.geometry.Insets;

/** Grille de 4px pour paddings/spacings. */
public final class EspacementUtils {

    private EspacementUtils() {
        // Utility class
    }

    public static final double XS = 4;
    public static final double SM = 8;
    public static final double MD = 12;
    public static final double LG = 16;
    public static final double XL = 20;
    public static final double XXL = 24;
    public static final double XXXL = 32;
    public static final double XXXXL = 40;

    public static final Insets INSETS_XS = new Insets(XS);
    public static final Insets INSETS_SM = new Insets(SM);
    public static final Insets INSETS_MD = new Insets(MD);
    public static final Insets INSETS_LG = new Insets(LG);
    public static final Insets INSETS_XL = new Insets(XL);
    public static final Insets INSETS_XXL = new Insets(XXL);
}
