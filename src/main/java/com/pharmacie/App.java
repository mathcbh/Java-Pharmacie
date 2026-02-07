package com.pharmacie;

import atlantafx.base.theme.CupertinoLight;
import com.pharmacie.util.DatabaseInitializer;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Point d'entrée principal de l'application SGPA
 * Système de Gestion Pharmacie Avancé
 */
public class App extends Application {

    private static final String APP_CSS = "/css/dashboard.css";

    @Override
    public void start(Stage primaryStage) throws Exception {
        Application.setUserAgentStylesheet(new CupertinoLight().getUserAgentStylesheet());

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root, 900, 600);
        scene.getStylesheets().add(getClass().getResource(APP_CSS).toExternalForm());

        primaryStage.setScene(scene);
        primaryStage.setTitle("SGPA - Connexion");
        primaryStage.setMinWidth(400);
        primaryStage.setMinHeight(500);
        primaryStage.setMaximized(true);
        primaryStage.show();
    }

    @Override
    public void init() throws Exception {
        super.init();
        DatabaseInitializer.initialiser();
        // TODO: Lancer le thread de prédiction ML (bonus - Phase 8)
    }

    public static void main(String[] args) {
        launch(args);
    }
}
