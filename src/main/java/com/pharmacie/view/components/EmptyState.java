package com.pharmacie.view.components;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.VBox;

/**
 * Composant reutilisable pour les etats vides des tables.
 * Trois variantes: chargement, aucun resultat, base vide.
 */
public class EmptyState extends VBox {

    public EmptyState(Node icon, String title, String subtitle) {
        getStyleClass().add("empty-state");
        setAlignment(Pos.CENTER);
        setSpacing(8);

        if (icon != null) {
            icon.getStyleClass().add("empty-state-icon");
            getChildren().add(icon);
        }

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("empty-state-title");

        getChildren().add(titleLabel);

        if (subtitle != null && !subtitle.isEmpty()) {
            Label subtitleLabel = new Label(subtitle);
            subtitleLabel.getStyleClass().add("empty-state-subtitle");
            subtitleLabel.setWrapText(true);
            getChildren().add(subtitleLabel);
        }
    }

    /**
     * Etat de chargement avec spinner.
     */
    public static EmptyState chargement() {
        ProgressIndicator spinner = new ProgressIndicator();
        spinner.setMaxSize(40, 40);
        return new EmptyState(spinner, "Chargement en cours...", null);
    }

    /**
     * Etat aucun resultat pour une recherche.
     */
    public static EmptyState aucunResultat(String query) {
        return new EmptyState(null, "Aucun resultat pour \"" + query + "\"",
                "Essayez avec d'autres termes de recherche");
    }

    /**
     * Etat base vide pour une entite.
     */
    public static EmptyState aucuneDonnee(String entityName) {
        return new EmptyState(null, "Aucun " + entityName + " enregistre",
                "Cliquez sur \"Ajouter\" pour creer le premier " + entityName);
    }
}
