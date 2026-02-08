package com.pharmacie.view.dialogs;

import com.pharmacie.exception.DroitsInsuffisantsException;
import com.pharmacie.model.Commande;
import com.pharmacie.model.LigneCommande;
import com.pharmacie.model.Medicament;
import com.pharmacie.model.StatutCommande;
import com.pharmacie.model.Stock;
import com.pharmacie.util.AlertUtils;
import com.pharmacie.util.DateFormatConstants;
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

import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Optional;

/**
 * Dialog pour afficher et gérer les lignes d'une commande.
 * Utilise LignesCommandeActions pour découpler la vue des services.
 */
public class LignesCommandeDialog extends Dialog<Void> {

    private static final String APP_CSS = "/css/dashboard.css";

    private LignesCommandeActions actions;
    private List<Medicament> medicaments;

    private Commande commande;
    private TableView<LigneCommande> lignesTable;
    private ObservableList<LigneCommande> lignesList;
    private Label totalLabel;

    public LignesCommandeDialog(Commande commande, List<Medicament> medicaments, LignesCommandeActions actions) {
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
                addLigne();
            }
        });

        Button editBtn = new Button("Modifier");
        editBtn.setGraphic(Icons.edit());
        editBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                editLigne();
            }
        });

        Button deleteBtn = new Button("Supprimer");
        deleteBtn.setGraphic(Icons.delete());
        deleteBtn.getStyleClass().add("btn-danger");
        deleteBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                deleteLigne();
            }
        });

        Button alertBtn = new Button("Produits en alerte");
        alertBtn.setGraphic(Icons.warning());
        alertBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                ajouterProduitsEnAlerte();
            }
        });

        // Disable buttons if order is not EN_COURS
        boolean isEditable = StatutCommande.EN_COURS.name().equals(commande.getStatut());
        addBtn.setDisable(!isEditable);
        editBtn.setDisable(!isEditable);
        deleteBtn.setDisable(!isEditable);
        alertBtn.setDisable(!isEditable);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        totalLabel = new Label("Total: 0.00 €");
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
                return new SimpleStringProperty(String.format("%.2f €", cellData.getValue().getPrixAchat()));
            }
        });
        prixCol.setPrefWidth(100);

        TableColumn<LigneCommande, String> sousTotalCol = new TableColumn<LigneCommande, String>("Sous-total");
        sousTotalCol.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<LigneCommande, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<LigneCommande, String> cellData) {
                LigneCommande lc = cellData.getValue();
                double sousTotal = lc.getQuantite() * lc.getPrixAchat();
                return new SimpleStringProperty(String.format("%.2f €", sousTotal));
            }
        });
        sousTotalCol.setPrefWidth(100);

        lignesTable.getColumns().add(medicamentCol);
        lignesTable.getColumns().add(dosageCol);
        lignesTable.getColumns().add(quantiteCol);
        lignesTable.getColumns().add(prixCol);
        lignesTable.getColumns().add(sousTotalCol);
        lignesTable.setItems(lignesList);

        if (!isEditable) {
            Label warningLabel = new Label("Cette commande n'est plus modifiable (statut: " + commande.getStatut() + ")");
            warningLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-style: italic;");
            content.getChildren().add(warningLabel);
        }

        content.getChildren().addAll(infoBox, toolbar, lignesTable);
        getDialogPane().setContent(content);

        loadLignes();
    }

    private void ajouterProduitsEnAlerte() {
        try {
            List<Stock> stocksBas = actions.listerStocksBas();

            if (stocksBas.isEmpty()) {
                AlertUtils.showSuccess("Aucun produit en alerte de stock bas.");
                return;
            }

            int ajoutees = 0;
            for (Stock stock : stocksBas) {
                Medicament medicament = stock.getMedicament();

                // Vérifier si le médicament est déjà dans les lignes
                boolean dejaPresent = false;
                for (LigneCommande lc : lignesList) {
                    if (lc.getMedicament().getId().equals(medicament.getId())) {
                        dejaPresent = true;
                        break;
                    }
                }

                if (!dejaPresent) {
                    int quantiteManquante = stock.getSeuilMinimum() - stock.getQuantite();
                    if (quantiteManquante <= 0) {
                        quantiteManquante = stock.getSeuilMinimum();
                    }

                    LigneCommande ligne = new LigneCommande();
                    ligne.setCommande(commande);
                    ligne.setMedicament(medicament);
                    ligne.setQuantite(quantiteManquante);
                    ligne.setPrixAchat(medicament.getPrixPublic() * 0.7);

                    actions.creerLigne(ligne);
                    ajoutees++;
                }
            }

            loadLignes();
            AlertUtils.showSuccess(ajoutees + " produit(s) en alerte ajouté(s) à la commande.");

        } catch (DroitsInsuffisantsException e) {
            AlertUtils.showWarning("Droits insuffisants", e.getMessage());
        } catch (SQLException e) {
            AlertUtils.showError("Erreur", "Impossible d'ajouter les produits en alerte: " + e.getMessage());
        }
    }

    private void loadLignes() {
        try {
            List<LigneCommande> lignes = actions.chargerLignes();
            lignesList.clear();
            lignesList.addAll(lignes);
            updateTotal();
        } catch (SQLException e) {
            AlertUtils.showError("Erreur", "Impossible de charger les lignes: " + e.getMessage());
        }
    }

    private void updateTotal() {
        double total = 0;
        for (LigneCommande lc : lignesList) {
            total = total + (lc.getQuantite() * lc.getPrixAchat());
        }
        totalLabel.setText(String.format("Total: %.2f €", total));
    }

    private void addLigne() {
        LigneCommandeEditDialog dialog = new LigneCommandeEditDialog(medicaments, null, commande);
        Optional<LigneCommande> result = dialog.showAndWait();

        if (result.isPresent()) {
            try {
                if (actions.creerLigne(result.get())) {
                    loadLignes();
                }
            } catch (DroitsInsuffisantsException e) {
                AlertUtils.showWarning("Droits insuffisants", e.getMessage());
            } catch (SQLException e) {
                AlertUtils.showError("Erreur", "Impossible d'ajouter la ligne: " + e.getMessage());
            }
        }
    }

    private void editLigne() {
        LigneCommande selected = lignesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtils.showWarning("Sélection requise", "Veuillez sélectionner une ligne à modifier.");
            return;
        }

        LigneCommandeEditDialog dialog = new LigneCommandeEditDialog(medicaments, selected, commande);
        Optional<LigneCommande> result = dialog.showAndWait();

        if (result.isPresent()) {
            try {
                if (actions.modifierLigne(result.get())) {
                    loadLignes();
                }
            } catch (DroitsInsuffisantsException e) {
                AlertUtils.showWarning("Droits insuffisants", e.getMessage());
            } catch (SQLException e) {
                AlertUtils.showError("Erreur", "Impossible de modifier la ligne: " + e.getMessage());
            }
        }
    }

    private void deleteLigne() {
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
            try {
                if (actions.supprimerLigne(selected.getId())) {
                    loadLignes();
                }
            } catch (DroitsInsuffisantsException e) {
                AlertUtils.showWarning("Droits insuffisants", e.getMessage());
            } catch (SQLException e) {
                AlertUtils.showError("Erreur", "Impossible de supprimer la ligne: " + e.getMessage());
            }
        }
    }
}
