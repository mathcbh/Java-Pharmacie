package com.pharmacie.view.components;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * Carte de statistique colorée avec valeur et label.
 * Inspirée de DashboardFx.
 */
public class StatCard extends VBox {

    private Label valueLabel;
    private Label titleLabel;

    public StatCard(String title, String value, String colorClass) {
        setAlignment(Pos.CENTER);
        setMinHeight(130);
        setMaxHeight(160);
        setMinWidth(150);

        getStyleClass().addAll("stat-card", colorClass);

        valueLabel = new Label(value);
        valueLabel.getStyleClass().add("stat-value");
        valueLabel.setMaxWidth(Double.MAX_VALUE);

        titleLabel = new Label(title);
        titleLabel.getStyleClass().add("stat-label");
        titleLabel.setWrapText(true);
        titleLabel.setMaxWidth(Double.MAX_VALUE);

        getChildren().addAll(valueLabel, titleLabel);
    }

    public void setValue(String value) {
        valueLabel.setText(value);
    }

    public void setTitle(String title) {
        titleLabel.setText(title);
    }
}
