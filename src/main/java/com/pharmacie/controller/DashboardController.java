package com.pharmacie.controller;

import com.pharmacie.controller.service.AlerteService;
import com.pharmacie.controller.service.AuthentificationService;
import com.pharmacie.controller.service.DashboardService;
import com.pharmacie.controller.service.RapportService;
import com.pharmacie.model.Stock;
import com.pharmacie.model.Utilisateur;
import com.pharmacie.util.AlertUtils;
import com.pharmacie.util.ExecutorFactory;
import com.pharmacie.util.SecurityUtils;
import com.pharmacie.util.SessionManager;
import com.pharmacie.view.components.DashboardContentBuilder;
import com.pharmacie.view.components.ProgressItem;
import com.pharmacie.util.Icons;
import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.collections.FXCollections;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutorService;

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
    @FXML private Button logoutBtn;
    @FXML private Label sectionPrincipal;
    @FXML private Label sectionGestion;
    @FXML private Label sectionAdmin;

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
    private RapportService rapportService;

    private DashboardContentBuilder dashboardBuilder;

    private Button currentSelectedMenu;

    private final ExecutorService executor = ExecutorFactory.creerExecutor(3);

    public DashboardController() {
        this.sessionManager = SessionManager.getInstance();
        this.authentificationService = new AuthentificationService();
        this.alerteService = new AlerteService();
        this.dashboardService = new DashboardService();
        this.rapportService = new RapportService();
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
            if (!SecurityUtils.isPharmacien()) {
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
                    boolean estPharmacien = SecurityUtils.isPharmacien();
                    for (javafx.scene.Node node : menuContainer.getChildren()) {
                        if (node instanceof Button) {
                            Button btn = (Button) node;
                            // Ne pas ré-afficher les boutons masqués par les permissions
                            if (!estPharmacien && (btn == btnUtilisateurs || btn == btnFournisseurs)) {
                                continue;
                            }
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
        dashboardBuilder = new DashboardContentBuilder();
        dashboardBuilder.build(contentArea, new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                genererRapportPDF();
            }
        });
        chargerDashboardDonnees();
    }

    private void chargerDashboardDonnees() {
        executor.execute(new Runnable() {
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
    }

    private void applyDashboardData(
            int nbMedicaments,
            double caJour,
            java.util.List<DashboardService.DayValue> ca7j,
            java.util.List<DashboardService.NameValue> topVentes,
            java.util.List<DashboardService.NameValue> stockFormes,
            java.util.List<DashboardService.NameValue> topStock
    ) {
        if (dashboardBuilder.getMedicamentsWidget() != null) {
            dashboardBuilder.getMedicamentsWidget().setValue(String.valueOf(nbMedicaments));
        }
        if (dashboardBuilder.getVentesWidget() != null) {
            dashboardBuilder.getVentesWidget().setValue(String.format("%.0f €", caJour));
        }

        XYChart.Series<String, Number> ventesSeries = dashboardBuilder.getVentesSeries();
        javafx.scene.chart.CategoryAxis ventesXAxis = dashboardBuilder.getVentesXAxis();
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

        XYChart.Series<String, Number> topMedicamentsSeries = dashboardBuilder.getTopMedicamentsSeries();
        javafx.scene.chart.CategoryAxis topMedicamentsXAxis = dashboardBuilder.getTopMedicamentsXAxis();
        if (topMedicamentsSeries != null && topMedicamentsXAxis != null) {
            topMedicamentsSeries.getData().clear();
            java.util.List<String> medsLabels = new java.util.ArrayList<String>();
            for (DashboardService.NameValue nv : topVentes) {
                medsLabels.add(DashboardContentBuilder.shortenLabel(nv.getName(), 14));
            }
            topMedicamentsXAxis.setCategories(FXCollections.observableArrayList(medsLabels));
            for (DashboardService.NameValue nv : topVentes) {
                topMedicamentsSeries.getData().add(
                        new XYChart.Data<String, Number>(DashboardContentBuilder.shortenLabel(nv.getName(), 14), nv.getValue())
                );
            }
        }

        PieChart distributionStockChart = dashboardBuilder.getDistributionStockChart();
        if (distributionStockChart != null) {
            distributionStockChart.getData().clear();
            for (DashboardService.NameValue nv : stockFormes) {
                distributionStockChart.getData().add(new PieChart.Data(nv.getName(), nv.getValue()));
            }
        }

        VBox stockLevelsBox = dashboardBuilder.getStockLevelsBox();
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
        executor.execute(alerteService);
        executor.execute(new Runnable() {
            public void run() {
                alerteService.attendreCalcul();
                Platform.runLater(new Runnable() {
                    public void run() {
                        afficherAlertes();
                    }
                });
            }
        });
    }

    private void afficherAlertes() {
        List<Stock> stocksBas = alerteService.getAlertesStockBas();
        List<Stock> peremptionProche = alerteService.getAlertesPeremption();

        // Update widgets
        if (dashboardBuilder != null && dashboardBuilder.getStockWidget() != null) {
            dashboardBuilder.getStockWidget().setValue(String.valueOf(stocksBas.size()));
        }
        if (dashboardBuilder != null && dashboardBuilder.getPeremptionWidget() != null) {
            dashboardBuilder.getPeremptionWidget().setValue(String.valueOf(peremptionProche.size()));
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
     * @param menuBtn Bouton du menu à sélectionner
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

    // ========== RAPPORT PDF ==========

    /**
     * Génère un rapport financier PDF via un FileChooser.
     * L'opération de génération est exécutée en arrière-plan.
     */
    private void genererRapportPDF() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Enregistrer le rapport PDF");
        fileChooser.setInitialFileName("rapport_sgpa.pdf");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Fichiers PDF", "*.pdf"));

        Stage stage = (Stage) contentArea.getScene().getWindow();
        final File fichier = fileChooser.showSaveDialog(stage);

        if (fichier == null) {
            return;
        }

        executor.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    rapportService.genererRapport(fichier);
                    Platform.runLater(new Runnable() {
                        @Override
                        public void run() {
                            AlertUtils.showSuccess("Rapport PDF généré avec succès :\n" + fichier.getAbsolutePath());
                        }
                    });
                } catch (Exception e) {
                    Platform.runLater(new Runnable() {
                        @Override
                        public void run() {
                            AlertUtils.showError("Erreur", "Erreur lors de la génération du rapport : " + e.getMessage());
                        }
                    });
                }
            }
        });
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
