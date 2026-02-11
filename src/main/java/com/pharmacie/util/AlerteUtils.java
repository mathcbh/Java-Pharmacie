package com.pharmacie.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.util.Optional;

public class AlerteUtils {

    private static final String APP_CSS = "/css/dashboard.css";

    private static void appliquerTheme(Alert alert) {
        try {
            alert.getDialogPane().getStylesheets().add(AlerteUtils.class.getResource(APP_CSS).toExternalForm());
        } catch (Exception e) {
            // Ignore
        }
    }

    public static void afficherSucces(String message) {
        com.pharmacie.view.components.Toast.succes(message);
    }

    public static void afficherAvertissement(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        appliquerTheme(alert);
        alert.showAndWait();
    }

    public static void afficherErreur(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        appliquerTheme(alert);
        alert.showAndWait();
    }

    public static boolean confirmer(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText(title);
        alert.setContentText(message);
        appliquerTheme(alert);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }
}
