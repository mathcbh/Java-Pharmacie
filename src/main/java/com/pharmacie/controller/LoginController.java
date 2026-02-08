package com.pharmacie.controller;

import com.pharmacie.controller.service.IAuthentificationService;
import com.pharmacie.controller.service.AuthentificationService;
import com.pharmacie.exception.AuthentificationException;
import com.pharmacie.model.Utilisateur;
import com.pharmacie.util.ExecutorFactory;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.concurrent.ExecutorService;

/**
 * Contrôleur pour l'écran de connexion.
 */
public class LoginController {

    private static final String APP_CSS = "/css/dashboard.css";
    private static final int DASHBOARD_WIDTH = 1200;
    private static final int DASHBOARD_HEIGHT = 800;
    private static final int DASHBOARD_MIN_WIDTH = 1920;
    private static final int DASHBOARD_MIN_HEIGHT = 1080;

    @FXML
    private TextField loginField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    @FXML
    private Button loginButton;

    private IAuthentificationService authentificationService;
    private final ExecutorService executor = ExecutorFactory.creerExecutor(1);

    public LoginController() {
        this.authentificationService = new AuthentificationService();
    }

    /**
     * Initialise le contrôleur.
     */
    @FXML
    public void initialize() {
        errorLabel.setVisible(false);
    }

    /**
     * Gère la tentative de connexion.
     * L'authentification (BCrypt + DB) est exécutée sur un thread background
     * pour ne pas bloquer le thread JavaFX.
     */
    @FXML
    private void handleLogin() {
        final String login = loginField.getText();
        final String password = passwordField.getText();

        if (login == null || login.trim().isEmpty()) {
            afficherErreur("Veuillez entrer votre login");
            return;
        }

        if (password == null || password.trim().isEmpty()) {
            afficherErreur("Veuillez entrer votre mot de passe");
            return;
        }

        loginButton.setDisable(true);
        errorLabel.setVisible(false);

        executor.execute(new Runnable() {
            public void run() {
                try {
                    final Utilisateur utilisateur = authentificationService.connexion(login, password);
                    Platform.runLater(new Runnable() {
                        public void run() {
                            ouvrirDashboard();
                        }
                    });
                } catch (final AuthentificationException e) {
                    Platform.runLater(new Runnable() {
                        public void run() {
                            afficherErreur(e.getMessage());
                            loginButton.setDisable(false);
                        }
                    });
                }
            }
        });
    }

    /**
     * Affiche un message d'erreur.
     *
     * @param message le message à afficher
     */
    private void afficherErreur(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }

    /**
     * Ouvre le dashboard après connexion réussie.
     */
    private void ouvrirDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/dashboard.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) loginButton.getScene().getWindow();
            Scene scene = new Scene(root, DASHBOARD_WIDTH, DASHBOARD_HEIGHT);
            scene.getStylesheets().add(getClass().getResource(APP_CSS).toExternalForm());
            stage.setScene(scene);
            stage.setTitle("Dauphine Pharmacie - Dashboard");
            stage.setMinWidth(DASHBOARD_MIN_WIDTH);
            stage.setMinHeight(DASHBOARD_MIN_HEIGHT);
            stage.setMaximized(true);

        } catch (IOException e) {
            afficherErreur("Erreur lors de l'ouverture du dashboard: " + e.getMessage());
        }
    }
}
