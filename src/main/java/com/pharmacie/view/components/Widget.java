package com.pharmacie.view.components;

import com.pharmacie.util.FormatUtils;
import com.pharmacie.util.Icons;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Text;

/**
 * Widget component for displaying KPI metrics with icon, number, and legend.
 * Adapted from DashboardFx project for pharmacy management system.
 *
 * @author Gleidson Neves da Silveira (original concept)
 */
public class Widget extends GridPane {

    public enum WidgetStyle {
        INFO,
        DANGER,
        WARNING,
        SUCCESS
    }

    public Widget(Node iconNode, String number, String legend, WidgetStyle style) {
        this.getStyleClass().add("dashboard-tile");
        setPrefSize(100, 100);
        this.setPadding(new Insets(20));
        this.setHgap(10);

        // Number text
        Text numberText = new Text(number);
        numberText.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-fill: " + getColorForStyle(style) + ";");

        // Legend text
        Text legendText = new Text(legend);
        legendText.setStyle("-fx-font-size: 13px; -fx-fill: #6c757d;");
        legendText.setWrappingWidth(150);

        // Icon block
        StackPane iconBlock = new StackPane(iconNode);
        iconBlock.setAlignment(Pos.CENTER);
        iconBlock.setStyle(
            "-fx-background-color: " + getColorForStyle(style) + ";" +
            "-fx-background-radius: 8px;" +
            "-fx-border-color: white;" +
            "-fx-border-width: 2px;" +
            "-fx-border-radius: 8px;"
        );
        iconBlock.setMinSize(80, 60);
        iconBlock.setPrefSize(80, 60);

        // Layout
        add(iconBlock, 0, 0);
        add(numberText, 1, 0);
        add(legendText, 1, 1);

        GridPane.setHgrow(legendText, Priority.ALWAYS);
        GridPane.setVgrow(legendText, Priority.ALWAYS);
        GridPane.setRowSpan(iconBlock, GridPane.REMAINING);
        GridPane.setHalignment(numberText, HPos.RIGHT);
        GridPane.setHalignment(legendText, HPos.RIGHT);
    }

    private String getColorForStyle(WidgetStyle style) {
        switch (style) {
            case INFO:
                return "#3498db";
            case DANGER:
                return "#e74c3c";
            case WARNING:
                return "#f39c12";
            case SUCCESS:
                return "#2ecc71";
            default:
                return "#3498db";
        }
    }

    /**
     * Create a Widget with icon for pharmacy metrics.
     */
    public static Widget createPharmacyWidget(Node icon, String value, String label, WidgetStyle style) {
        return new Widget(icon, value, label, style);
    }

    /**
     * Pre-configured widget for active prescriptions.
     */
    public static Widget activePrescriptions(int count) {
        return createPharmacyWidget(Icons.withSize(Icons.withColor(Icons.orders(), "white"), 24),
            String.valueOf(count), "Prescriptions actives", WidgetStyle.INFO);
    }

    /**
     * Pre-configured widget for low stock alerts.
     */
    public static Widget lowStockAlerts(int count) {
        return createPharmacyWidget(Icons.withSize(Icons.withColor(Icons.warning(), "white"), 24),
            String.valueOf(count), "Alertes stock faible", WidgetStyle.WARNING);
    }

    /**
     * Pre-configured widget for daily sales.
     */
    public static Widget dailySales(double amount) {
        return createPharmacyWidget(Icons.withSize(Icons.withColor(Icons.receipt(), "white"), 24),
            FormatUtils.formatMonnaieEntiere(amount), "Ventes du jour", WidgetStyle.SUCCESS);
    }

    /**
     * Pre-configured widget for pending orders.
     */
    public static Widget pendingOrders(int count) {
        return createPharmacyWidget(Icons.withSize(Icons.withColor(Icons.stock(), "white"), 24),
            String.valueOf(count), "Commandes en attente", WidgetStyle.DANGER);
    }
}
