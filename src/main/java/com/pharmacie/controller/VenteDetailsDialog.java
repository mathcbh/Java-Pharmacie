package com.pharmacie.controller;

import com.pharmacie.controller.service.VenteService;
import com.pharmacie.model.LigneVente;
import com.pharmacie.model.Vente;
import com.pharmacie.util.AlertUtils;
import com.pharmacie.util.DateFormatConstants;
import com.pharmacie.util.TableViewHelper;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Callback;

import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.List;

class VenteDetailsDialog extends Dialog<Void> {

    private static final String APP_CSS = "/css/dashboard.css";

    private VenteService venteService;
    private Vente vente;

    private ObservableList<LigneVente> lignes;
    private TableView<LigneVente> table;

    public VenteDetailsDialog(VenteService venteService, Vente vente) {
        this.venteService = venteService;
        this.vente = vente;
        this.lignes = FXCollections.observableArrayList();

        setTitle("Vente N°" + vente.getId());
        setHeaderText("Détails de la vente");

        try {
            getDialogPane().getStylesheets().add(getClass().getResource(APP_CSS).toExternalForm());
        } catch (Exception e) {
            // Ignore
        }

        getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        getDialogPane().setPrefWidth(820);
        getDialogPane().setPrefHeight(520);

        VBox content = new VBox(12);
        content.setPadding(new Insets(12));

        content.getChildren().add(buildMetaRow());
        content.getChildren().add(buildTable());

        VBox.setVgrow(table, Priority.ALWAYS);

        getDialogPane().setContent(content);

        loadData();
    }

    private VBox buildMetaRow() {
        SimpleDateFormat sdf = new SimpleDateFormat(DateFormatConstants.UI_DATE_HEURE);

        Label left = new Label("Date: " + sdf.format(vente.getDateHeure()));
        left.getStyleClass().add("text-secondary");

        Label right = new Label(String.format("Total: %.2f €", vente.getMontantTotal()));
        right.getStyleClass().add("card-title");

        Label badge = new Label(vente.isSurOrdonnance() ? "Ordonnance: Oui" : "Ordonnance: Non");
        badge.getStyleClass().add("status-badge");
        badge.getStyleClass().add(vente.isSurOrdonnance() ? "warning" : "success");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox row = new HBox(10);
        row.setPadding(new Insets(0, 0, 4, 0));
        row.getChildren().addAll(left, spacer, badge, right);

        VBox box = new VBox(8);
        box.getStyleClass().add("tile");
        box.getChildren().add(row);
        return box;
    }

    private TableView<LigneVente> buildTable() {
        table = new TableView<LigneVente>();
        TableViewHelper.configureNoReorder(table);

        TableColumn<LigneVente, String> medCol = new TableColumn<LigneVente, String>("Médicament");
        medCol.setPrefWidth(280);
        medCol.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<LigneVente, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<LigneVente, String> cellData) {
                return new SimpleStringProperty(cellData.getValue().getMedicament().getNomCommercial());
            }
        });

        TableColumn<LigneVente, String> dosageCol = new TableColumn<LigneVente, String>("Dosage");
        dosageCol.setPrefWidth(140);
        dosageCol.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<LigneVente, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<LigneVente, String> cellData) {
                return new SimpleStringProperty(cellData.getValue().getMedicament().getDosage());
            }
        });

        TableColumn<LigneVente, String> qteCol = new TableColumn<LigneVente, String>("Qté");
        qteCol.setPrefWidth(70);
        qteCol.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<LigneVente, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<LigneVente, String> cellData) {
                return new SimpleStringProperty(String.valueOf(cellData.getValue().getQuantite()));
            }
        });

        TableColumn<LigneVente, String> puCol = new TableColumn<LigneVente, String>("Prix unit.");
        puCol.setPrefWidth(120);
        puCol.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<LigneVente, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<LigneVente, String> cellData) {
                return new SimpleStringProperty(String.format("%.2f €", cellData.getValue().getPrixUnitaire()));
            }
        });

        TableColumn<LigneVente, String> stCol = new TableColumn<LigneVente, String>("Sous-total");
        stCol.setPrefWidth(140);
        stCol.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<LigneVente, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<LigneVente, String> cellData) {
                return new SimpleStringProperty(String.format("%.2f €", cellData.getValue().getSousTotal()));
            }
        });

        table.getColumns().add(medCol);
        table.getColumns().add(dosageCol);
        table.getColumns().add(qteCol);
        table.getColumns().add(puCol);
        table.getColumns().add(stCol);

        table.setItems(lignes);
        table.setPlaceholder(new Label("Aucune ligne trouvée"));
        return table;
    }

    private void loadData() {
        try {
            List<LigneVente> data = venteService.listerLignesVente(vente.getId());
            lignes.clear();
            lignes.addAll(data);
        } catch (SQLException e) {
            AlertUtils.showError("Erreur", "Impossible de charger les lignes de vente: " + e.getMessage());
        }
    }
}

