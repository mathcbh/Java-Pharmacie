package com.pharmacie.view.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;


/**
 * Item avec label, barre de progression et pourcentage.
 */
public class ProgressItem extends VBox {

    private Label titleLabel;
    private Label percentLabel;
    private ProgressBar progressBar;

    public ProgressItem(String title, double progress, String color) {
        setSpacing(8);
        
        HBox topRow = new HBox();
        topRow.setAlignment(Pos.CENTER_LEFT);
        topRow.setSpacing(10);

        titleLabel = new Label(title);
        titleLabel.getStyleClass().add("progress-title");
        titleLabel.setWrapText(true);

        HBox spacer = new HBox();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        percentLabel = new Label(String.format("%.0f%%", progress * 100));
        percentLabel.getStyleClass().add("progress-percent");

        topRow.getChildren().addAll(titleLabel, spacer, percentLabel);

        progressBar = new ProgressBar(progress);
        progressBar.setMaxWidth(Double.MAX_VALUE);
        progressBar.setPrefHeight(8);
        progressBar.getStyleClass().add("progress-track");
        progressBar.setStyle("-fx-accent: " + color + ";");

        getChildren().addAll(topRow, progressBar);
    }

    public void setProgress(double progress) {
        progressBar.setProgress(progress);
        percentLabel.setText(String.format("%.0f%%", progress * 100));
    }
}
