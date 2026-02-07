package com.pharmacie.view.components;

import com.pharmacie.util.Icons;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Drawer/SideNav component - Left sidebar navigation inspired by DashboardFx.
 * Contains header with logo, menu items, and footer.
 */
public class Drawer extends VBox {

    private VBox menuContainer;
    private List<Button> menuItems = new ArrayList<Button>();
    private Button selectedItem;
    private Consumer<String> onMenuSelect;
    private TextField searchField;

    public Drawer() {
        setId("drawer");

        // Header
        VBox header = createHeader();

        // Menu (scrollable)
        ScrollPane menuScroll = createMenu();
        VBox.setVgrow(menuScroll, Priority.ALWAYS);

        // Footer
        VBox footer = createFooter();

        getChildren().addAll(header, menuScroll, footer);
    }

    private VBox createHeader() {
        VBox header = new VBox(12);
        header.getStyleClass().add("drawer-header");

        // Logo row
        HBox logoRow = new HBox(12);
        logoRow.setAlignment(Pos.CENTER_LEFT);

        Node logo = Icons.withSize(Icons.withColor(Icons.pill(), "#007aff"), 24);

        VBox titleBox = new VBox(2);
        Label title = new Label("SGPA");
        title.getStyleClass().add("drawer-title");

        Label subtitle = new Label("Pharmacie v1.0");
        subtitle.getStyleClass().add("drawer-subtitle");

        titleBox.getChildren().addAll(title, subtitle);
        logoRow.getChildren().addAll(logo, titleBox);

        // Search field
        searchField = new TextField();
        searchField.setPromptText("Rechercher...");
        searchField.getStyleClass().add("drawer-search");
        searchField.textProperty().addListener(new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> obs, String old, String newVal) {
                filterMenu(newVal);
            }
        });

        header.getChildren().addAll(logoRow, searchField);
        return header;
    }

    private ScrollPane createMenu() {
        menuContainer = new VBox(5);
        menuContainer.getStyleClass().add("drawer-menu");
        menuContainer.setPadding(new Insets(10));

        // Add default menu items
        addSeparator("PRINCIPAL");
        addMenuItem("dashboard", Icons.dashboard(), "Dashboard");
        addMenuItem("medicaments", Icons.medicament(), "Médicaments");
        addMenuItem("ventes", Icons.sales(), "Ventes");

        addSeparator("GESTION");
        addMenuItem("stock", Icons.stock(), "Stock & Alertes");
        addMenuItem("commandes", Icons.orders(), "Commandes");
        addMenuItem("fournisseurs", Icons.orders(), "Fournisseurs");

        addSeparator("ADMINISTRATION");
        addMenuItem("utilisateurs", Icons.users(), "Utilisateurs");
        addMenuItem("rapports", Icons.receipt(), "Rapports");
        addMenuItem("parametres", Icons.edit(), "Paramètres");

        // Select dashboard by default
        if (!menuItems.isEmpty()) {
            selectMenuItem(menuItems.get(0));
        }

        ScrollPane scroll = new ScrollPane(menuContainer);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        return scroll;
    }

    private VBox createFooter() {
        VBox footer = new VBox(15);
        footer.getStyleClass().add("drawer-footer");
        footer.setAlignment(Pos.CENTER);
        footer.setPadding(new Insets(15));

        Label footerTitle = new Label("Besoin d'aide ?");
        footerTitle.getStyleClass().add("drawer-footer-title");

        Button helpButton = new Button("Support");
        helpButton.getStyleClass().add("drawer-footer-button");

        footer.getChildren().addAll(footerTitle, helpButton);

        // Wrap in container with margin
        VBox footerWrapper = new VBox(footer);
        footerWrapper.setPadding(new Insets(10, 15, 15, 15));

        return footerWrapper;
    }

    public void addSeparator(String text) {
        VBox separator = new VBox();
        separator.getStyleClass().add("drawer-separator");

        Label label = new Label(text);
        label.getStyleClass().add("drawer-separator-text");

        separator.getChildren().add(label);
        menuContainer.getChildren().add(separator);
    }

    public void addMenuItem(final String id, Node icon, String text) {
        final Button item = new Button(text);
        item.setGraphic(Icons.withSize(icon, 16));
        item.setId(id);
        item.getStyleClass().add("drawer-item");
        item.setMaxWidth(Double.MAX_VALUE);
        item.setAlignment(Pos.CENTER_LEFT);

        item.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                selectMenuItem(item);
                if (onMenuSelect != null) {
                    onMenuSelect.accept(id);
                }
            }
        });

        menuItems.add(item);
        menuContainer.getChildren().add(item);
    }

    private void selectMenuItem(Button item) {
        // Deselect previous
        if (selectedItem != null) {
            selectedItem.getStyleClass().remove("selected");
        }

        // Select new
        selectedItem = item;
        selectedItem.getStyleClass().add("selected");
    }

    public void selectMenuById(String id) {
        for (Button item : menuItems) {
            if (id.equals(item.getId())) {
                selectMenuItem(item);
                break;
            }
        }
    }

    private void filterMenu(String search) {
        String lower = search.toLowerCase();
        for (Button item : menuItems) {
            boolean visible = item.getText().toLowerCase().contains(lower);
            item.setVisible(visible);
            item.setManaged(visible);
        }
    }

    public void setOnMenuSelect(Consumer<String> handler) {
        this.onMenuSelect = handler;
    }

    public void setUserMenuVisible(boolean visible) {
        // Find and update utilisateurs menu item visibility
        for (Button item : menuItems) {
            if ("utilisateurs".equals(item.getId())) {
                item.setVisible(visible);
                item.setManaged(visible);
                break;
            }
        }
    }

    public void addLogoutButton(final Runnable onLogout) {
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button logoutBtn = new Button("Déconnexion");
        logoutBtn.setGraphic(Icons.withSize(Icons.withColor(Icons.logout(), "#e74c3c"), 16));
        logoutBtn.getStyleClass().addAll("drawer-item");
        logoutBtn.setStyle("-fx-text-fill: #e74c3c;");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setAlignment(Pos.CENTER_LEFT);
        logoutBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                if (onLogout != null) {
                    onLogout.run();
                }
            }
        });

        // Insert before footer (index = children.size() - 1)
        int footerIndex = getChildren().size() - 1;
        VBox logoutContainer = new VBox(logoutBtn);
        logoutContainer.setPadding(new Insets(10, 15, 5, 15));

        getChildren().add(footerIndex, logoutContainer);
    }
}
