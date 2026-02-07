package com.pharmacie.controller;

import com.pharmacie.controller.service.AlerteService;
import com.pharmacie.controller.service.AuthentificationService;
import com.pharmacie.controller.service.DashboardService;
import com.pharmacie.model.Stock;
import com.pharmacie.model.Utilisateur;
import com.pharmacie.util.SessionManager;
import com.pharmacie.view.components.DashboardTile;
import com.pharmacie.view.components.ProgressItem;
import com.pharmacie.view.components.WidgetCard;
import com.pharmacie.util.Icons;
import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.collections.FXCollections;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.util.List;

/**
 * Contrôleur pour le dashboard principal - Style DashboardFx.
 */
public class DashboardController {

    private static final String APP_CSS = "/css/dashboard.css";

    // Drawer elements
    @FXML private VBox drawer;
    @FXML private Label logoIcon;
    @FXML private VBox logoTextContainer;
    @FXML private TextField searchField;
    @FXML private VBox menuContainer;
    @FXML private Button btnDashboard;
    @FXML private Button btnMedicaments;
    @FXML private Button btnVentes;
    @FXML private Button btnStock;
    @FXML private Button btnCommandes;
    @FXML private Button btnFournisseurs;
    @FXML private Button btnUtilisateurs;
    @FXML private Button toggleSidebarBtn;
    @FXML private Button logoutBtn;
    @FXML private Label sectionPrincipal;
    @FXML private Label sectionGestion;
    @FXML private Label sectionAdmin;

    // Sidebar state
    private boolean sidebarCollapsed = false;

    // NavBar elements
    @FXML private HBox navbar;
    @FXML private Label breadcrumbLabel;
    @FXML private Label messageCount;
    @FXML private StackPane notificationIconContainer;
    @FXML private Label notificationCount;
    @FXML private Label userAvatarLabel;
    @FXML private Label userNameLabel;
    @FXML private Label userRoleLabel;

    // Content area
    @FXML private VBox contentArea;

    private SessionManager sessionManager;
    private AuthentificationService authentificationService;
    private AlerteService alerteService;
    private DashboardService dashboardService;

    // Widget references for updates
    private WidgetCard stockWidget;
    private WidgetCard peremptionWidget;
    private WidgetCard medicamentsWidget;
    private WidgetCard ventesWidget;

    // Charts / data blocks (refs for refresh)
    private XYChart.Series<String, Number> ventesSeries;
    private XYChart.Series<String, Number> topMedicamentsSeries;
    private PieChart distributionStockChart;
    private VBox stockLevelsBox;
    private CategoryAxis ventesXAxis;
    private CategoryAxis topMedicamentsXAxis;

    private Button currentSelectedMenu;

    public DashboardController() {
        this.sessionManager = SessionManager.getInstance();
        this.authentificationService = new AuthentificationService();
        this.alerteService = new AlerteService();
        this.dashboardService = new DashboardService();
    }

    @FXML
    public void initialize() {
        setupIcons();
        setupUser();
        setupMenuSelection();
        setupSearch();
        afficherDashboardContent();
        chargerAlertes();
    }

    private void setupIcons() {
        // Couleur accent violet
        String accentColor = "#5856D6";
        String grayColor = "#6E6E73";

        // Notification icon
        if (notificationIconContainer != null) {
            notificationIconContainer.getChildren().add(Icons.withSize(Icons.withColor(Icons.notification(), grayColor), 18));
        }

        // Menu button icons
        if (btnDashboard != null) {
            btnDashboard.setGraphic(Icons.withSize(Icons.withColor(Icons.dashboard(), grayColor), 16));
        }
        if (btnMedicaments != null) {
            btnMedicaments.setGraphic(Icons.withSize(Icons.withColor(Icons.medicament(), grayColor), 16));
        }
        if (btnVentes != null) {
            btnVentes.setGraphic(Icons.withSize(Icons.withColor(Icons.sales(), grayColor), 16));
        }
        if (btnStock != null) {
            btnStock.setGraphic(Icons.withSize(Icons.withColor(Icons.stock(), grayColor), 16));
        }
        if (btnCommandes != null) {
            btnCommandes.setGraphic(Icons.withSize(Icons.withColor(Icons.orders(), grayColor), 16));
        }
        if (btnFournisseurs != null) {
            btnFournisseurs.setGraphic(Icons.withSize(Icons.withColor(Icons.users(), grayColor), 16));
        }
        if (btnUtilisateurs != null) {
            btnUtilisateurs.setGraphic(Icons.withSize(Icons.withColor(Icons.users(), grayColor), 16));
        }

        // Toggle sidebar icon
        if (toggleSidebarBtn != null) {
            toggleSidebarBtn.setGraphic(Icons.withSize(Icons.withColor(Icons.chevronLeft(), grayColor), 14));
        }

        // Logout icon
        if (logoutBtn != null) {
            logoutBtn.setGraphic(Icons.withSize(Icons.withColor(Icons.logout(), "#FF3B30"), 16));
        }
    }

    private void setupUser() {
        Utilisateur utilisateur = sessionManager.getUtilisateur();

        if (utilisateur != null) {
            // Update user info in navbar
            String fullName = utilisateur.getPrenom() + " " + utilisateur.getNom();
            userNameLabel.setText(fullName);
            userRoleLabel.setText(utilisateur.getRole());

            // Avatar initials
            String initials = "";
            if (utilisateur.getPrenom() != null && !utilisateur.getPrenom().isEmpty()) {
                initials += utilisateur.getPrenom().charAt(0);
            }
            if (utilisateur.getNom() != null && !utilisateur.getNom().isEmpty()) {
                initials += utilisateur.getNom().charAt(0);
            }
            userAvatarLabel.setText(initials.toUpperCase());

            // Hide admin menus for non-pharmaciens
            if (!"PHARMACIEN".equals(utilisateur.getRole())) {
                btnUtilisateurs.setVisible(false);
                btnUtilisateurs.setManaged(false);
                if (btnFournisseurs != null) {
                    btnFournisseurs.setVisible(false);
                    btnFournisseurs.setManaged(false);
                }
            }
        }
    }

    private void setupMenuSelection() {
        currentSelectedMenu = btnDashboard;
    }

    private void selectMenu(Button btn, String breadcrumb) {
        // Deselect previous
        if (currentSelectedMenu != null) {
            currentSelectedMenu.getStyleClass().remove("selected");
        }
        // Select new
        btn.getStyleClass().add("selected");
        currentSelectedMenu = btn;
        // Update breadcrumb
        breadcrumbLabel.setText(breadcrumb);
    }

    private void setupSearch() {
        if (searchField != null) {
            searchField.textProperty().addListener(new ChangeListener<String>() {
                @Override
                public void changed(ObservableValue<? extends String> obs, String old, String newVal) {
                    String search = newVal.toLowerCase();
                    for (javafx.scene.Node node : menuContainer.getChildren()) {
                        if (node instanceof Button) {
                            Button btn = (Button) node;
                            boolean visible = btn.getText().toLowerCase().contains(search);
                            btn.setVisible(visible);
                            btn.setManaged(visible);
                        }
                    }
                }
            });
        }
    }

    // ========== DASHBOARD CONTENT ==========

    private void afficherDashboardContent() {
        contentArea.getChildren().clear();

        // Page Header
        VBox header = new VBox(5);
        header.getStyleClass().add("page-header");

        Label title = new Label("Bienvenue sur SGPA");
        title.getStyleClass().add("page-title");

        Label subtitle = new Label("Système de Gestion Pharmacie Avancé - Vue d'ensemble");
        subtitle.getStyleClass().add("page-subtitle");

        header.getChildren().addAll(title, subtitle);

        // Widgets Row (KPIs)
        HBox widgetsRow = createWidgetsRow();

        // Charts Row
        GridPane chartsGrid = createChartsGrid();

        // Data Row
        GridPane dataGrid = createDataGrid();

        contentArea.getChildren().addAll(header, widgetsRow, chartsGrid, dataGrid);
        chargerDashboardDonnees();
    }

    private HBox createWidgetsRow() {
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

    private GridPane createChartsGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(20);

        // Line Chart - Ventes
        LineChart<String, Number> ventesChart = creerGraphiqueVentes();
        DashboardTile ventesTile = new DashboardTile("Évolution des Ventes (7 jours)", ventesChart);
        ventesTile.getStyleClass().add("tile");

        // Bar Chart - Top médicaments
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

    private GridPane createDataGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(20);

        // Pie Chart - Distribution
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
        alerteStockBox.getChildren().add(Icons.withColor(Icons.warning(), "#f39c12"));
        Label alerteStock = new Label("Stock bas: Chargement...");
        alerteStock.getStyleClass().add("alert-text");
        alerteStock.setId("alerteStockLabel");
        alerteStockBox.getChildren().add(alerteStock);

        HBox alertePeremptionBox = new HBox(8);
        alertePeremptionBox.getStyleClass().add("alert-row");
        alertePeremptionBox.getChildren().add(Icons.withColor(Icons.calendar(), "#e74c3c"));
        Label alertePeremption = new Label("Péremption proche: Chargement...");
        alertePeremption.getStyleClass().add("alert-text");
        alertePeremption.setId("alertePeremptionLabel");
        alertePeremptionBox.getChildren().add(alertePeremption);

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

    // ========== CHARTS ==========

    private LineChart<String, Number> creerGraphiqueVentes() {
        ventesXAxis = new CategoryAxis();
        ventesXAxis.setAutoRanging(false);
        ventesXAxis.setGapStartAndEnd(true);
        ventesXAxis.setTickLabelRotation(-35);
        ventesXAxis.setTickLabelGap(3);
        ventesXAxis.setTickMarkVisible(true);
        ventesXAxis.setTickLabelsVisible(true);
        NumberAxis yAxis = new NumberAxis();

        LineChart<String, Number> chart = new LineChart<>(ventesXAxis, yAxis);
        chart.setLegendVisible(false);
        chart.setPrefHeight(280);
        chart.setMinHeight(280);
        chart.getStyleClass().add("chart");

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

        BarChart<String, Number> chart = new BarChart<>(topMedicamentsXAxis, yAxis);
        chart.setLegendVisible(false);
        chart.setPrefHeight(280);
        chart.setMinHeight(280);
        chart.getStyleClass().add("chart");
        chart.setCategoryGap(20);
        chart.setBarGap(3);

        topMedicamentsSeries = new XYChart.Series<String, Number>();
        chart.getData().add(topMedicamentsSeries);
        return chart;
    }

    private String shortenLabel(String label, int max) {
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

    private String staggerLabel(String label, int index) {
        // Décalage simple (1 label sur 2) sans rotation pour éviter les collisions
        if (index % 2 == 1) {
            return "\n" + label;
        }
        return label;
    }

    private PieChart creerGraphiqueDistributionStock() {
        PieChart chart = new PieChart();
        chart.setPrefHeight(250);
        chart.getStyleClass().add("chart");
        return chart;
    }

    private void chargerDashboardDonnees() {
        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    final int nbMedicaments = dashboardService.compterMedicaments();
                    final double caJour = dashboardService.chiffreAffairesDuJour();
                    final java.util.List<DashboardService.DayValue> ca7j = dashboardService.chiffreAffairesDerniersJours(7);
                    final java.util.List<DashboardService.NameValue> topVentes = dashboardService.topMedicamentsVendus(5);
                    final java.util.List<DashboardService.NameValue> stockFormes = dashboardService.stockParFormeGalenique();
                    final java.util.List<DashboardService.NameValue> topStock = dashboardService.topStockMedicaments(5);

                    Platform.runLater(new Runnable() {
                        @Override
                        public void run() {
                            applyDashboardData(nbMedicaments, caJour, ca7j, topVentes, stockFormes, topStock);
                        }
                    });
                } catch (Exception e) {
                    System.err.println("Erreur dashboard BDD: " + e.getMessage());
                }
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    private void applyDashboardData(
            int nbMedicaments,
            double caJour,
            java.util.List<DashboardService.DayValue> ca7j,
            java.util.List<DashboardService.NameValue> topVentes,
            java.util.List<DashboardService.NameValue> stockFormes,
            java.util.List<DashboardService.NameValue> topStock
    ) {
        if (medicamentsWidget != null) {
            medicamentsWidget.setValue(String.valueOf(nbMedicaments));
        }
        if (ventesWidget != null) {
            ventesWidget.setValue(String.format("%.0f €", caJour));
        }

        if (ventesSeries != null && ventesXAxis != null) {
            ventesSeries.getData().clear();
            java.util.List<String> ventesLabels = new java.util.ArrayList<String>();
            for (DashboardService.DayValue dv : ca7j) {
                ventesLabels.add(dv.getLabel());
            }
            ventesXAxis.setCategories(FXCollections.observableArrayList(ventesLabels));
            for (DashboardService.DayValue dv : ca7j) {
                ventesSeries.getData().add(new XYChart.Data<String, Number>(dv.getLabel(), dv.getValue()));
            }
        }

        if (topMedicamentsSeries != null && topMedicamentsXAxis != null) {
            topMedicamentsSeries.getData().clear();
            java.util.List<String> medsLabels = new java.util.ArrayList<String>();
            for (DashboardService.NameValue nv : topVentes) {
                medsLabels.add(shortenLabel(nv.getName(), 14));
            }
            topMedicamentsXAxis.setCategories(FXCollections.observableArrayList(medsLabels));
            for (DashboardService.NameValue nv : topVentes) {
                topMedicamentsSeries.getData().add(
                        new XYChart.Data<String, Number>(shortenLabel(nv.getName(), 14), nv.getValue())
                );
            }
        }

        if (distributionStockChart != null) {
            distributionStockChart.getData().clear();
            for (DashboardService.NameValue nv : stockFormes) {
                distributionStockChart.getData().add(new PieChart.Data(nv.getName(), nv.getValue()));
            }
        }

        if (stockLevelsBox != null) {
            stockLevelsBox.getChildren().clear();

            double max = 0.0;
            for (DashboardService.NameValue nv : topStock) {
                if (nv.getValue() > max) {
                    max = nv.getValue();
                }
            }

            String[] palette = new String[] { "#5856D6", "#34C759", "#FF9500", "#AF52DE", "#5AC8FA" };
            int colorIdx = 0;

            for (DashboardService.NameValue nv : topStock) {
                double progress = 0.0;
                if (max > 0.0) {
                    progress = nv.getValue() / max;
                }
                if (progress < 0.0) {
                    progress = 0.0;
                }
                if (progress > 1.0) {
                    progress = 1.0;
                }
                stockLevelsBox.getChildren().add(new ProgressItem(nv.getName(), progress, palette[colorIdx % palette.length]));
                colorIdx++;
            }

            if (topStock.isEmpty()) {
                Label empty = new Label("Aucune donnée de stock");
                empty.getStyleClass().add("text-muted");
                stockLevelsBox.getChildren().add(empty);
            }
        }
    }

    // ========== ALERTS LOADING ==========

    private void chargerAlertes() {
        Thread thread = new Thread(alerteService);
        thread.setDaemon(true);
        thread.start();

        Thread verificationThread = new Thread(new Runnable() {
            public void run() {
                synchronized (alerteService) {
                    while (!alerteService.sontAlertesCalculees()) {
                        try {
                            alerteService.wait();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            return;
                        }
                    }
                }

                Platform.runLater(new Runnable() {
                    public void run() {
                        afficherAlertes();
                    }
                });
            }
        });
        verificationThread.setDaemon(true);
        verificationThread.start();
    }

    private void afficherAlertes() {
        List<Stock> stocksBas = alerteService.getAlertesStockBas();
        List<Stock> peremptionProche = alerteService.getAlertesPeremption();

        // Update widgets
        if (stockWidget != null) {
            stockWidget.setValue(String.valueOf(stocksBas.size()));
        }
        if (peremptionWidget != null) {
            peremptionWidget.setValue(String.valueOf(peremptionProche.size()));
        }

        // Update notification count
        int totalAlertes = stocksBas.size() + peremptionProche.size();
        notificationCount.setText(String.valueOf(totalAlertes));

        // Update alert labels in content area
        Label alerteStockLabel = (Label) contentArea.lookup("#alerteStockLabel");
        Label alertePeremptionLabel = (Label) contentArea.lookup("#alertePeremptionLabel");

        if (alerteStockLabel != null) {
            alerteStockLabel.setText("Stock bas: " + stocksBas.size() + " produit(s)");
        }
        if (alertePeremptionLabel != null) {
            alertePeremptionLabel.setText("Péremption proche: " + peremptionProche.size() + " produit(s)");
        }
    }

    // ========== MENU ACTIONS ==========

    /**
     * Charge une vue FXML dans la zone de contenu.
     *
     * @param fxmlPath Chemin vers le fichier FXML
     * @param menuBtn Bouton du menu a selectionner
     * @param breadcrumb Texte du fil d'Ariane
     */
    private void loadView(String fxmlPath, Button menuBtn, String breadcrumb) {
        selectMenu(menuBtn, breadcrumb);
        contentArea.getChildren().clear();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent view = loader.load();
            VBox.setVgrow(view, Priority.ALWAYS);
            contentArea.getChildren().add(view);
            animateContentIn(view);
        } catch (IOException e) {
            System.err.println("Erreur lors du chargement de " + fxmlPath + ": " + e.getMessage());
        }
    }

    private void animateContentIn(Parent view) {
        try {
            view.setOpacity(0.0);
            FadeTransition ft = new FadeTransition(Duration.millis(160), view);
            ft.setFromValue(0.0);
            ft.setToValue(1.0);
            ft.play();
        } catch (Exception e) {
            // Ignore
        }
    }

    @FXML
    private void afficherDashboard() {
        selectMenu(btnDashboard, "Dashboard");
        afficherDashboardContent();
        alerteService.reset();
        chargerAlertes();
    }

    @FXML
    private void afficherMedicaments() {
        loadView("/fxml/medicaments.fxml", btnMedicaments, "Médicaments");
    }

    @FXML
    private void afficherVentes() {
        loadView("/fxml/ventes.fxml", btnVentes, "Ventes");
    }

    @FXML
    private void afficherStock() {
        loadView("/fxml/stock.fxml", btnStock, "Stock & Alertes");
    }

    @FXML
    private void afficherCommandes() {
        loadView("/fxml/commandes.fxml", btnCommandes, "Commandes");
    }

    @FXML
    private void afficherFournisseurs() {
        loadView("/fxml/fournisseurs.fxml", btnFournisseurs, "Fournisseurs");
    }

    @FXML
    private void afficherUtilisateurs() {
        loadView("/fxml/utilisateurs.fxml", btnUtilisateurs, "Utilisateurs");
    }

    private void afficherPageEnConstruction(String titre, String description) {
        contentArea.getChildren().clear();

        VBox content = new VBox(20);
        content.getStyleClass().add("empty-state");

        javafx.scene.Node icon = Icons.withSize(Icons.withColor(Icons.warning(), "#f39c12"), 48);

        Label titleLabel = new Label(titre);
        titleLabel.getStyleClass().add("page-title");

        Label descLabel = new Label(description);
        descLabel.getStyleClass().add("page-subtitle");

        Label infoLabel = new Label("Cette fonctionnalité est en cours de développement");
        infoLabel.getStyleClass().add("text-muted");

        content.getChildren().addAll(icon, titleLabel, descLabel, infoLabel);
        contentArea.getChildren().add(content);
    }

    // ========== SIDEBAR TOGGLE ==========

    @FXML
    private void toggleSidebar() {
        sidebarCollapsed = !sidebarCollapsed;

        if (sidebarCollapsed) {
            // Collapse sidebar
            drawer.setPrefWidth(64);
            drawer.setMinWidth(64);

            // Hide text elements
            if (logoTextContainer != null) {
                logoTextContainer.setVisible(false);
                logoTextContainer.setManaged(false);
            }
            if (searchField != null) {
                searchField.setVisible(false);
                searchField.setManaged(false);
            }

            // Hide section labels
            if (sectionPrincipal != null) {
                sectionPrincipal.setVisible(false);
                sectionPrincipal.setManaged(false);
            }
            if (sectionGestion != null) {
                sectionGestion.setVisible(false);
                sectionGestion.setManaged(false);
            }
            if (sectionAdmin != null) {
                sectionAdmin.setVisible(false);
                sectionAdmin.setManaged(false);
            }

            // Hide button text
            hideButtonText(btnDashboard);
            hideButtonText(btnMedicaments);
            hideButtonText(btnVentes);
            hideButtonText(btnStock);
            hideButtonText(btnCommandes);
            hideButtonText(btnFournisseurs);
            hideButtonText(btnUtilisateurs);

            // Update toggle button
            if (toggleSidebarBtn != null) {
                toggleSidebarBtn.setText("");
                toggleSidebarBtn.setGraphic(Icons.withSize(Icons.withColor(Icons.chevronRight(), "#6E6E73"), 14));
            }
            if (logoutBtn != null) {
                logoutBtn.setText("");
            }
        } else {
            // Expand sidebar
            drawer.setPrefWidth(240);
            drawer.setMinWidth(240);

            // Show text elements
            if (logoTextContainer != null) {
                logoTextContainer.setVisible(true);
                logoTextContainer.setManaged(true);
            }
            if (searchField != null) {
                searchField.setVisible(true);
                searchField.setManaged(true);
            }

            // Show section labels
            if (sectionPrincipal != null) {
                sectionPrincipal.setVisible(true);
                sectionPrincipal.setManaged(true);
            }
            if (sectionGestion != null) {
                sectionGestion.setVisible(true);
                sectionGestion.setManaged(true);
            }
            if (sectionAdmin != null) {
                sectionAdmin.setVisible(true);
                sectionAdmin.setManaged(true);
            }

            // Show button text
            showButtonText(btnDashboard, "Dashboard");
            showButtonText(btnMedicaments, "Medicaments");
            showButtonText(btnVentes, "Ventes");
            showButtonText(btnStock, "Stock");
            showButtonText(btnCommandes, "Commandes");
            showButtonText(btnFournisseurs, "Fournisseurs");
            showButtonText(btnUtilisateurs, "Utilisateurs");

            // Update toggle button
            if (toggleSidebarBtn != null) {
                toggleSidebarBtn.setText("Reduire");
                toggleSidebarBtn.setGraphic(Icons.withSize(Icons.withColor(Icons.chevronLeft(), "#6E6E73"), 14));
            }
            if (logoutBtn != null) {
                logoutBtn.setText("Deconnexion");
            }
        }
    }

    private void hideButtonText(Button btn) {
        if (btn != null) {
            btn.setText("");
        }
    }

    private void showButtonText(Button btn, String text) {
        if (btn != null) {
            btn.setText(text);
        }
    }

    // ========== LOGOUT ==========

    @FXML
    private void handleDeconnexion() {
        authentificationService.deconnexion();

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) contentArea.getScene().getWindow();
            Scene scene = new Scene(root, 900, 600);
            scene.getStylesheets().add(getClass().getResource(APP_CSS).toExternalForm());
            stage.setScene(scene);
            stage.setTitle("SGPA - Connexion");
            stage.setMaximized(false);
            stage.centerOnScreen();

        } catch (IOException e) {
            System.err.println("Erreur lors du retour à l'écran de connexion: " + e.getMessage());
        }
    }
}
