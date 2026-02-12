package com.pharmacie.util;

import javafx.scene.chart.*;
import javafx.scene.control.Tooltip;
import javafx.scene.shape.Circle;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class GraphiqueFactory {

    public static LineChart<String, Number> creerGraphiqueTendance(
            String title,
            String xLabel,
            String yLabel,
            Map<String, Number> data) {

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel(xLabel);

        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel(yLabel);

        LineChart<String, Number> chart = new LineChart<String, Number>(xAxis, yAxis);
        chart.setTitle(title);
        chart.setLegendVisible(false);
        chart.setAnimated(false);

        XYChart.Series<String, Number> series = new XYChart.Series<String, Number>();
        series.setName("Données");

        for (Map.Entry<String, Number> entry : data.entrySet()) {
            String x = entry.getKey();
            Number y = entry.getValue();
            XYChart.Data<String, Number> dataPoint = new XYChart.Data<String, Number>(x, y);
            series.getData().add(dataPoint);

            // Ajoute un tooltip et un marqueur
            Circle marker = new Circle(5);
            Tooltip tooltip = new Tooltip(x + ": " + y);
            Tooltip.install(marker, tooltip);
            dataPoint.setNode(marker);
        }

        chart.getData().add(series);
        chart.getStyleClass().addAll("dashboard-tile");

        return chart;
    }

    public static PieChart creerGraphiqueDistribution(String title, Map<String, Number> data) {
        PieChart chart = new PieChart();
        chart.setTitle(title);
        chart.setLegendVisible(true);
        chart.setAnimated(false);

        for (Map.Entry<String, Number> entry : data.entrySet()) {
            String label = entry.getKey();
            Number value = entry.getValue();
            PieChart.Data slice = new PieChart.Data(label, value.doubleValue());
            chart.getData().add(slice);
        }

        chart.getStyleClass().add("dashboard-tile");

        return chart;
    }

    public static BarChart<String, Number> creerGraphiqueComparaison(
            String title,
            String xLabel,
            String yLabel,
            Map<String, Number> data) {

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel(xLabel);

        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel(yLabel);

        BarChart<String, Number> chart = new BarChart<String, Number>(xAxis, yAxis);
        chart.setTitle(title);
        chart.setLegendVisible(false);
        chart.setAnimated(false);

        XYChart.Series<String, Number> series = new XYChart.Series<String, Number>();
        series.setName("Données");

        for (Map.Entry<String, Number> entry : data.entrySet()) {
            String category = entry.getKey();
            Number value = entry.getValue();
            series.getData().add(new XYChart.Data<String, Number>(category, value));
        }

        chart.getData().add(series);
        chart.getStyleClass().add("dashboard-tile");

        return chart;
    }

    public static LineChart<String, Number> creerGraphiqueVentesMensuelles(Map<String, Double> monthlySales) {
        return creerGraphiqueTendance(
                "Ventes Mensuelles",
                "Mois",
                "Montant (€)",
                Collections.unmodifiableMap(new LinkedHashMap<String, Number>(monthlySales))
        );
    }

    public static PieChart creerGraphiqueDistributionCategorie(Map<String, Integer> categoryDistribution) {
        return creerGraphiqueDistribution(
                "Répartition par Catégorie",
                Collections.unmodifiableMap(new LinkedHashMap<String, Number>(categoryDistribution))
        );
    }

    public static BarChart<String, Number> creerGraphiqueTopMedicaments(Map<String, Integer> topMedications) {
        return creerGraphiqueComparaison(
                "Top Médicaments Vendus",
                "Médicament",
                "Quantité",
                Collections.unmodifiableMap(new LinkedHashMap<String, Number>(topMedications))
        );
    }
}
