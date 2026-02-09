package com.pharmacie.util;

import javafx.scene.chart.*;
import javafx.scene.control.Tooltip;
import javafx.scene.shape.Circle;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Classe utilitaire (factory) pour créer des graphiques stylisés destinés au tableau de bord de la pharmacie.
 * Fournit des méthodes pour produire différents types de graphiques avec un style cohérent.
 */
public class ChartFactory {

    /**
     * Crée un graphique en courbes stylisé permettant de visualiser des tendances dans le temps.
     *
     * @param title   Le titre du graphique
     * @param xLabel  Le libellé de l'axe des abscisses
     * @param yLabel  Le libellé de l'axe des ordonnées
     * @param data    Dictionnaire associant chaque valeur X à sa valeur Y
     * @return        Un objet LineChart configuré
     */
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
        chart.setAnimated(true);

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

    /**
     * Crée un graphique en secteurs pour présenter une répartition.
     *
     * @param title Le titre du graphique
     * @param data  Dictionnaire associant chaque catégorie à sa valeur
     * @return      Un objet PieChart configuré
     */
    public static PieChart creerGraphiqueDistribution(String title, Map<String, Number> data) {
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
     * Crée un graphique en barres pour comparer visuellement différentes catégories.
     *
     * @param title   Le titre du graphique
     * @param xLabel  Le libellé de l'axe des abscisses
     * @param yLabel  Le libellé de l'axe des ordonnées
     * @param data    Dictionnaire associant chaque catégorie à sa valeur
     * @return        Un objet BarChart configuré
     */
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
     * Crée un graphique de tendance sur les ventes mensuelles.
     * Méthode utilitaire prévue spécifiquement pour les données de ventes de la pharmacie.
     *
     * @param monthlySales Dictionnaire associant le mois (YYYY-MM) au montant des ventes
     * @return             Un LineChart configuré
     */
    public static LineChart<String, Number> creerGraphiqueVentesMensuelles(Map<String, Double> monthlySales) {
        return creerGraphiqueTendance(
                "Ventes Mensuelles",
                "Mois",
                "Montant (€)",
                Collections.unmodifiableMap(new LinkedHashMap<String, Number>(monthlySales))
        );
    }

    /**
     * Crée un graphique de la répartition des médicaments par catégorie.
     *
     * @param categoryDistribution Dictionnaire associant un nom de catégorie au nombre de médicaments
     * @return                    Un PieChart configuré
     */
    public static PieChart creerGraphiqueDistributionCategorie(Map<String, Integer> categoryDistribution) {
        return creerGraphiqueDistribution(
                "Répartition par Catégorie",
                Collections.unmodifiableMap(new LinkedHashMap<String, Number>(categoryDistribution))
        );
    }

    /**
     * Crée un graphique des médicaments les plus vendus.
     *
     * @param topMedications Dictionnaire associant le nom du médicament au nombre de ventes
     * @return               Un BarChart configuré
     */
    public static BarChart<String, Number> creerGraphiqueTopMedicaments(Map<String, Integer> topMedications) {
        return creerGraphiqueComparaison(
                "Top Médicaments Vendus",
                "Médicament",
                "Quantité",
                Collections.unmodifiableMap(new LinkedHashMap<String, Number>(topMedications))
        );
    }
}
