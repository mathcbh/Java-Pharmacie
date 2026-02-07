package com.pharmacie.util;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.util.Duration;

/**
 * Utility class for smooth scrolling animations.
 * Adapted from DashboardFx project.
 *
 * @author Gleidson Neves da Silveira (original)
 */
public class ScrollUtils {

    /**
     * Smoothly scroll to a specific node within a ScrollPane.
     *
     * @param scrollPane The ScrollPane to scroll
     * @param node The target node to scroll to
     * @return The Timeline animation (can be used to chain actions)
     */
    public static Timeline scrollTo(ScrollPane scrollPane, Node node) {
        double heightViewPort = scrollPane.getViewportBounds().getHeight();
        double heightScrollPane = scrollPane.getContent().getBoundsInLocal().getHeight();
        double y = node.getBoundsInParent().getMaxY();

        Timeline timeline = new Timeline();
        double yEnd = calculateScrollPosition(y, heightViewPort, heightScrollPane);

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

    /**
     * Calculate the scroll position for a given Y coordinate.
     *
     * @param scrollPane The ScrollPane
     * @param node The target node
     * @return The calculated scroll position (0.0 to 1.0)
     */
    public static double getScrollPosition(ScrollPane scrollPane, Node node) {
        double heightViewPort = scrollPane.getViewportBounds().getHeight();
        double heightScrollPane = scrollPane.getContent().getBoundsInLocal().getHeight();
        double y = node.getBoundsInParent().getMaxY() + 200;

        return calculateScrollPosition(y, heightViewPort, heightScrollPane);
    }

    private static double calculateScrollPosition(double y, double heightViewPort, double heightScrollPane) {
        double yEnd;

        if (y < (heightViewPort / 2)) {
            // Node is in top half - scroll to top
            yEnd = 0;
        } else if ((y >= (heightViewPort / 2)) && (y <= (heightScrollPane - heightViewPort / 2))) {
            // Node is in middle - center it
            yEnd = (y - (heightViewPort / 2)) / (heightScrollPane - heightViewPort);
        } else {
            // Node is in bottom half - scroll to bottom
            yEnd = 1;
        }

        return yEnd;
    }
}
