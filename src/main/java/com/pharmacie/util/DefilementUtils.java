package com.pharmacie.util;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.util.Duration;

/** Adapté du projet DashboardFx (Gleidson Neves da Silveira). */
public class DefilementUtils {

    public static Timeline defilerVers(ScrollPane scrollPane, Node node) {
        double heightViewPort = scrollPane.getViewportBounds().getHeight();
        double heightScrollPane = scrollPane.getContent().getBoundsInLocal().getHeight();
        double y = node.getBoundsInParent().getMaxY();

        Timeline timeline = new Timeline();
        double yEnd = calculerPositionDefilement(y, heightViewPort, heightScrollPane);

        timeline.getKeyFrames().addAll(
                new KeyFrame(Duration.ZERO, new KeyValue(
                        scrollPane.vvalueProperty(), scrollPane.getVvalue()
                )),
                new KeyFrame(Duration.millis(200), new KeyValue(
                        scrollPane.vvalueProperty(), yEnd
                ))
        );

        timeline.play();
        return timeline;
    }

    public static double getPositionDefilement(ScrollPane scrollPane, Node node) {
        double heightViewPort = scrollPane.getViewportBounds().getHeight();
        double heightScrollPane = scrollPane.getContent().getBoundsInLocal().getHeight();
        double y = node.getBoundsInParent().getMaxY() + 200;

        return calculerPositionDefilement(y, heightViewPort, heightScrollPane);
    }

    private static double calculerPositionDefilement(double y, double heightViewPort, double heightScrollPane) {
        double yEnd;

        if (y < (heightViewPort / 2)) {
            // Le nœud est dans la moitié supérieure - défiler en haut
            yEnd = 0;
        } else if ((y >= (heightViewPort / 2)) && (y <= (heightScrollPane - heightViewPort / 2))) {
            // Le nœud est au milieu - le centrer
            yEnd = (y - (heightViewPort / 2)) / (heightScrollPane - heightViewPort);
        } else {
            // Le nœud est dans la moitié inférieure - défiler en bas
            yEnd = 1;
        }

        return yEnd;
    }
}
