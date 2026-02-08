package com.pharmacie;

import atlantafx.base.theme.CupertinoLight;
import com.pharmacie.util.DatabaseInitializer;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.text.Font;
import javafx.stage.Stage;

/**
 * Point d'entrée principal de l'application Dauphine Pharmacie
 */
public class App extends Application {

    private static final String APP_CSS = "/css/dashboard.css";

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Charger la police Inter (bundlée) pour éviter les problèmes de rendu SF Pro
        Font.loadFont(getClass().getResourceAsStream("/fonts/Inter-Regular.ttf"), 13);
        Font.loadFont(getClass().getResourceAsStream("/fonts/Inter-Medium.ttf"), 13);
        Font.loadFont(getClass().getResourceAsStream("/fonts/Inter-SemiBold.ttf"), 13);
        Font.loadFont(getClass().getResourceAsStream("/fonts/Inter-Bold.ttf"), 13);
        Font.loadFont(getClass().getResourceAsStream("/fonts/Inter-ExtraBold.ttf"), 13);
        Font.loadFont(getClass().getResourceAsStream("/fonts/Inter-Black.ttf"), 13);

        Application.setUserAgentStylesheet(new CupertinoLight().getUserAgentStylesheet());

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root, 900, 600);
        scene.getStylesheets().add(getClass().getResource(APP_CSS).toExternalForm());

        primaryStage.setScene(scene);
        primaryStage.setTitle("Dauphine Pharmacie - Connexion");
        primaryStage.setMinWidth(400);
        primaryStage.setMinHeight(500);
        primaryStage.setMaximized(true);
        primaryStage.show();
    }

    @Override
    public void init() throws Exception {
        super.init();
        DatabaseInitializer.initialiser();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
