package com.pharmacie.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.util.Optional;

/**
 * Classe utilitaire pour afficher des alertes JavaFX.
 * Centralise les méthodes d'affichage pour éviter la duplication dans les contrôleurs.
 */
public class AlertUtils {

    private static final String APP_CSS = "/css/dashboard.css";

    private static void applyTheme(Alert alert) {
        try {
            alert.getDialogPane().getStylesheets().add(AlertUtils.class.getResource(APP_CSS).toExternalForm());
        } catch (Exception e) {
            // Ignore
        }
    }

    /**
     * Affiche une alerte de succès (information).
     *
     * @param message Le message à afficher
     */
    public static void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Succès");
        alert.setHeaderText(null);
        alert.setContentText(message);
        applyTheme(alert);
        alert.showAndWait();
    }

    /**
     * Affiche une alerte d'avertissement.
     *
     * @param title Le titre de l'alerte
     * @param message Le message à afficher
     */
    public static void showWarning(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        applyTheme(alert);
        alert.showAndWait();
    }

    /**
     * Affiche une alerte d'erreur.
     *
     * @param title Le titre de l'alerte
     * @param message Le message à afficher
     */
    public static void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        applyTheme(alert);
        alert.showAndWait();
    }

    /**
     * Affiche une boîte de dialogue de confirmation.
     *
     * @param title Le titre de la boîte de dialogue
     * @param message Le message à afficher
     * @return true si l'utilisateur a cliqué sur OK, false sinon
     */
    public static boolean showConfirm(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText(title);
        alert.setContentText(message);
        applyTheme(alert);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }
}
