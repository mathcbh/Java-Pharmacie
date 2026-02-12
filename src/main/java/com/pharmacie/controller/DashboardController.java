package com.pharmacie.controller;

import com.pharmacie.controller.service.AlerteService;
import com.pharmacie.controller.service.AuthentificationService;
import com.pharmacie.controller.service.DashboardService;
import com.pharmacie.controller.service.RapportService;
import com.pharmacie.model.Stock;
import com.pharmacie.model.Utilisateur;
import com.pharmacie.util.AlerteUtils;
import com.pharmacie.util.ExecutorFactory;
import com.pharmacie.util.FormatUtils;
import com.pharmacie.util.SecuriteUtils;
import com.pharmacie.util.SessionUtils;
import com.pharmacie.util.IconeUtils;
import com.pharmacie.view.components.DashboardContentBuilder;
import com.pharmacie.view.components.MenuHelper;
import com.pharmacie.view.components.PermissionHelper;
import com.pharmacie.view.dialogs.ChangerMotDePasseDialog;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.Node;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.prefs.Preferences;

/**
 * Contrôleur pour le dashboard principal - Style DashboardFx.
 */
public class DashboardController {

    private static final String APP_CSS = "/css/dashboard.css";

    // Drawer elements
    @FXML private BorderPane rootContainer;
    @FXML private VBox drawer;
    @FXML private VBox drawerHeader;
    @FXML private VBox drawerSearch;
    @FXML private Button sidebarToggleBtn;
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
    @FXML private Button themeToggleBtn;
    @FXML private Label userAvatarLabel;
    @FXML private Label userNameLabel;
    @FXML private Label userRoleLabel;

    // Content area
    @FXML private VBox contentArea;

    private SessionUtils sessionManager;
    private AuthentificationService authentificationService;
    private AlerteService alerteService;
    private DashboardService dashboardService;
    private RapportService rapportService;

    private DashboardContentBuilder dashboardBuilder;

    private Button currentSelectedMenu;

    // Sidebar toggle (Idea 14)
    private boolean sidebarCollapsed = false;
    private static final double SIDEBAR_EXPANDED_WIDTH = 260;
    private static final double SIDEBAR_COLLAPSED_WIDTH = 64;
    private static final String DARK_THEME_CLASS = "theme-dark";
    private static final String PREF_DARK_MODE = "darkModeEnabled";
    private Map<Button, String> originalButtonTexts = new HashMap<Button, String>();
    private final List<Button> sidebarButtons = new ArrayList<Button>();
    private final Map<Node, Boolean> collapsedRestoreVisible = new HashMap<Node, Boolean>();
    private final Map<Node, Boolean> collapsedRestoreManaged = new HashMap<Node, Boolean>();
    private final Preferences preferences = Preferences.userNodeForPackage(DashboardController.class);
    private boolean darkModeEnabled = false;

    private final ExecutorService executor = ExecutorFactory.creerExecutor(3);

    public DashboardController() {
        this.sessionManager = SessionUtils.obtenirInstance();
        this.authentificationService = new AuthentificationService();
        this.alerteService = new AlerteService();
        this.dashboardService = new DashboardService();
        this.rapportService = new RapportService();
    }

    @FXML
    public void initialize() {
        configurerIcones();
        configurerTheme();
        configurerSidebar();
        configurerDecoupageDrawer();
        configurerUtilisateur();
        configurerSelectionMenu();
        configurerRecherche();
        afficherDashboardContent();
        chargerAlertes();

        // Aligner la hauteur du drawer-header sur celle du navbar
        drawerHeader.minHeightProperty().bind(navbar.heightProperty());
        drawerHeader.maxHeightProperty().bind(navbar.heightProperty());

        // Setup toast container - wrap root in StackPane if needed
        Platform.runLater(new Runnable() {
            public void run() {
                if (contentArea.getScene() != null) {
                    javafx.scene.Parent root = contentArea.getScene().getRoot();
                    if (root instanceof StackPane) {
                        com.pharmacie.view.components.Toast.definirConteneurParDefaut((StackPane) root);
                    } else {
                        // Wrap root in StackPane for toast support
                        StackPane wrapper = new StackPane(root);
                        contentArea.getScene().setRoot(wrapper);
                        com.pharmacie.view.components.Toast.definirConteneurParDefaut(wrapper);
                    }
                }
            }
        });

        // Notification badge click -> navigate to Stock
        if (notificationCount != null && notificationCount.getParent() != null) {
            notificationCount.getParent().setOnMouseClicked(new javafx.event.EventHandler<javafx.scene.input.MouseEvent>() {
                @Override
                public void handle(javafx.scene.input.MouseEvent e) {
                    afficherStock();
                }
            });
        }

        // User section click -> popup menu avec changement de mot de passe
        HBox userSection = (HBox) userNameLabel.getParent().getParent();
        userSection.setOnMouseClicked(new javafx.event.EventHandler<javafx.scene.input.MouseEvent>() {
            @Override
            public void handle(javafx.scene.input.MouseEvent e) {
                javafx.scene.control.ContextMenu menu = new javafx.scene.control.ContextMenu();

                javafx.scene.control.MenuItem changeMdpItem =
                        new javafx.scene.control.MenuItem("Changer mon mot de passe");
                changeMdpItem.setOnAction(new EventHandler<ActionEvent>() {
                    @Override
                    public void handle(ActionEvent ev) {
                        handleChangerMotDePasse();
                    }
                });

                javafx.scene.control.MenuItem decoItem =
                        new javafx.scene.control.MenuItem("Deconnexion");
                decoItem.setOnAction(new EventHandler<ActionEvent>() {
                    @Override
                    public void handle(ActionEvent ev) {
                        handleDeconnexion();
                    }
                });

                menu.getItems().addAll(changeMdpItem,
                        new javafx.scene.control.SeparatorMenuItem(), decoItem);
                menu.show(userSection, e.getScreenX(), e.getScreenY());
            }
        });
    }

    private void configurerIcones() {
        DashboardContentBuilder.configurerIconesMenu(
                notificationIconContainer,
                btnDashboard, btnMedicaments, btnVentes,
                btnStock, btnCommandes, btnFournisseurs,
                btnUtilisateurs, logoutBtn);
    }

    private void configurerTheme() {
        if (rootContainer == null || themeToggleBtn == null) {
            return;
        }
        darkModeEnabled = preferences.getBoolean(PREF_DARK_MODE, false);
        appliquerTheme(darkModeEnabled);
        themeToggleBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                darkModeEnabled = !darkModeEnabled;
                appliquerTheme(darkModeEnabled);
                preferences.putBoolean(PREF_DARK_MODE, darkModeEnabled);
            }
        });
    }

    private void appliquerTheme(boolean darkEnabled) {
        if (rootContainer == null) {
            return;
        }
        List<String> styleClasses = rootContainer.getStyleClass();
        if (darkEnabled) {
            if (!styleClasses.contains(DARK_THEME_CLASS)) {
                styleClasses.add(DARK_THEME_CLASS);
            }
        } else {
            styleClasses.remove(DARK_THEME_CLASS);
        }
        mettreAJourApparenceTheme();
    }

    private void mettreAJourApparenceTheme() {
        if (themeToggleBtn == null) {
            return;
        }
        Node icon = darkModeEnabled
                ? IconeUtils.avecTaille(IconeUtils.avecCouleur(IconeUtils.soleil(), "#FBBF24"), 16)
                : IconeUtils.avecTaille(IconeUtils.avecCouleur(IconeUtils.lune(), "#475569"), 16);
        themeToggleBtn.setGraphic(icon);
        Tooltip tooltip = themeToggleBtn.getTooltip();
        if (tooltip == null) {
            tooltip = new Tooltip();
            themeToggleBtn.setTooltip(tooltip);
        }
        tooltip.setText(darkModeEnabled ? "Passer en mode clair" : "Passer en mode sombre");
    }

    private void configurerUtilisateur() {
        Utilisateur utilisateur = sessionManager.getUtilisateur();

        if (utilisateur != null) {
            // Update user info in navbar
            String fullName = utilisateur.getPrenom() + " " + utilisateur.getNom();
            userNameLabel.setText(fullName);
            String role = utilisateur.getRole();
            userRoleLabel.setText(role.charAt(0) + role.substring(1).toLowerCase());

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
            PermissionHelper.masquerSiNonAutorise(
                    SecuriteUtils.estPharmacien(), btnUtilisateurs, btnFournisseurs, sectionAdmin);
        }
    }

    private void configurerSelectionMenu() {
        currentSelectedMenu = btnDashboard;
        MenuHelper.selectionnerBouton(null, btnDashboard);
    }

    private void selectionnerMenu(Button btn, String breadcrumb) {
        MenuHelper.selectionnerBouton(currentSelectedMenu, btn);
        currentSelectedMenu = btn;
        breadcrumbLabel.setText(breadcrumb);
        if (contentArea.getScene() != null && contentArea.getScene().getWindow() != null) {
            ((Stage) contentArea.getScene().getWindow()).setTitle("Dauphine Pharmacie - " + breadcrumb);
        }
    }

    private void configurerRecherche() {
        if (searchField != null) {
            final Button[] boutonsRestreints = SecuriteUtils.estPharmacien()
                    ? new Button[0]
                    : new Button[]{btnUtilisateurs, btnFournisseurs};
            searchField.textProperty().addListener(new ChangeListener<String>() {
                @Override
                public void changed(ObservableValue<? extends String> obs, String old, String newVal) {
                    MenuHelper.filtrerBoutons(menuContainer, newVal, boutonsRestreints);
                }
            });
            com.pharmacie.view.components.SearchField.encapsuler(searchField);
        }
    }

    // ========== DASHBOARD CONTENT ==========

    private void afficherDashboardContent() {
        dashboardBuilder = new DashboardContentBuilder();
        EventHandler<ActionEvent> onRapportPDF = null;
        if (SecuriteUtils.estPharmacien()) {
            onRapportPDF = new EventHandler<ActionEvent>() {
                @Override
                public void handle(ActionEvent event) {
                    genererRapportPDF();
                }
            };
        }
        Utilisateur utilisateur = sessionManager.getUtilisateur();
        String prenom = (utilisateur != null) ? utilisateur.getPrenom() : null;
        dashboardBuilder.construire(contentArea, onRapportPDF, prenom);
        configurerClicsWidgets();
        chargerDashboardDonnees();
        DashboardContentBuilder.animerContenu(contentArea);
    }

    private void configurerClicsWidgets() {
        if (dashboardBuilder.getMedicamentsWidget() != null) {
            dashboardBuilder.getMedicamentsWidget().getStyleClass().add("widget-card-clickable");
            dashboardBuilder.getMedicamentsWidget().setOnMouseClicked(new javafx.event.EventHandler<javafx.scene.input.MouseEvent>() {
                @Override
                public void handle(javafx.scene.input.MouseEvent e) {
                    afficherMedicaments();
                }
            });
        }
        if (dashboardBuilder.getVentesWidget() != null) {
            dashboardBuilder.getVentesWidget().getStyleClass().add("widget-card-clickable");
            dashboardBuilder.getVentesWidget().setOnMouseClicked(new javafx.event.EventHandler<javafx.scene.input.MouseEvent>() {
                @Override
                public void handle(javafx.scene.input.MouseEvent e) {
                    afficherVentes();
                }
            });
        }
        if (dashboardBuilder.getStockWidget() != null) {
            dashboardBuilder.getStockWidget().getStyleClass().add("widget-card-clickable");
            dashboardBuilder.getStockWidget().setOnMouseClicked(new javafx.event.EventHandler<javafx.scene.input.MouseEvent>() {
                @Override
                public void handle(javafx.scene.input.MouseEvent e) {
                    afficherStock();
                }
            });
        }
        if (dashboardBuilder.getPeremptionWidget() != null) {
            dashboardBuilder.getPeremptionWidget().getStyleClass().add("widget-card-clickable");
            dashboardBuilder.getPeremptionWidget().setOnMouseClicked(new javafx.event.EventHandler<javafx.scene.input.MouseEvent>() {
                @Override
                public void handle(javafx.scene.input.MouseEvent e) {
                    afficherStock();
                }
            });
        }
    }

    private void chargerDashboardDonnees() {
        executor.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    final int nbMedicaments = dashboardService.compterMedicaments();
                    final double caJour = dashboardService.chiffreAffairesDuJour();
                    final java.util.List<DashboardService.JourValeur> ca7j = dashboardService.chiffreAffairesDerniersJours(7);
                    final java.util.List<DashboardService.NomValeur> topVentes = dashboardService.topMedicamentsVendus(5);
                    final java.util.List<DashboardService.NomValeur> stockFormes = dashboardService.stockParFormeGalenique();
                    final java.util.List<DashboardService.NomValeur> topStock = dashboardService.topStockMedicaments(5);

                    Platform.runLater(new Runnable() {
                        @Override
                        public void run() {
                            appliquerDonneesDashboard(nbMedicaments, caJour, ca7j, topVentes, stockFormes, topStock);
                        }
                    });
                } catch (Exception e) {
                    System.err.println("Erreur dashboard BDD: " + e.getMessage());
                }
            }
        });
    }

    private void appliquerDonneesDashboard(
            int nbMedicaments,
            double caJour,
            java.util.List<DashboardService.JourValeur> ca7j,
            java.util.List<DashboardService.NomValeur> topVentes,
            java.util.List<DashboardService.NomValeur> stockFormes,
            java.util.List<DashboardService.NomValeur> topStock
    ) {
        if (dashboardBuilder.getMedicamentsWidget() != null) {
            dashboardBuilder.getMedicamentsWidget().setValue(String.valueOf(nbMedicaments));
        }
        if (dashboardBuilder.getVentesWidget() != null) {
            dashboardBuilder.getVentesWidget().setValue(FormatUtils.formaterMonnaieEntiere(caJour));
        }

        // Convertir les données service en types builder
        java.util.List<DashboardContentBuilder.JourValeur> ventesData = new java.util.ArrayList<DashboardContentBuilder.JourValeur>();
        for (DashboardService.JourValeur dv : ca7j) {
            ventesData.add(new DashboardContentBuilder.JourValeur(dv.getLibelle(), dv.getValeur()));
        }
        dashboardBuilder.mettreAJourGraphiqueVentes(ventesData);

        java.util.List<DashboardContentBuilder.NomValeur> topData = new java.util.ArrayList<DashboardContentBuilder.NomValeur>();
        for (DashboardService.NomValeur nv : topVentes) {
            topData.add(new DashboardContentBuilder.NomValeur(nv.getNom(), nv.getValeur()));
        }
        dashboardBuilder.mettreAJourGraphiqueTopMedicaments(topData);

        java.util.List<DashboardContentBuilder.NomValeur> stockFormesData = new java.util.ArrayList<DashboardContentBuilder.NomValeur>();
        for (DashboardService.NomValeur nv : stockFormes) {
            stockFormesData.add(new DashboardContentBuilder.NomValeur(nv.getNom(), nv.getValeur()));
        }
        dashboardBuilder.mettreAJourGraphiqueDistribution(stockFormesData);

        java.util.List<DashboardContentBuilder.NomValeur> stockLevelsData = new java.util.ArrayList<DashboardContentBuilder.NomValeur>();
        for (DashboardService.NomValeur nv : topStock) {
            stockLevelsData.add(new DashboardContentBuilder.NomValeur(nv.getNom(), nv.getValeur()));
        }
        dashboardBuilder.appliquerNiveauxStock(stockLevelsData);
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

        // Update alert labels via builder
        if (dashboardBuilder != null) {
            dashboardBuilder.mettreAJourAlertes(stocksBas.size(), peremptionProche.size());
        }
    }

    // ========== MENU ACTIONS ==========

    /** Charge une vue FXML dans la zone de contenu. */
    private void chargerVue(String fxmlPath, Button menuBtn, String breadcrumb) {
        selectionnerMenu(menuBtn, breadcrumb);
        // Fade out current content then load new view
        if (!contentArea.getChildren().isEmpty()) {
            final javafx.scene.Node oldContent = contentArea.getChildren().get(0);
            javafx.animation.FadeTransition fadeOut = new javafx.animation.FadeTransition(
                    javafx.util.Duration.millis(80), oldContent);
            fadeOut.setToValue(0);
            final String path = fxmlPath;
            fadeOut.setOnFinished(new EventHandler<ActionEvent>() {
                @Override
                public void handle(ActionEvent e) {
                    chargerContenuVue(path);
                }
            });
            fadeOut.play();
            return;
        }
        chargerContenuVue(fxmlPath);
    }

    private void chargerContenuVue(String fxmlPath) {
        contentArea.getChildren().clear();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent view = loader.load();
            VBox.setVgrow(view, Priority.ALWAYS);
            contentArea.getChildren().add(view);
            DashboardContentBuilder.animerContenu(view);
        } catch (IOException e) {
            System.err.println("Erreur lors du chargement de " + fxmlPath + ": " + e.getMessage());
        }
    }

    @FXML
    private void afficherDashboard() {
        selectionnerMenu(btnDashboard, "Dashboard");
        afficherDashboardContent();
        alerteService.reinitialiser();
        chargerAlertes();
    }

    @FXML
    private void afficherMedicaments() {
        chargerVue("/fxml/medicaments.fxml", btnMedicaments, "Médicaments");
    }

    @FXML
    private void afficherVentes() {
        chargerVue("/fxml/ventes.fxml", btnVentes, "Ventes");
    }

    @FXML
    private void afficherStock() {
        chargerVue("/fxml/stock.fxml", btnStock, "Stock & Alertes");
    }

    @FXML
    private void afficherCommandes() {
        chargerVue("/fxml/commandes.fxml", btnCommandes, "Commandes");
    }

    @FXML
    private void afficherFournisseurs() {
        chargerVue("/fxml/fournisseurs.fxml", btnFournisseurs, "Fournisseurs");
    }

    @FXML
    private void afficherUtilisateurs() {
        chargerVue("/fxml/utilisateurs.fxml", btnUtilisateurs, "Utilisateurs");
    }

    // ========== SIDEBAR TOGGLE (Idea 14) ==========

    private void configurerSidebar() {
        if (sidebarToggleBtn != null) {
            sidebarToggleBtn.setGraphic(IconeUtils.menu());

            // Sauvegarder les textes originaux des boutons du menu
            originalButtonTexts.put(btnDashboard, btnDashboard.getText());
            originalButtonTexts.put(btnMedicaments, btnMedicaments.getText());
            originalButtonTexts.put(btnVentes, btnVentes.getText());
            originalButtonTexts.put(btnStock, btnStock.getText());
            originalButtonTexts.put(btnCommandes, btnCommandes.getText());
            originalButtonTexts.put(btnFournisseurs, btnFournisseurs.getText());
            originalButtonTexts.put(btnUtilisateurs, btnUtilisateurs.getText());
            originalButtonTexts.put(logoutBtn, logoutBtn.getText());
            sidebarButtons.add(btnDashboard);
            sidebarButtons.add(btnMedicaments);
            sidebarButtons.add(btnVentes);
            sidebarButtons.add(btnStock);
            sidebarButtons.add(btnCommandes);
            sidebarButtons.add(btnFournisseurs);
            sidebarButtons.add(btnUtilisateurs);
            sidebarButtons.add(logoutBtn);

            sidebarToggleBtn.setOnAction(new EventHandler<ActionEvent>() {
                @Override
                public void handle(ActionEvent event) {
                    basculerMenu();
                }
            });
        }
    }

    /** Clip pour éviter le débordement des boutons quand la sidebar est repliée. */
    private void configurerDecoupageDrawer() {
        if (drawer == null) {
            return;
        }
        Rectangle clip = new Rectangle(SIDEBAR_EXPANDED_WIDTH, 800);
        drawer.setClip(clip);
        drawer.layoutBoundsProperty().addListener(new ChangeListener<javafx.geometry.Bounds>() {
            @Override
            public void changed(ObservableValue<? extends javafx.geometry.Bounds> obs,
                                javafx.geometry.Bounds ancien, javafx.geometry.Bounds nouveau) {
                clip.setWidth(nouveau.getWidth());
                clip.setHeight(nouveau.getHeight());
            }
        });
    }

    /**
     * Bascule l'état de la sidebar entre replié (64px) et déplié (260px)
     * avec une animation de transition.
     */
    private void basculerMenu() {
        sidebarCollapsed = !sidebarCollapsed;

        double targetWidth = sidebarCollapsed ? SIDEBAR_COLLAPSED_WIDTH : SIDEBAR_EXPANDED_WIDTH;

        // Animation de la largeur
        Timeline timeline = new Timeline(
                new KeyFrame(Duration.millis(200),
                        new KeyValue(drawer.prefWidthProperty(), targetWidth),
                        new KeyValue(drawer.minWidthProperty(), targetWidth),
                        new KeyValue(drawer.maxWidthProperty(), targetWidth)
                )
        );

        if (sidebarCollapsed) {
            drawer.getStyleClass().add("collapsed");
            cacherNoeud(logoTextContainer);
            cacherNoeud(logoIcon);
            cacherNoeud(drawerSearch);
            cacherNoeud(sectionPrincipal);
            cacherNoeud(sectionGestion);
            cacherNoeud(sectionAdmin);

            // Passer en mode icône-only
            for (Button button : sidebarButtons) {
                if (button == null) {
                    continue;
                }
                button.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
                button.setAlignment(Pos.CENTER);
                button.setGraphicTextGap(0);
            }
        } else {
            timeline.setOnFinished(new EventHandler<ActionEvent>() {
                @Override
                public void handle(ActionEvent event) {
                    drawer.getStyleClass().remove("collapsed");
                    restaurerNoeud(logoTextContainer);
                    restaurerNoeud(logoIcon);
                    restaurerNoeud(drawerSearch);
                    restaurerNoeud(sectionPrincipal);
                    restaurerNoeud(sectionGestion);
                    restaurerNoeud(sectionAdmin);

                    for (Map.Entry<Button, String> entry : originalButtonTexts.entrySet()) {
                        entry.getKey().setText(entry.getValue());
                    }
                    for (Button button : sidebarButtons) {
                        if (button == null) {
                            continue;
                        }
                        button.setContentDisplay(ContentDisplay.LEFT);
                        button.setAlignment(Pos.CENTER_LEFT);
                        button.setGraphicTextGap(8);
                    }
                }
            });
        }

        timeline.play();
    }

    private void cacherNoeud(Node node) {
        if (node == null) {
            return;
        }
        collapsedRestoreVisible.put(node, node.isVisible());
        collapsedRestoreManaged.put(node, node.isManaged());
        node.setVisible(false);
        node.setManaged(false);
    }

    private void restaurerNoeud(Node node) {
        if (node == null) {
            return;
        }
        Boolean visible = collapsedRestoreVisible.get(node);
        Boolean managed = collapsedRestoreManaged.get(node);
        node.setVisible(visible != null ? visible.booleanValue() : true);
        node.setManaged(managed != null ? managed.booleanValue() : true);
    }

    // ========== CHANGEMENT MOT DE PASSE (Idea 19) ==========

    private void handleChangerMotDePasse() {
        ChangerMotDePasseDialog dialog = new ChangerMotDePasseDialog();
        Optional<String[]> result = dialog.showAndWait();
        if (result.isPresent()) {
            String[] mdps = result.get();
            final String ancien = mdps[0];
            final String nouveau = mdps[1];
            final int userId = sessionManager.getUtilisateur().getId();
            executor.execute(new Runnable() {
                @Override
                public void run() {
                    try {
                        authentificationService.changerMotDePasse(userId, ancien, nouveau);
                        Platform.runLater(new Runnable() {
                            @Override
                            public void run() {
                                AlerteUtils.afficherSucces("Mot de passe modifié avec succès !");
                            }
                        });
                    } catch (final Exception e) {
                        Platform.runLater(new Runnable() {
                            @Override
                            public void run() {
                                AlerteUtils.afficherErreur("Erreur", e.getMessage());
                            }
                        });
                    }
                }
            });
        }
    }

    // ========== RAPPORT PDF ==========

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
                            AlerteUtils.afficherSucces("Rapport PDF généré avec succès :\n" + fichier.getAbsolutePath());
                        }
                    });
                } catch (Exception e) {
                    Platform.runLater(new Runnable() {
                        @Override
                        public void run() {
                            AlerteUtils.afficherErreur("Erreur", "Erreur lors de la génération du rapport : " + e.getMessage());
                        }
                    });
                }
            }
        });
    }

    // ========== LOGOUT ==========

    @FXML
    private void handleDeconnexion() {
        boolean confirm = AlerteUtils.confirmer(
                "Déconnexion",
                "Êtes-vous sur de vouloir vous déconnecter ?\nToute donnée non sauvegardée sera perdue.");
        if (!confirm) return;

        executor.shutdownNow();
        authentificationService.deconnexion();

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
            Parent root = loader.load();

            Scene currentScene = contentArea.getScene();
            Stage stage = (Stage) currentScene.getWindow();
            Scene scene = new Scene(root, currentScene.getWidth(), currentScene.getHeight());
            scene.getStylesheets().add(getClass().getResource(APP_CSS).toExternalForm());
            stage.setScene(scene);
            stage.setTitle("Dauphine Pharmacie - Connexion");

        } catch (IOException e) {
            System.err.println("Erreur lors du retour à l'écran de connexion: " + e.getMessage());
        }
    }
}
