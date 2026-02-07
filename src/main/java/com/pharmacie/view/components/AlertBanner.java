package com.pharmacie.view.components;

import com.pharmacie.util.Icons;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

/**
 * Alert banner component for displaying notifications and alerts.
 * Adapted from DashboardFx notification system.
 */
public class AlertBanner extends HBox {

    public enum AlertType {
        INFO("#3498db"),
        SUCCESS("#2ecc71"),
        WARNING("#f39c12"),
        DANGER("#e74c3c");

        private final String color;

        AlertType(String color) {
            this.color = color;
        }

        public String getColor() {
            return color;
        }
    }

    private final Label messageLabel;
    private final Button closeButton;

    public AlertBanner(String message, AlertType type) {
        this(message, type, true);
    }

    public AlertBanner(String message, AlertType type, boolean dismissible) {
        setSpacing(10);
        setAlignment(Pos.CENTER_LEFT);
        setPadding(new Insets(12, 15, 12, 15));

        // Style based on type
        setStyle(
            "-fx-background-color: " + type.getColor() + ";" +
            "-fx-background-radius: 8px;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 5, 0, 0, 2);"
        );

        // Icon based on type
        Node iconNode;
        switch (type) {
            case INFO:
                iconNode = Icons.withColor(Icons.info(), "white");
                break;
            case SUCCESS:
                iconNode = Icons.withColor(Icons.success(), "white");
                break;
            case WARNING:
                iconNode = Icons.withColor(Icons.warning(), "white");
                break;
            case DANGER:
            default:
                iconNode = Icons.withColor(Icons.error(), "white");
                break;
        }

        // Message
        messageLabel = new Label(message);
        messageLabel.setStyle("-fx-text-fill: white; -fx-font-size: 13px; -fx-wrap-text: true;");
        messageLabel.setWrapText(true);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Close button
        closeButton = new Button("×");
        closeButton.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 20px;" +
            "-fx-font-weight: bold;" +
            "-fx-cursor: hand;" +
            "-fx-padding: 0 5 0 5;"
        );
        closeButton.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                if (getParent() != null) {
                    ((javafx.scene.layout.Pane) getParent()).getChildren().remove(AlertBanner.this);
                }
            }
        });

        getChildren().addAll(iconNode, messageLabel, spacer);

        if (dismissible) {
            getChildren().add(closeButton);
        }
    }

    public void setMessage(String message) {
        messageLabel.setText(message);
    }

    public void setOnClose(final Runnable action) {
        closeButton.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                action.run();
                if (getParent() != null) {
                    ((javafx.scene.layout.Pane) getParent()).getChildren().remove(AlertBanner.this);
                }
            }
        });
    }

    // Factory methods
    public static AlertBanner info(String message) {
        return new AlertBanner(message, AlertType.INFO);
    }

    public static AlertBanner success(String message) {
        return new AlertBanner(message, AlertType.SUCCESS);
    }

    public static AlertBanner warning(String message) {
        return new AlertBanner(message, AlertType.WARNING);
    }

    public static AlertBanner danger(String message) {
        return new AlertBanner(message, AlertType.DANGER);
    }
}
