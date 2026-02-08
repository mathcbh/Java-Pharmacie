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
    private static final int DASHBOARD_MIN_WIDTH = 1024;
    private static final int DASHBOARD_MIN_HEIGHT = 700;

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
        loginButton.setText("Connexion...");

        executor.execute(new Runnable() {
            public void run() {
                try {
                    final Utilisateur utilisateur = authentificationService.connexion(login, password);
                    Platform.runLater(new Runnable() {
                        public void run() {
                            loginButton.setText("Se connecter");
                            ouvrirDashboard();
                        }
                    });
                } catch (final AuthentificationException e) {
                    Platform.runLater(new Runnable() {
                        public void run() {
                            loginButton.setText("Se connecter");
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

            final Stage stage = (Stage) loginButton.getScene().getWindow();
            final Parent loginRoot = loginButton.getScene().getRoot();
            final Scene dashScene = new Scene(root, DASHBOARD_WIDTH, DASHBOARD_HEIGHT);
            dashScene.getStylesheets().add(getClass().getResource(APP_CSS).toExternalForm());

            javafx.animation.FadeTransition fadeOut = new javafx.animation.FadeTransition(
                    javafx.util.Duration.millis(200), loginRoot);
            fadeOut.setToValue(0);
            fadeOut.setOnFinished(new javafx.event.EventHandler<javafx.event.ActionEvent>() {
                @Override
                public void handle(javafx.event.ActionEvent e) {
                    stage.setScene(dashScene);
                    stage.setTitle("Dauphine Pharmacie - Dashboard");
                    stage.setMinWidth(DASHBOARD_MIN_WIDTH);
                    stage.setMinHeight(DASHBOARD_MIN_HEIGHT);
                    stage.setMaximized(true);
                }
            });
            fadeOut.play();

        } catch (IOException e) {
            Throwable cause = e;
            while (cause.getCause() != null) {
                cause = cause.getCause();
            }
            afficherErreur("Erreur lors de l'ouverture du dashboard: " + cause.getMessage());
        }
    }
}
