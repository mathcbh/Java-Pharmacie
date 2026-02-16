package com.pharmacie.view.dialogs;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.Control;
import javafx.scene.control.DialogPane;
import javafx.scene.layout.GridPane;

/**
 * Utilitaires partagés par les dialogues de l'application.
 */
public class DialogUtils {

    private DialogUtils() {
    }

    /** Charge la feuille de style dashboard.css sur le DialogPane. */
    public static void chargerCss(DialogPane dialogPane) {
        try {
            dialogPane.getStylesheets().add(
                DialogUtils.class.getResource("/css/dashboard.css").toExternalForm());
        } catch (Exception e) {
            // Ignore
        }
    }

    /** Crée un GridPane avec les espacements standards (15, 15, Insets 20). */
    public static GridPane creerGrille() {
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(20));
        return grid;
    }

    /** Demande le focus sur un contrôle après affichage du dialogue. */
    public static void focusSur(final Control controle) {
        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                controle.requestFocus();
            }
        });
    }
}
