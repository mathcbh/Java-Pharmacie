package com.pharmacie.view.dialogs;

import com.pharmacie.controller.LignesCommandeActions;
import com.pharmacie.model.Commande;
import com.pharmacie.model.LigneCommande;
import com.pharmacie.model.Medicament;
import com.pharmacie.util.AlertUtils;
import com.pharmacie.util.DateFormatConstants;
import com.pharmacie.util.FormatUtils;
import com.pharmacie.util.Icons;
import com.pharmacie.util.TableViewHelper;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Callback;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Optional;

/**
 * Dialog pour afficher et gérer les lignes d'une commande.
 * Le dialog est une vue pure : il collecte les inputs utilisateur
 * et délègue toutes les actions au contrôleur via LignesCommandeActions.
 */
public class LignesCommandeDialog extends Dialog<Void> {

    private static final String APP_CSS = "/css/dashboard.css";

    private LignesCommandeActions actions;
    private List<Medicament> medicaments;

    private Commande commande;
    private TableView<LigneCommande> lignesTable;
    private ObservableList<LigneCommande> lignesList;
    private Label totalLabel;

    /**
     * Crée le dialog de gestion des lignes de commande.
     *
     * @param commande la commande parente
     * @param medicaments la liste des médicaments disponibles
     * @param editable true si la commande est modifiable (déterminé par le contrôleur)
     * @param actions les callbacks vers le contrôleur
     */
    public LignesCommandeDialog(Commande commande, List<Medicament> medicaments,
                                boolean editable, LignesCommandeActions actions) {
        this.actions = actions;
        this.medicaments = medicaments;
        this.commande = commande;
        this.lignesList = FXCollections.observableArrayList();

        setTitle("Commande N°" + commande.getId());
        setHeaderText("Gestion des lignes de commande");

        try {
            getDialogPane().getStylesheets().add(LignesCommandeDialog.class.getResource(APP_CSS).toExternalForm());
        } catch (Exception e) {
            // Ignore
        }

        getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        getDialogPane().setPrefWidth(700);
        getDialogPane().setPrefHeight(500);

        VBox content = new VBox(15);
        content.setPadding(new Insets(10));

        // Order info
        SimpleDateFormat sdf = new SimpleDateFormat(DateFormatConstants.UI_DATE_HEURE);
        VBox infoBox = new VBox(5);
        infoBox.getStyleClass().add("tile");
        infoBox.getChildren().addAll(
            new Label("Fournisseur: " + commande.getFournisseur().getNom()),
            new Label("Date: " + sdf.format(commande.getDateCommande())),
            new Label("Statut: " + commande.getStatut())
        );

        // Toolbar for line items
        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        Button addBtn = new Button("Ajouter ligne");
        addBtn.setGraphic(Icons.add());
        addBtn.getStyleClass().add("btn-primary");
        addBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                handleAddLigne();
            }
        });

        Button editBtn = new Button("Modifier");
        editBtn.setGraphic(Icons.edit());
        editBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                handleEditLigne();
            }
        });

        Button deleteBtn = new Button("Supprimer");
        deleteBtn.setGraphic(Icons.delete());
        deleteBtn.getStyleClass().add("btn-danger");
        deleteBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                handleDeleteLigne();
            }
        });

        Button alertBtn = new Button("Produits en alerte");
        alertBtn.setGraphic(Icons.warning());
        alertBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                handleAjouterProduitsEnAlerte();
            }
        });

        addBtn.setDisable(!editable);
        editBtn.setDisable(!editable);
        deleteBtn.setDisable(!editable);
        alertBtn.setDisable(!editable);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        totalLabel = new Label(FormatUtils.formatTotal(0));
        totalLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        toolbar.getChildren().addAll(addBtn, editBtn, deleteBtn, alertBtn, spacer, totalLabel);

        // Table
        lignesTable = new TableView<LigneCommande>();
        TableViewHelper.configureNoReorder(lignesTable);
        lignesTable.setPlaceholder(new Label("Aucune ligne de commande"));
        VBox.setVgrow(lignesTable, Priority.ALWAYS);

        TableColumn<LigneCommande, String> medicamentCol = new TableColumn<LigneCommande, String>("Médicament");
        medicamentCol.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<LigneCommande, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<LigneCommande, String> cellData) {
                return new SimpleStringProperty(cellData.getValue().getMedicament().getNomCommercial());
            }
        });
        medicamentCol.setPrefWidth(200);

        TableColumn<LigneCommande, String> dosageCol = new TableColumn<LigneCommande, String>("Dosage");
        dosageCol.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<LigneCommande, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<LigneCommande, String> cellData) {
                return new SimpleStringProperty(cellData.getValue().getMedicament().getDosage());
            }
        });
        dosageCol.setPrefWidth(100);

        TableColumn<LigneCommande, Integer> quantiteCol = new TableColumn<LigneCommande, Integer>("Quantité");
        quantiteCol.setCellValueFactory(new PropertyValueFactory<LigneCommande, Integer>("quantite"));
        quantiteCol.setPrefWidth(80);

        TableColumn<LigneCommande, String> prixCol = new TableColumn<LigneCommande, String>("Prix Achat");
        prixCol.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<LigneCommande, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<LigneCommande, String> cellData) {
                return new SimpleStringProperty(FormatUtils.formatMonnaie(cellData.getValue().getPrixAchat()));
            }
        });
        prixCol.setPrefWidth(100);

        TableColumn<LigneCommande, String> sousTotalCol = new TableColumn<LigneCommande, String>("Sous-total");
        sousTotalCol.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<LigneCommande, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<LigneCommande, String> cellData) {
                return new SimpleStringProperty(FormatUtils.formatMonnaie(cellData.getValue().getSousTotal()));
            }
        });
        sousTotalCol.setPrefWidth(100);

        lignesTable.getColumns().add(medicamentCol);
        lignesTable.getColumns().add(dosageCol);
        lignesTable.getColumns().add(quantiteCol);
        lignesTable.getColumns().add(prixCol);
        lignesTable.getColumns().add(sousTotalCol);
        lignesTable.setItems(lignesList);

        if (!editable) {
            Label warningLabel = new Label("Cette commande n'est plus modifiable (statut: " + commande.getStatut() + ")");
            warningLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-style: italic;");
            content.getChildren().add(warningLabel);
        }

        content.getChildren().addAll(infoBox, toolbar, lignesTable);
        getDialogPane().setContent(content);

        refreshLignes();
    }

    /**
     * Recharge les données et met à jour l'affichage.
     */
    public void refreshLignes() {
        List<LigneCommande> lignes = actions.chargerLignes();
        lignesList.clear();
        lignesList.addAll(lignes);
        updateTotal();
    }

    private void updateTotal() {
        double total = 0;
        for (LigneCommande lc : lignesList) {
            total = total + lc.getSousTotal();
        }
        totalLabel.setText(FormatUtils.formatTotal(total));
    }

    private void handleAddLigne() {
        LigneCommandeEditDialog dialog = new LigneCommandeEditDialog(medicaments, null, commande);
        Optional<LigneCommande> result = dialog.showAndWait();

        if (result.isPresent()) {
            if (actions.creerLigne(result.get())) {
                refreshLignes();
            }
        }
    }

    private void handleEditLigne() {
        LigneCommande selected = lignesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtils.showWarning("Sélection requise", "Veuillez sélectionner une ligne à modifier.");
            return;
        }

        LigneCommandeEditDialog dialog = new LigneCommandeEditDialog(medicaments, selected, commande);
        Optional<LigneCommande> result = dialog.showAndWait();

        if (result.isPresent()) {
            if (actions.modifierLigne(result.get())) {
                refreshLignes();
            }
        }
    }

    private void handleDeleteLigne() {
        LigneCommande selected = lignesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtils.showWarning("Sélection requise", "Veuillez sélectionner une ligne à supprimer.");
            return;
        }
        boolean confirm = AlertUtils.showConfirm(
                "Supprimer cette ligne?",
                "Voulez-vous supprimer " + selected.getMedicament().getNomCommercial() + "?"
        );
        if (confirm) {
            if (actions.supprimerLigne(selected.getId())) {
                refreshLignes();
            }
        }
    }

    private void handleAjouterProduitsEnAlerte() {
        List<LigneCommande> lignesExistantes = new java.util.ArrayList<LigneCommande>(lignesList);
        int ajoutees = actions.ajouterProduitsEnAlerte(lignesExistantes);

        if (ajoutees >= 0) {
            refreshLignes();
            if (ajoutees == 0) {
                AlertUtils.showSuccess("Aucun produit en alerte de stock bas à ajouter.");
            } else {
                AlertUtils.showSuccess(ajoutees + " produit(s) en alerte ajouté(s) à la commande.");
            }
        }
    }
}
