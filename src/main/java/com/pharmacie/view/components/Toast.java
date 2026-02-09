package com.pharmacie.view.components;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

/**
 * Composant Toast non-bloquant pour les notifications de succes et d'information.
 * Position: bas-droite de la zone de contenu.
 * Auto-disparition apres la duree specifiee.
 */
public class Toast extends HBox {

    private static final int MAX_VISIBLE = 3;
    private static final List<Toast> activeToasts = new ArrayList<Toast>();

    public enum Type {
        SUCCESS("toast-success"),
        INFO("toast-info"),
        WARNING("toast-warning");

        private final String styleClass;

        Type(String styleClass) {
            this.styleClass = styleClass;
        }

        public String getStyleClass() {
            return styleClass;
        }
    }

    private Toast(String message, Type type, double durationSeconds) {
        getStyleClass().addAll("toast", type.getStyleClass());
        setAlignment(Pos.CENTER_LEFT);
        setSpacing(12);
        setMaxWidth(400);
        setMinWidth(250);

        Label messageLabel = new Label(message);
        messageLabel.getStyleClass().add("toast-message");
        messageLabel.setWrapText(true);
        HBox.setHgrow(messageLabel, Priority.ALWAYS);

        Button closeBtn = new Button("\u00D7");
        closeBtn.getStyleClass().add("toast-close");
        final Toast self = this;
        closeBtn.setOnAction(new javafx.event.EventHandler<javafx.event.ActionEvent>() {
            @Override
            public void handle(javafx.event.ActionEvent e) {
                masquer(self);
            }
        });

        getChildren().addAll(messageLabel, closeBtn);

        // Auto-dismiss
        PauseTransition pause = new PauseTransition(Duration.seconds(durationSeconds));
        pause.setOnFinished(new javafx.event.EventHandler<javafx.event.ActionEvent>() {
            @Override
            public void handle(javafx.event.ActionEvent e) {
                masquer(self);
            }
        });
        pause.play();
    }

    private static void masquer(final Toast toast) {
        FadeTransition fade = new FadeTransition(Duration.millis(200), toast);
        fade.setToValue(0);
        fade.setOnFinished(new javafx.event.EventHandler<javafx.event.ActionEvent>() {
            @Override
            public void handle(javafx.event.ActionEvent e) {
                activeToasts.remove(toast);
                if (toast.getParent() instanceof Pane) {
                    ((Pane) toast.getParent()).getChildren().remove(toast);
                }
                repositionnerToasts();
            }
        });
        fade.play();
    }

    private static void repositionnerToasts() {
        int index = 0;
        for (Toast toast : activeToasts) {
            double targetY = -(12 + index * 56);
            TranslateTransition move = new TranslateTransition(Duration.millis(150), toast);
            move.setToY(targetY);
            move.play();
            index++;
        }
    }

    /**
     * Affiche un toast dans le StackPane racine.
     */
    private static void afficherDans(StackPane container, String message, Type type, double seconds) {
        if (container == null) return;

        final Toast toast = new Toast(message, type, seconds);
        StackPane.setAlignment(toast, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(toast, new javafx.geometry.Insets(0, 24, 24, 0));

        // Remove oldest if too many
        while (activeToasts.size() >= MAX_VISIBLE) {
            masquer(activeToasts.get(0));
        }

        double offsetY = -(activeToasts.size() * 56);
        toast.setTranslateY(offsetY);
        toast.setOpacity(0);

        activeToasts.add(toast);
        container.getChildren().add(toast);

        // Slide in + fade in
        FadeTransition fadeIn = new FadeTransition(Duration.millis(200), toast);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);

        TranslateTransition slideIn = new TranslateTransition(Duration.millis(200), toast);
        slideIn.setFromX(50);
        slideIn.setToX(0);

        fadeIn.play();
        slideIn.play();
    }

    // ========== PUBLIC API ==========

    private static StackPane defaultContainer;

    /**
     * Definit le conteneur par defaut pour les toasts.
     * Doit etre appele une fois au demarrage du dashboard.
     */
    public static void definirConteneurParDefaut(StackPane container) {
        defaultContainer = container;
    }

    public static void succes(String message) {
        if (!Platform.isFxApplicationThread()) {
            Platform.runLater(new Runnable() {
                @Override
                public void run() {
                    succes(message);
                }
            });
            return;
        }
        afficherDans(defaultContainer, message, Type.SUCCESS, 3);
    }

    public static void information(String message) {
        if (!Platform.isFxApplicationThread()) {
            Platform.runLater(new Runnable() {
                @Override
                public void run() {
                    information(message);
                }
            });
            return;
        }
        afficherDans(defaultContainer, message, Type.INFO, 3);
    }

    public static void avertissement(String message) {
        if (!Platform.isFxApplicationThread()) {
            Platform.runLater(new Runnable() {
                @Override
                public void run() {
                    avertissement(message);
                }
            });
            return;
        }
        afficherDans(defaultContainer, message, Type.WARNING, 5);
    }
}
