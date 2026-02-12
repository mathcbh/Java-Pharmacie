package com.pharmacie.view.components;

import com.pharmacie.util.IconeUtils;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Construit l'interface du dashboard (widgets, graphiques, alertes).
 */
public class DashboardContentBuilder {

    private static final String GRAY_COLOR = "#94A3B8";
    private static final String DANGER_COLOR = "#EF4444";
    private static final String[] STOCK_PALETTE = { "#6366F1", "#10B981", "#F59E0B", "#8B5CF6", "#059669" };

    private WidgetCard medicamentsWidget;
    private WidgetCard ventesWidget;
    private WidgetCard stockWidget;
    private WidgetCard peremptionWidget;

    private XYChart.Series<String, Number> ventesSeries;
    private XYChart.Series<String, Number> topMedicamentsSeries;
    private PieChart distributionStockChart;
    private VBox stockLevelsBox;
    private CategoryAxis ventesXAxis;
    private CategoryAxis topMedicamentsXAxis;
    private Label alerteStockLabel;
    private Label alertePeremptionLabel;

    public void construire(VBox contentArea, EventHandler<ActionEvent> onRapportPDF, String prenomUtilisateur) {
        contentArea.getChildren().clear();

        VBox header = creerEntete(onRapportPDF, prenomUtilisateur);
        HBox widgetsRow = creerLigneWidgets();
        GridPane chartsGrid = creerGrilleGraphiques();
        GridPane dataGrid = creerGrilleDonnees();

        contentArea.getChildren().addAll(header, widgetsRow, chartsGrid, dataGrid);

        activerCacheGPU(widgetsRow);
        activerCacheGPU(chartsGrid);
        activerCacheGPU(dataGrid);
    }

    /** Active le cache GPU sur un noeud pour éviter le re-rendu pendant le scroll. */
    private static void activerCacheGPU(javafx.scene.Node noeud) {
        noeud.setCache(true);
        noeud.setCacheHint(javafx.scene.CacheHint.SPEED);
    }

    private VBox creerEntete(EventHandler<ActionEvent> onRapportPDF, String prenomUtilisateur) {
        VBox header = new VBox(5);
        header.getStyleClass().add("page-header");

        String salutation = (prenomUtilisateur != null && !prenomUtilisateur.isEmpty())
            ? "Bonjour " + prenomUtilisateur + ", bienvenue sur Dauphine Pharmacie"
            : "Bienvenue sur Dauphine Pharmacie";
        Label title = new Label(salutation);
        title.getStyleClass().add("page-title");

        Label subtitle = new Label("Gestion de pharmacie - Vue d'ensemble");
        subtitle.getStyleClass().add("page-subtitle");

        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);
        VBox titlesBox = new VBox(5);
        titlesBox.getChildren().addAll(title, subtitle);
        HBox.setHgrow(titlesBox, Priority.ALWAYS);
        headerRow.getChildren().add(titlesBox);

        if (onRapportPDF != null) {
            Button btnRapport = new Button("Rapport PDF");
            btnRapport.getStyleClass().addAll("button", "accent");
            btnRapport.setGraphic(IconeUtils.avecTaille(IconeUtils.avecCouleur(IconeUtils.commandes(), "#FFFFFF"), 14));
            btnRapport.setOnAction(onRapportPDF);
            headerRow.getChildren().add(btnRapport);
        }

        header.getChildren().add(headerRow);
        return header;
    }

    private HBox creerLigneWidgets() {
        HBox row = new HBox(20);
        row.getStyleClass().add("widgets-row");

        medicamentsWidget = WidgetCard.medicaments(0);
        ventesWidget = WidgetCard.ventesJour(0);
        stockWidget = WidgetCard.alertesStock(0);
        peremptionWidget = WidgetCard.peremption(0);

        HBox.setHgrow(medicamentsWidget, Priority.ALWAYS);
        HBox.setHgrow(ventesWidget, Priority.ALWAYS);
        HBox.setHgrow(stockWidget, Priority.ALWAYS);
        HBox.setHgrow(peremptionWidget, Priority.ALWAYS);

        row.getChildren().addAll(medicamentsWidget, ventesWidget, stockWidget, peremptionWidget);
        return row;
    }

    private GridPane creerGrilleGraphiques() {
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(20);

        LineChart<String, Number> ventesChart = creerGraphiqueVentes();
        DashboardTile ventesTile = new DashboardTile("Évolution des Ventes (7 jours)", ventesChart);
        ventesTile.getStyleClass().add("tile");

        BarChart<String, Number> topChart = creerGraphiqueTopMedicaments();
        DashboardTile topTile = new DashboardTile("Top Médicaments Vendus", topChart);
        topTile.getStyleClass().add("tile");

        GridPane.setConstraints(ventesTile, 0, 0);
        GridPane.setConstraints(topTile, 1, 0);
        GridPane.setHgrow(ventesTile, Priority.ALWAYS);
        GridPane.setHgrow(topTile, Priority.ALWAYS);

        grid.getChildren().addAll(ventesTile, topTile);
        return grid;
    }

    private GridPane creerGrilleDonnees() {
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(20);

        // Pie Chart
        distributionStockChart = creerGraphiqueDistributionStock();
        DashboardTile pieTile = new DashboardTile("Stock par forme galénique", distributionStockChart);
        pieTile.getStyleClass().add("tile");

        // Stock levels
        stockLevelsBox = new VBox(12);
        Label loading = new Label("Chargement...");
        loading.getStyleClass().add("text-muted");
        stockLevelsBox.getChildren().add(loading);
        DashboardTile stockTile = new DashboardTile("Niveaux de stock (Top 5)", stockLevelsBox);
        stockTile.getStyleClass().add("tile");

        // Alertes
        VBox alertesContent = new VBox(10);
        alertesContent.getStyleClass().add("alerts-list");

        HBox alerteStockBox = new HBox(8);
        alerteStockBox.getStyleClass().add("alert-row");
        alerteStockBox.getChildren().add(IconeUtils.avecCouleur(IconeUtils.avertissement(), "#F59E0B"));
        alerteStockLabel = new Label("Stock bas: Chargement...");
        alerteStockLabel.getStyleClass().add("alert-text");
        alerteStockBox.getChildren().add(alerteStockLabel);

        HBox alertePeremptionBox = new HBox(8);
        alertePeremptionBox.getStyleClass().add("alert-row");
        alertePeremptionBox.getChildren().add(IconeUtils.avecCouleur(IconeUtils.calendrier(), "#EF4444"));
        alertePeremptionLabel = new Label("Péremption proche: Chargement...");
        alertePeremptionLabel.getStyleClass().add("alert-text");
        alertePeremptionBox.getChildren().add(alertePeremptionLabel);

        alertesContent.getChildren().addAll(alerteStockBox, alertePeremptionBox);
        DashboardTile alertesTile = new DashboardTile("Alertes Système", alertesContent);
        alertesTile.getStyleClass().add("tile");

        GridPane.setConstraints(pieTile, 0, 0);
        GridPane.setConstraints(stockTile, 1, 0);
        GridPane.setConstraints(alertesTile, 0, 1, 2, 1);
        GridPane.setHgrow(pieTile, Priority.ALWAYS);
        GridPane.setHgrow(stockTile, Priority.ALWAYS);
        GridPane.setHgrow(alertesTile, Priority.ALWAYS);

        grid.getChildren().addAll(pieTile, stockTile, alertesTile);
        return grid;
    }

    private LineChart<String, Number> creerGraphiqueVentes() {
        ventesXAxis = new CategoryAxis();
        ventesXAxis.setAutoRanging(false);
        ventesXAxis.setGapStartAndEnd(true);
        ventesXAxis.setTickLabelRotation(-35);
        ventesXAxis.setTickLabelGap(3);
        ventesXAxis.setTickMarkVisible(true);
        ventesXAxis.setTickLabelsVisible(true);
        NumberAxis yAxis = new NumberAxis();

        LineChart<String, Number> chart = new LineChart<String, Number>(ventesXAxis, yAxis);
        chart.setLegendVisible(false);
        chart.setPrefHeight(280);
        chart.setMinHeight(280);
        chart.getStyleClass().add("chart");
        chart.setAnimated(false);

        ventesSeries = new XYChart.Series<String, Number>();
        chart.getData().add(ventesSeries);
        return chart;
    }

    private BarChart<String, Number> creerGraphiqueTopMedicaments() {
        topMedicamentsXAxis = new CategoryAxis();
        topMedicamentsXAxis.setAutoRanging(false);
        topMedicamentsXAxis.setGapStartAndEnd(true);
        topMedicamentsXAxis.setTickLabelRotation(-35);
        topMedicamentsXAxis.setTickLabelGap(3);
        topMedicamentsXAxis.setTickMarkVisible(true);
        topMedicamentsXAxis.setTickLabelsVisible(true);
        NumberAxis yAxis = new NumberAxis();

        BarChart<String, Number> chart = new BarChart<String, Number>(topMedicamentsXAxis, yAxis);
        chart.setLegendVisible(false);
        chart.setPrefHeight(280);
        chart.setMinHeight(280);
        chart.getStyleClass().add("chart");
        chart.setAnimated(false);
        chart.setCategoryGap(20);
        chart.setBarGap(3);

        topMedicamentsSeries = new XYChart.Series<String, Number>();
        chart.getData().add(topMedicamentsSeries);
        return chart;
    }

    private PieChart creerGraphiqueDistributionStock() {
        PieChart chart = new PieChart();
        chart.setPrefHeight(250);
        chart.getStyleClass().add("chart");
        chart.setAnimated(false);
        return chart;
    }

    public static class NomValeur {
        private final String name;
        private final double value;
        public NomValeur(String name, double value) { this.name = name; this.value = value; }
        public String getNom() { return name; }
        public double getValeur() { return value; }
    }

    public static class JourValeur {
        private final String label;
        private final double value;
        public JourValeur(String label, double value) { this.label = label; this.value = value; }
        public String getLibelle() { return label; }
        public double getValeur() { return value; }
    }

    public void mettreAJourGraphiqueVentes(List<JourValeur> data) {
        if (ventesSeries == null || ventesXAxis == null) {
            return;
        }
        ventesSeries.getData().clear();
        java.util.ArrayList<String> labels = new java.util.ArrayList<String>();
        for (JourValeur dv : data) {
            labels.add(dv.getLibelle());
        }
        ventesXAxis.setCategories(FXCollections.observableArrayList(labels));
        for (JourValeur dv : data) {
            ventesSeries.getData().add(new XYChart.Data<String, Number>(dv.getLibelle(), dv.getValeur()));
        }
    }

    public void mettreAJourGraphiqueTopMedicaments(List<NomValeur> data) {
        if (topMedicamentsSeries == null || topMedicamentsXAxis == null) {
            return;
        }
        topMedicamentsSeries.getData().clear();
        java.util.ArrayList<String> labels = new java.util.ArrayList<String>();
        for (NomValeur nv : data) {
            labels.add(tronquerLibelle(nv.getNom(), 14));
        }
        topMedicamentsXAxis.setCategories(FXCollections.observableArrayList(labels));
        for (NomValeur nv : data) {
            topMedicamentsSeries.getData().add(
                    new XYChart.Data<String, Number>(tronquerLibelle(nv.getNom(), 14), nv.getValeur())
            );
        }
    }

    public void mettreAJourGraphiqueDistribution(List<NomValeur> data) {
        if (distributionStockChart == null) {
            return;
        }
        distributionStockChart.getData().clear();
        for (NomValeur nv : data) {
            distributionStockChart.getData().add(new PieChart.Data(nv.getNom(), nv.getValeur()));
        }
    }

    public void mettreAJourAlertes(int stocksBas, int peremptionProche) {
        if (alerteStockLabel != null) {
            alerteStockLabel.setText("Stock bas: " + stocksBas + " produit(s)");
        }
        if (alertePeremptionLabel != null) {
            alertePeremptionLabel.setText("Péremption proche: " + peremptionProche + " produit(s)");
        }
    }

    public void appliquerNiveauxStock(List<NomValeur> topStock) {
        if (stockLevelsBox == null) {
            return;
        }
        stockLevelsBox.getChildren().clear();

        double max = 0.0;
        for (NomValeur nv : topStock) {
            if (nv.getValeur() > max) {
                max = nv.getValeur();
            }
        }

        int colorIdx = 0;
        for (NomValeur nv : topStock) {
            double progress = 0.0;
            if (max > 0.0) {
                progress = nv.getValeur() / max;
            }
            if (progress < 0.0) {
                progress = 0.0;
            }
            if (progress > 1.0) {
                progress = 1.0;
            }
            stockLevelsBox.getChildren().add(new ProgressItem(nv.getNom(), progress, STOCK_PALETTE[colorIdx % STOCK_PALETTE.length]));
            colorIdx++;
        }

        if (topStock.isEmpty()) {
            Label empty = new Label("Aucune donnée de stock");
            empty.getStyleClass().add("text-muted");
            stockLevelsBox.getChildren().add(empty);
        }
    }

    public static void configurerIconesMenu(
            StackPane notificationIconContainer,
            Button btnDashboard, Button btnMedicaments, Button btnVentes,
            Button btnStock, Button btnCommandes, Button btnFournisseurs,
            Button btnUtilisateurs, Button logoutBtn) {

        if (notificationIconContainer != null) {
            notificationIconContainer.getChildren().add(IconeUtils.avecTaille(IconeUtils.avecCouleur(IconeUtils.notification(), GRAY_COLOR), 18));
        }
        if (btnDashboard != null) {
            btnDashboard.setGraphic(IconeUtils.avecTaille(IconeUtils.avecCouleur(IconeUtils.tableauDeBord(), GRAY_COLOR), 16));
        }
        if (btnMedicaments != null) {
            btnMedicaments.setGraphic(IconeUtils.avecTaille(IconeUtils.avecCouleur(IconeUtils.medicament(), GRAY_COLOR), 16));
        }
        if (btnVentes != null) {
            btnVentes.setGraphic(IconeUtils.avecTaille(IconeUtils.avecCouleur(IconeUtils.ventes(), GRAY_COLOR), 16));
        }
        if (btnStock != null) {
            btnStock.setGraphic(IconeUtils.avecTaille(IconeUtils.avecCouleur(IconeUtils.stock(), GRAY_COLOR), 16));
        }
        if (btnCommandes != null) {
            btnCommandes.setGraphic(IconeUtils.avecTaille(IconeUtils.avecCouleur(IconeUtils.commandes(), GRAY_COLOR), 16));
        }
        if (btnFournisseurs != null) {
            btnFournisseurs.setGraphic(IconeUtils.avecTaille(IconeUtils.avecCouleur(IconeUtils.utilisateurs(), GRAY_COLOR), 16));
        }
        if (btnUtilisateurs != null) {
            btnUtilisateurs.setGraphic(IconeUtils.avecTaille(IconeUtils.avecCouleur(IconeUtils.utilisateurs(), GRAY_COLOR), 16));
        }
        if (logoutBtn != null) {
            logoutBtn.setGraphic(IconeUtils.avecTaille(IconeUtils.avecCouleur(IconeUtils.deconnexion(), DANGER_COLOR), 16));
        }
    }

    /** Fondu d'apparition (160ms). */
    public static void animerContenu(javafx.scene.Parent view) {
        try {
            view.setOpacity(0.0);
            javafx.animation.FadeTransition ft = new javafx.animation.FadeTransition(
                    javafx.util.Duration.millis(160), view);
            ft.setFromValue(0.0);
            ft.setToValue(1.0);
            ft.play();
        } catch (Exception e) {
            // Ignore
        }
    }

    public static String tronquerLibelle(String label, int max) {
        if (label == null) {
            return "";
        }
        String t = label.trim();
        if (t.length() <= max) {
            return t;
        }
        if (max <= 3) {
            return t.substring(0, max);
        }
        return t.substring(0, max - 3) + "...";
    }

    public WidgetCard getMedicamentsWidget() {
        return medicamentsWidget;
    }

    public WidgetCard getVentesWidget() {
        return ventesWidget;
    }

    public WidgetCard getStockWidget() {
        return stockWidget;
    }

    public WidgetCard getPeremptionWidget() {
        return peremptionWidget;
    }
}
