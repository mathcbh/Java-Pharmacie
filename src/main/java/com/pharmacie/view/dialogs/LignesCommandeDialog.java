package com.pharmacie.view.dialogs;

import com.pharmacie.controller.LignesCommandeActions;
import com.pharmacie.model.Commande;
import com.pharmacie.model.LigneCommande;
import com.pharmacie.model.Medicament;
import com.pharmacie.model.StatutCommande;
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

        setTitle("Commande N\u00B0" + commande.getId());
        setHeaderText(null);

        try {
            getDialogPane().getStylesheets().add(LignesCommandeDialog.class.getResource(APP_CSS).toExternalForm());
        } catch (Exception e) {
            // Ignore
        }

        getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        getDialogPane().setPrefWidth(780);
        getDialogPane().setPrefHeight(600);

        VBox content = new VBox(12);
        content.setPadding(new Insets(4, 0, 0, 0));

        // En-tête compact : infos commande sur une ligne horizontale
        HBox infoBar = new HBox(16);
        infoBar.setAlignment(Pos.CENTER_LEFT);
        infoBar.setPadding(new Insets(12, 16, 12, 16));
        infoBar.getStyleClass().add("commande-info-bar");

        SimpleDateFormat sdf = new SimpleDateFormat(DateFormatConstants.FORMAT_DATE_HEURE_IU);

        Label fournisseurLabel = new Label(commande.getFournisseur().getNom());
        fournisseurLabel.getStyleClass().add("commande-fournisseur");

        Label separateur1 = new Label("\u00B7");
        separateur1.getStyleClass().add("commande-separator");

        Label dateLabel = new Label(sdf.format(commande.getDateCommande()));
        dateLabel.getStyleClass().add("commande-date");

        Label separateur2 = new Label("\u00B7");
        separateur2.getStyleClass().add("commande-separator");

        Label statutLabel = new Label(commande.getStatut());
        statutLabel.getStyleClass().add("commande-statut-badge");
        statutLabel.getStyleClass().add(getStatutStyleClass(commande.getStatut()));

        Region infoSpacer = new Region();
        HBox.setHgrow(infoSpacer, Priority.ALWAYS);

        totalLabel = new Label(FormatUtils.formaterTotal(0));
        totalLabel.getStyleClass().add("commande-total");

        infoBar.getChildren().addAll(fournisseurLabel, separateur1, dateLabel, separateur2, statutLabel, infoSpacer, totalLabel);

        // Barre d'avertissement si non modifiable
        if (!editable) {
            Label warningLabel = new Label("  Cette commande n'est plus modifiable (statut: " + commande.getStatut() + ")");
            warningLabel.setGraphic(Icons.avecCouleur(Icons.info(), "#EF4444"));
            warningLabel.getStyleClass().add("commande-warning");
            warningLabel.setMaxWidth(Double.MAX_VALUE);
            content.getChildren().add(warningLabel);
        }

        // Toolbar compact
        HBox toolbar = new HBox(8);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        Button addBtn = new Button("Ajouter");
        addBtn.setGraphic(Icons.ajouter());
        addBtn.getStyleClass().addAll("btn-primary", "btn-compact");
        addBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                handleAjouterLigne();
            }
        });

        Button editBtn = new Button("Modifier");
        editBtn.setGraphic(Icons.modifier());
        editBtn.getStyleClass().add("btn-compact");
        editBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                handleModifierLigne();
            }
        });

        Button deleteBtn = new Button("Supprimer");
        deleteBtn.setGraphic(Icons.supprimer());
        deleteBtn.getStyleClass().addAll("btn-danger", "btn-compact");
        deleteBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                handleSupprimerLigne();
            }
        });

        Button alertBtn = new Button("Produits en alerte");
        alertBtn.setGraphic(Icons.avertissement());
        alertBtn.getStyleClass().add("btn-compact");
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

        toolbar.getChildren().addAll(addBtn, editBtn, deleteBtn, alertBtn);

        // Table — occupe tout l'espace restant
        lignesTable = new TableView<LigneCommande>();
        TableViewHelper.configurerSansReordonnancement(lignesTable);
        lignesTable.setFixedCellSize(56);
        lignesTable.setPlaceholder(new Label("Aucune ligne de commande"));
        VBox.setVgrow(lignesTable, Priority.ALWAYS);

        TableColumn<LigneCommande, String> medicamentCol = new TableColumn<LigneCommande, String>("M\u00E9dicament");
        medicamentCol.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<LigneCommande, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<LigneCommande, String> cellData) {
                return new SimpleStringProperty(cellData.getValue().getMedicament().getNomCommercial());
            }
        });
        medicamentCol.setPrefWidth(220);

        TableColumn<LigneCommande, String> dosageCol = new TableColumn<LigneCommande, String>("Dosage");
        dosageCol.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<LigneCommande, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<LigneCommande, String> cellData) {
                return new SimpleStringProperty(cellData.getValue().getMedicament().getDosage());
            }
        });
        dosageCol.setPrefWidth(110);

        TableColumn<LigneCommande, Integer> quantiteCol = new TableColumn<LigneCommande, Integer>("Qté");
        quantiteCol.setCellValueFactory(new PropertyValueFactory<LigneCommande, Integer>("quantite"));
        quantiteCol.setPrefWidth(60);

        TableColumn<LigneCommande, String> prixCol = new TableColumn<LigneCommande, String>("Prix Achat");
        prixCol.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<LigneCommande, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<LigneCommande, String> cellData) {
                return new SimpleStringProperty(FormatUtils.formaterMonnaie(cellData.getValue().getPrixAchat()));
            }
        });
        prixCol.setPrefWidth(110);

        TableColumn<LigneCommande, String> sousTotalCol = new TableColumn<LigneCommande, String>("Sous-total");
        sousTotalCol.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<LigneCommande, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<LigneCommande, String> cellData) {
                return new SimpleStringProperty(FormatUtils.formaterMonnaie(cellData.getValue().getSousTotal()));
            }
        });
        sousTotalCol.setPrefWidth(110);

        lignesTable.getColumns().add(medicamentCol);
        lignesTable.getColumns().add(dosageCol);
        lignesTable.getColumns().add(quantiteCol);
        lignesTable.getColumns().add(prixCol);
        lignesTable.getColumns().add(sousTotalCol);
        lignesTable.setItems(lignesList);

        content.getChildren().addAll(infoBar, toolbar, lignesTable);
        getDialogPane().setContent(content);

        rafraichirLignes();
    }

    /**
     * Retourne la classe CSS du badge de statut selon la valeur du statut.
     */
    private String getStatutStyleClass(String statut) {
        if (StatutCommande.RECUE.name().equals(statut)) {
            return "commande-statut-recue";
        } else if (StatutCommande.ANNULEE.name().equals(statut)) {
            return "commande-statut-annulee";
        }
        return "commande-statut-en-cours";
    }

    /**
     * Recharge les données et met à jour l'affichage.
     */
    public void rafraichirLignes() {
        List<LigneCommande> lignes = actions.chargerLignes();
        lignesList.clear();
        lignesList.addAll(lignes);
        mettreAJourTotal();
    }

    private void mettreAJourTotal() {
        double total = 0;
        for (LigneCommande lc : lignesList) {
            total = total + lc.getSousTotal();
        }
        totalLabel.setText(FormatUtils.formaterTotal(total));
    }

    private void handleAjouterLigne() {
        LigneCommandeEditDialog dialog = new LigneCommandeEditDialog(medicaments, null, commande);
        Optional<LigneCommande> result = dialog.showAndWait();

        if (result.isPresent()) {
            if (actions.creerLigne(result.get())) {
                rafraichirLignes();
            }
        }
    }

    private void handleModifierLigne() {
        LigneCommande selected = lignesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtils.afficherAvertissement("Sélection requise", "Veuillez sélectionner une ligne à modifier.");
            return;
        }

        LigneCommandeEditDialog dialog = new LigneCommandeEditDialog(medicaments, selected, commande);
        Optional<LigneCommande> result = dialog.showAndWait();

        if (result.isPresent()) {
            if (actions.modifierLigne(result.get())) {
                rafraichirLignes();
            }
        }
    }

    private void handleSupprimerLigne() {
        LigneCommande selected = lignesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtils.afficherAvertissement("Sélection requise", "Veuillez sélectionner une ligne à supprimer.");
            return;
        }
        boolean confirm = AlertUtils.confirmer(
                "Supprimer cette ligne?",
                "Voulez-vous supprimer " + selected.getMedicament().getNomCommercial() + "?"
        );
        if (confirm) {
            if (actions.supprimerLigne(selected.getId())) {
                rafraichirLignes();
            }
        }
    }

    private void handleAjouterProduitsEnAlerte() {
        List<LigneCommande> lignesExistantes = new java.util.ArrayList<LigneCommande>(lignesList);
        int ajoutees = actions.ajouterProduitsEnAlerte(lignesExistantes);

        if (ajoutees >= 0) {
            rafraichirLignes();
            if (ajoutees == 0) {
                AlertUtils.afficherSucces("Aucun produit en alerte de stock bas à ajouter.");
            } else {
                AlertUtils.afficherSucces(ajoutees + " produit(s) en alerte ajouté(s) à la commande.");
            }
        }
    }
}
