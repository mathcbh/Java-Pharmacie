package com.pharmacie.util;

import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.shape.SVGPath;

/**
 * Icônes SVG pour l'application - Style minimaliste Linux/GTK.
 * Remplace tous les emojis par des icônes vectorielles cohérentes.
 */
public class Icons {

    private static final String DEFAULT_FILL = "#1d1d1f";
    private static final double DEFAULT_SIZE = 16;

    // ==================== NAVIGATION ====================

    public static Node dashboard() {
        return createIcon("M3 13h8V3H3v10zm0 8h8v-6H3v6zm10 0h8V11h-8v10zm0-18v6h8V3h-8z", 24);
    }

    public static Node medicament() {
        return createIcon("M19.5 3.5L18 2l-1.5 1.5L15 2l-1.5 1.5L12 2l-1.5 1.5L9 2 7.5 3.5 6 2v14H3v3c0 1.66 1.34 3 3 3h12c1.66 0 3-1.34 3-3V2l-1.5 1.5zM19 19c0 .55-.45 1-1 1s-1-.45-1-1v-3H8V5h11v14z", 24);
    }

    public static Node sales() {
        return createIcon("M18 17H6v-2h12v2zm0-4H6v-2h12v2zm0-4H6V7h12v2zM3 22l1.5-1.5L6 22l1.5-1.5L9 22l1.5-1.5L12 22l1.5-1.5L15 22l1.5-1.5L18 22l1.5-1.5L21 22V2l-1.5 1.5L18 2l-1.5 1.5L15 2l-1.5 1.5L12 2l-1.5 1.5L9 2 7.5 3.5 6 2 4.5 3.5 3 2v20z", 24);
    }

    public static Node stock() {
        return createIcon("M20 2H4c-1 0-2 .9-2 2v3.01c0 .72.43 1.34 1 1.69V20c0 1.1 1.1 2 2 2h14c.9 0 2-.9 2-2V8.7c.57-.35 1-.97 1-1.69V4c0-1.1-1-2-2-2zm-5 12H9v-2h6v2zm5-7H4V4h16v3z", 24);
    }

    public static Node orders() {
        return createIcon("M19 3H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm-5 14H7v-2h7v2zm3-4H7v-2h10v2zm0-4H7V7h10v2z", 24);
    }

    public static Node users() {
        return createIcon("M16 11c1.66 0 2.99-1.34 2.99-3S17.66 5 16 5c-1.66 0-3 1.34-3 3s1.34 3 3 3zm-8 0c1.66 0 2.99-1.34 2.99-3S9.66 5 8 5C6.34 5 5 6.34 5 8s1.34 3 3 3zm0 2c-2.33 0-7 1.17-7 3.5V19h14v-2.5c0-2.33-4.67-3.5-7-3.5zm8 0c-.29 0-.62.02-.97.05 1.16.84 1.97 1.97 1.97 3.45V19h6v-2.5c0-2.33-4.67-3.5-7-3.5z", 24);
    }

    public static Node logout() {
        return createIcon("M17 7l-1.41 1.41L18.17 11H8v2h10.17l-2.58 2.58L17 17l5-5zM4 5h8V3H4c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h8v-2H4V5z", 24);
    }

    // ==================== ACTIONS ====================

    public static Node add() {
        return createIcon("M19 13h-6v6h-2v-6H5v-2h6V5h2v6h6v2z", 24);
    }

    public static Node edit() {
        return createIcon("M3 17.25V21h3.75L17.81 9.94l-3.75-3.75L3 17.25zM20.71 7.04c.39-.39.39-1.02 0-1.41l-2.34-2.34c-.39-.39-1.02-.39-1.41 0l-1.83 1.83 3.75 3.75 1.83-1.83z", 24);
    }

    public static Node delete() {
        return createIcon("M6 19c0 1.1.9 2 2 2h8c1.1 0 2-.9 2-2V7H6v12zM19 4h-3.5l-1-1h-5l-1 1H5v2h14V4z", 24);
    }

    public static Node refresh() {
        return createIcon("M17.65 6.35C16.2 4.9 14.21 4 12 4c-4.42 0-7.99 3.58-7.99 8s3.57 8 7.99 8c3.73 0 6.84-2.55 7.73-6h-2.08c-.82 2.33-3.04 4-5.65 4-3.31 0-6-2.69-6-6s2.69-6 6-6c1.66 0 3.14.69 4.22 1.78L13 11h7V4l-2.35 2.35z", 24);
    }

    public static Node search() {
        return createIcon("M15.5 14h-.79l-.28-.27C15.41 12.59 16 11.11 16 9.5 16 5.91 13.09 3 9.5 3S3 5.91 3 9.5 5.91 16 9.5 16c1.61 0 3.09-.59 4.23-1.57l.27.28v.79l5 4.99L20.49 19l-4.99-5zm-6 0C7.01 14 5 11.99 5 9.5S7.01 5 9.5 5 14 7.01 14 9.5 11.99 14 9.5 14z", 24);
    }

    public static Node save() {
        return createIcon("M17 3H5c-1.11 0-2 .9-2 2v14c0 1.1.89 2 2 2h14c1.1 0 2-.9 2-2V7l-4-4zm-5 16c-1.66 0-3-1.34-3-3s1.34-3 3-3 3 1.34 3 3-1.34 3-3 3zm3-10H5V5h10v4z", 24);
    }

    public static Node close() {
        return createIcon("M19 6.41L17.59 5 12 10.59 6.41 5 5 6.41 10.59 12 5 17.59 6.41 19 12 13.41 17.59 19 19 17.59 13.41 12z", 24);
    }

    public static Node check() {
        return createIcon("M9 16.17L4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41z", 24);
    }

    // ==================== STATUS ====================

    public static Node notification() {
        return createIcon("M12 22c1.1 0 2-.9 2-2h-4c0 1.1.89 2 2 2zm6-6v-5c0-3.07-1.64-5.64-4.5-6.32V4c0-.83-.67-1.5-1.5-1.5s-1.5.67-1.5 1.5v.68C7.63 5.36 6 7.92 6 11v5l-2 2v1h16v-1l-2-2z", 24);
    }

    public static Node warning() {
        return createIcon("M1 21h22L12 2 1 21zm12-3h-2v-2h2v2zm0-4h-2v-4h2v4z", 24);
    }

    public static Node info() {
        return createIcon("M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 15h-2v-6h2v6zm0-8h-2V7h2v2z", 24);
    }

    public static Node success() {
        return createIcon("M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z", 24);
    }

    public static Node error() {
        return createIcon("M12 2C6.47 2 2 6.47 2 12s4.47 10 10 10 10-4.47 10-10S17.53 2 12 2zm5 13.59L15.59 17 12 13.41 8.41 17 7 15.59 10.59 12 7 8.41 8.41 7 12 10.59 15.59 7 17 8.41 13.41 12 17 15.59z", 24);
    }

    // ==================== MISC ====================

    public static Node pill() {
        return createIcon("M4.22 11.29l6.07-6.07a4.5 4.5 0 016.36 6.36l-6.07 6.07a4.5 4.5 0 01-6.36-6.36zm1.42 1.42a2.5 2.5 0 003.54 3.54l2.12-2.12-3.54-3.54-2.12 2.12z", 24);
    }

    public static Node cart() {
        return createIcon("M7 18c-1.1 0-1.99.9-1.99 2S5.9 22 7 22s2-.9 2-2-.9-2-2-2zM1 2v2h2l3.6 7.59-1.35 2.45c-.16.28-.25.61-.25.96 0 1.1.9 2 2 2h12v-2H7.42c-.14 0-.25-.11-.25-.25l.03-.12.9-1.63h7.45c.75 0 1.41-.41 1.75-1.03l3.58-6.49c.08-.14.12-.31.12-.48 0-.55-.45-1-1-1H5.21l-.94-2H1zm16 16c-1.1 0-1.99.9-1.99 2s.89 2 1.99 2 2-.9 2-2-.9-2-2-2z", 24);
    }

    public static Node calendar() {
        return createIcon("M19 3h-1V1h-2v2H8V1H6v2H5c-1.11 0-1.99.9-1.99 2L3 19c0 1.1.89 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm0 16H5V8h14v11zM9 10H7v2h2v-2zm4 0h-2v2h2v-2zm4 0h-2v2h2v-2z", 24);
    }

    public static Node receipt() {
        return createIcon("M18 17H6v-2h12v2zm0-4H6v-2h12v2zm0-4H6V7h12v2zM3 22l1.5-1.5L6 22l1.5-1.5L9 22l1.5-1.5L12 22l1.5-1.5L15 22l1.5-1.5L18 22l1.5-1.5L21 22V2l-1.5 1.5L18 2l-1.5 1.5L15 2l-1.5 1.5L12 2l-1.5 1.5L9 2 7.5 3.5 6 2 4.5 3.5 3 2v20z", 24);
    }

    public static Node chevronDown() {
        return createIcon("M16.59 8.59L12 13.17 7.41 8.59 6 10l6 6 6-6z", 24);
    }

    public static Node menu() {
        return createIcon("M3 18h18v-2H3v2zm0-5h18v-2H3v2zm0-7v2h18V6H3z", 24);
    }

    // ==================== BRANDING ====================

    /**
     * Croix de pharmacie - Logo principal.
     * Design minimaliste style Apple.
     */
    public static Node pharmacyCross() {
        // Croix grecque simple (forme de +)
        return createIcon("M11 2v7H4v6h7v7h6v-7h7V9h-7V2h-6z", 24);
    }

    /**
     * Croix de pharmacie avec couleur verte traditionnelle.
     */
    public static Node pharmacyCrossGreen() {
        return withColor(pharmacyCross(), "#34C759");
    }

    /**
     * Croix de pharmacie avec couleur accent (violet).
     */
    public static Node pharmacyCrossAccent() {
        return withColor(pharmacyCross(), "#5856D6");
    }

    // ==================== SETUP METHODS ====================

    /**
     * Configure les icônes CRUD standard (ajouter, modifier, supprimer, rafraîchir).
     *
     * @param add bouton ajouter
     * @param edit bouton modifier
     * @param delete bouton supprimer
     * @param refresh bouton rafraîchir
     */
    public static void setupCrudIcons(Button add, Button edit, Button delete, Button refresh) {
        if (add != null) {
            add.setGraphic(Icons.add());
        }
        if (edit != null) {
            edit.setGraphic(Icons.edit());
        }
        if (delete != null) {
            delete.setGraphic(Icons.delete());
        }
        if (refresh != null) {
            refresh.setGraphic(Icons.refresh());
        }
    }

    // ==================== HELPER METHODS ====================

    private static Node createIcon(String svgPath, double viewBoxSize) {
        return createIcon(svgPath, viewBoxSize, DEFAULT_SIZE, DEFAULT_FILL);
    }

    private static Node createIcon(String svgPath, double viewBoxSize, double size, String fill) {
        SVGPath path = new SVGPath();
        path.setContent(svgPath);
        path.setFill(javafx.scene.paint.Color.web(fill));

        double scale = size / viewBoxSize;

        Group group = new Group(path);
        group.setScaleX(scale);
        group.setScaleY(scale);

        return group;
    }

    /**
     * Crée une icône avec une couleur personnalisée.
     */
    public static Node withColor(Node icon, String hexColor) {
        if (icon instanceof Group) {
            Group group = (Group) icon;
            for (Node child : group.getChildren()) {
                if (child instanceof SVGPath) {
                    ((SVGPath) child).setFill(javafx.scene.paint.Color.web(hexColor));
                }
            }
        }
        return icon;
    }

    /**
     * Crée une icône avec une taille personnalisée.
     */
    public static Node withSize(Node icon, double size) {
        double currentScale = icon.getScaleX();
        double factor = size / (DEFAULT_SIZE * currentScale / currentScale);
        icon.setScaleX(size / DEFAULT_SIZE);
        icon.setScaleY(size / DEFAULT_SIZE);
        return icon;
    }
}
