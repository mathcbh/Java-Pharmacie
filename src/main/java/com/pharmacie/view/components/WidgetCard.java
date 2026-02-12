package com.pharmacie.view.components;

import com.pharmacie.util.IconeUtils;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * WidgetCard component - Design moderne avec icône colorée.
 * Layout: [Icon Box] [Value + Label]
 */
public class WidgetCard extends HBox {

    private Label valueLabel;
    private Label textLabel;
    private StackPane iconBox;

    public WidgetCard(Node icon, String value, String text, String accentColor) {
        getStyleClass().add("widget-card");
        setAlignment(Pos.CENTER_LEFT);
        setSpacing(20);

        // Icon box avec fond coloré
        iconBox = new StackPane();
        iconBox.getStyleClass().add("widget-icon-box");
        iconBox.setStyle("-fx-background-color: " + accentColor + "15;");
        iconBox.getChildren().add(icon);

        // Contenu: valeur + label
        VBox content = new VBox(4);
        content.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(content, Priority.ALWAYS);

        valueLabel = new Label(value);
        valueLabel.getStyleClass().add("widget-value");

        textLabel = new Label(text);
        textLabel.getStyleClass().add("widget-label");

        content.getChildren().addAll(valueLabel, textLabel);

        getChildren().addAll(iconBox, content);
    }

    public WidgetCard(Node icon, String value, String text) {
        this(icon, value, text, "#059669");
    }

    public WidgetCard(Node icon, String value, String text, Style style) {
        this(icon, value, text, style.getColor());
    }

    public enum Style {
        INFO("#6366F1"),
        SUCCESS("#059669"),
        WARNING("#F59E0B"),
        DANGER("#EF4444");

        private final String color;

        Style(String color) {
            this.color = color;
        }

        public String getColor() {
            return color;
        }
    }

    public void setValue(String value) {
        valueLabel.setText(value);
    }

    public void setText(String text) {
        textLabel.setText(text);
    }

    // ========== Factory methods avec couleurs distinctes ==========

    public static WidgetCard medicaments(int count) {
        String color = "#6366F1"; // Indigo
        return new WidgetCard(
            IconeUtils.avecTaille(IconeUtils.avecCouleur(IconeUtils.pilule(), color), 24),
            String.valueOf(count),
            "Médicaments",
            color
        );
    }

    public static WidgetCard ventesJour(double montant) {
        String color = "#059669"; // Emeraude
        return new WidgetCard(
            IconeUtils.avecTaille(IconeUtils.avecCouleur(IconeUtils.recu(), color), 24),
            String.format("%.0f \u20AC", montant),
            "Ventes du jour",
            color
        );
    }

    public static WidgetCard alertesStock(int count) {
        String color = "#F59E0B"; // Ambre
        return new WidgetCard(
            IconeUtils.avecTaille(IconeUtils.avecCouleur(IconeUtils.avertissement(), color), 24),
            String.valueOf(count),
            "Alertes stock",
            color
        );
    }

    public static WidgetCard commandesEnCours(int count) {
        String color = "#8B5CF6"; // Violet
        return new WidgetCard(
            IconeUtils.avecTaille(IconeUtils.avecCouleur(IconeUtils.commandes(), color), 24),
            String.valueOf(count),
            "Commandes",
            color
        );
    }

    public static WidgetCard peremption(int count) {
        String color = "#EF4444"; // Rouge
        return new WidgetCard(
            IconeUtils.avecTaille(IconeUtils.avecCouleur(IconeUtils.calendrier(), color), 24),
            String.valueOf(count),
            "Péremption proche",
            color
        );
    }

    public static WidgetCard clients(int count) {
        String color = "#10B981"; // Vert
        return new WidgetCard(
            IconeUtils.avecTaille(IconeUtils.avecCouleur(IconeUtils.utilisateurs(), color), 24),
            String.valueOf(count),
            "Clients servis",
            color
        );
    }
}
