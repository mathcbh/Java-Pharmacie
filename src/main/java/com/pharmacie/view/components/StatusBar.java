package com.pharmacie.view.components;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TreeTableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Barre de statut affichant le nombre de resultats et le filtre actif.
 */
public class StatusBar extends HBox {

    private Label countLabel;
    private Label filterLabel;

    /** Crée une StatusBar et l'ajoute sous la TableView (dans le VBox parent). */
    public static StatusBar installerSous(TableView<?> tableView) {
        StatusBar statusBar = new StatusBar();
        if (tableView.getParent() instanceof VBox) {
            ((VBox) tableView.getParent()).getChildren().add(statusBar);
        }
        return statusBar;
    }

    /** Crée une StatusBar et l'ajoute sous le TreeTableView (dans le VBox parent). */
    public static StatusBar installerSous(TreeTableView<?> treeTableView) {
        StatusBar statusBar = new StatusBar();
        if (treeTableView.getParent() instanceof VBox) {
            ((VBox) treeTableView.getParent()).getChildren().add(statusBar);
        }
        return statusBar;
    }

    public StatusBar() {
        getStyleClass().add("status-bar");
        setAlignment(Pos.CENTER_LEFT);
        setSpacing(12);

        countLabel = new Label();
        countLabel.getStyleClass().add("status-count");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        filterLabel = new Label();
        filterLabel.getStyleClass().add("status-filter");
        filterLabel.setVisible(false);
        filterLabel.setManaged(false);

        getChildren().addAll(countLabel, spacer, filterLabel);
    }

    public void mettreAJourCompteur(int filtered, int total) {
        if (filtered == total) {
            countLabel.setText(total + " element" + (total > 1 ? "s" : ""));
        } else {
            countLabel.setText(filtered + " / " + total + " element" + (total > 1 ? "s" : ""));
        }
    }

    public void definirTextFiltre(String filter) {
        if (filter != null && !filter.isEmpty()) {
            filterLabel.setText("Filtre: \"" + filter + "\"");
            filterLabel.setVisible(true);
            filterLabel.setManaged(true);
        } else {
            effacerFiltre();
        }
    }

    public void effacerFiltre() {
        filterLabel.setText("");
        filterLabel.setVisible(false);
        filterLabel.setManaged(false);
    }
}
