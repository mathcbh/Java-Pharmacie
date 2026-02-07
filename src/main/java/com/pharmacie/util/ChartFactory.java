package com.pharmacie.util;

import javafx.scene.chart.*;
import javafx.scene.control.Tooltip;
import javafx.scene.shape.Circle;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Factory class for creating styled charts for the pharmacy dashboard.
 * Provides methods to create various chart types with consistent styling.
 */
public class ChartFactory {

    /**
     * Create a styled line chart for showing trends over time.
     *
     * @param title Chart title
     * @param xLabel X-axis label
     * @param yLabel Y-axis label
     * @param data Map of X values to Y values
     * @return Configured LineChart
     */
    public static LineChart<String, Number> createTrendChart(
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
        chart.setAnimated(true);

        XYChart.Series<String, Number> series = new XYChart.Series<String, Number>();
        series.setName("Données");

        for (Map.Entry<String, Number> entry : data.entrySet()) {
            String x = entry.getKey();
            Number y = entry.getValue();
            XYChart.Data<String, Number> dataPoint = new XYChart.Data<String, Number>(x, y);
            series.getData().add(dataPoint);

            // Add tooltip and marker
            Circle marker = new Circle(5);
            Tooltip tooltip = new Tooltip(x + ": " + y);
            Tooltip.install(marker, tooltip);
            dataPoint.setNode(marker);
        }

        chart.getData().add(series);
        chart.getStyleClass().addAll("dashboard-tile");

        return chart;
    }

    /**
     * Create a pie chart for showing distribution.
     *
     * @param title Chart title
     * @param data Map of category names to values
     * @return Configured PieChart
     */
    public static PieChart createDistributionChart(String title, Map<String, Number> data) {
        PieChart chart = new PieChart();
        chart.setTitle(title);
        chart.setLegendVisible(true);
        chart.setAnimated(true);

        for (Map.Entry<String, Number> entry : data.entrySet()) {
            String label = entry.getKey();
            Number value = entry.getValue();
            PieChart.Data slice = new PieChart.Data(label, value.doubleValue());
            chart.getData().add(slice);
        }

        chart.getStyleClass().add("dashboard-tile");

        return chart;
    }

    /**
     * Create a bar chart for comparing categories.
     *
     * @param title Chart title
     * @param xLabel X-axis label
     * @param yLabel Y-axis label
     * @param data Map of category names to values
     * @return Configured BarChart
     */
    public static BarChart<String, Number> createComparisonChart(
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
        chart.setAnimated(true);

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

    /**
     * Create a monthly sales trend chart.
     * Helper method specifically for pharmacy sales data.
     *
     * @param monthlySales Map of month (YYYY-MM) to sales amount
     * @return Configured LineChart
     */
    public static LineChart<String, Number> createMonthlySalesChart(Map<String, Double> monthlySales) {
        return createTrendChart(
                "Ventes Mensuelles",
                "Mois",
                "Montant (€)",
                Collections.unmodifiableMap(new LinkedHashMap<String, Number>(monthlySales))
        );
    }

    /**
     * Create a medication category distribution chart.
     *
     * @param categoryDistribution Map of category name to count
     * @return Configured PieChart
     */
    public static PieChart createCategoryDistributionChart(Map<String, Integer> categoryDistribution) {
        return createDistributionChart(
                "Répartition par Catégorie",
                Collections.unmodifiableMap(new LinkedHashMap<String, Number>(categoryDistribution))
        );
    }

    /**
     * Create a top selling medications chart.
     *
     * @param topMedications Map of medication name to sales count
     * @return Configured BarChart
     */
    public static BarChart<String, Number> createTopMedicationsChart(Map<String, Integer> topMedications) {
        return createComparisonChart(
                "Top Médicaments Vendus",
                "Médicament",
                "Quantité",
                Collections.unmodifiableMap(new LinkedHashMap<String, Number>(topMedications))
        );
    }
}
