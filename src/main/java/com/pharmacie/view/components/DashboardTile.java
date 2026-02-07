package com.pharmacie.view.components;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * Carte blanche générique pour contenir des graphiques, tableaux, etc.
 * Inspirée de DashboardFx Tile component.
 */
public class DashboardTile extends VBox {

    private Label titleLabel;
    private Node content;

    public DashboardTile(String title, Node content) {
        this.content = content;

        setSpacing(10);
        setAlignment(Pos.TOP_LEFT);
        setFillWidth(true);

        getStyleClass().add("dashboard-tile");

        titleLabel = new Label(title);
        titleLabel.getStyleClass().add("tile-title");
        titleLabel.setWrapText(true);
        titleLabel.setMaxWidth(Double.MAX_VALUE);

        VBox.setVgrow(content, javafx.scene.layout.Priority.ALWAYS);

        getChildren().addAll(titleLabel, content);
    }

    public void setTitle(String title) {
        titleLabel.setText(title);
    }

    public void setContent(Node newContent) {
        getChildren().remove(content);
        this.content = newContent;
        getChildren().add(newContent);
    }
}
