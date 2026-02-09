package com.pharmacie.view.dialogs;

import com.pharmacie.model.Commande;
import com.pharmacie.model.LigneCommande;
import com.pharmacie.model.Medicament;
import com.pharmacie.util.ValidationUtils;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.util.Callback;
import javafx.geometry.Insets;

import java.util.List;

/**
 * Dialog pour ajouter ou modifier une ligne de commande.
 */
public class LigneCommandeEditDialog extends Dialog<LigneCommande> {

    private static final String APP_CSS = "/css/dashboard.css";

    private ComboBox<Medicament> medicamentCombo;
    private Spinner<Integer> quantiteSpinner;
    private TextField prixField;
    private LigneCommande ligne;
    private Commande commande;

    public LigneCommandeEditDialog(List<Medicament> medicaments, LigneCommande ligne, Commande commande) {
        this.ligne = ligne;
        this.commande = commande;

        setTitle(ligne == null ? "Ajouter une ligne" : "Modifier la ligne");
        setHeaderText(ligne == null ? "Nouvelle ligne de commande" : "Modification");

        try {
            getDialogPane().getStylesheets().add(LigneCommandeEditDialog.class.getResource(APP_CSS).toExternalForm());
        } catch (Exception e) {
            // Ignore
        }

        ButtonType saveButtonType = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(20));

        // Medicament combo
        medicamentCombo = new ComboBox<Medicament>();
        medicamentCombo.setPrefWidth(300);
        medicamentCombo.setPromptText("Sélectionner un médicament");
        medicamentCombo.setItems(FXCollections.observableArrayList(medicaments));
        medicamentCombo.setCellFactory(new Callback<javafx.scene.control.ListView<Medicament>, ListCell<Medicament>>() {
            @Override
            public ListCell<Medicament> call(javafx.scene.control.ListView<Medicament> param) {
                return new ListCell<Medicament>() {
                    @Override
                    protected void updateItem(Medicament item, boolean empty) {
                        super.updateItem(item, empty);
                        setText(empty || item == null ? null : item.getNomCommercial() + " - " + item.getDosage());
                    }
                };
            }
        });
        medicamentCombo.setButtonCell(new ListCell<Medicament>() {
            @Override
            protected void updateItem(Medicament item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getNomCommercial() + " - " + item.getDosage());
            }
        });

        // Quantity spinner
        quantiteSpinner = new Spinner<Integer>(1, 10000, 1);
        quantiteSpinner.setEditable(true);
        quantiteSpinner.setPrefWidth(120);
        quantiteSpinner.getEditor().setTextFormatter(new javafx.scene.control.TextFormatter<String>(new java.util.function.UnaryOperator<javafx.scene.control.TextFormatter.Change>() {
            @Override
            public javafx.scene.control.TextFormatter.Change apply(javafx.scene.control.TextFormatter.Change change) {
                if (change.getText().matches("[0-9]*")) {
                    return change;
                }
                return null;
            }
        }));

        // Prix field
        prixField = new TextField();
        prixField.setPromptText("Ex: 5.50");
        prixField.setPrefWidth(120);

        // Fill fields if editing
        if (ligne != null) {
            for (Medicament m : medicamentCombo.getItems()) {
                if (m.getId().equals(ligne.getMedicament().getId())) {
                    medicamentCombo.setValue(m);
                    break;
                }
            }
            quantiteSpinner.getValueFactory().setValue(ligne.getQuantite());
            prixField.setText(String.format("%.2f", ligne.getPrixAchat()));
        }

        grid.add(new Label("Médicament *"), 0, 0);
        grid.add(medicamentCombo, 1, 0);
        grid.add(new Label("Quantité *"), 0, 1);
        grid.add(quantiteSpinner, 1, 1);
        grid.add(new Label("Prix d'achat (€) *"), 0, 2);
        grid.add(prixField, 1, 2);

        getDialogPane().setContent(grid);

        // Validation
        Button saveButton = (Button) getDialogPane().lookupButton(saveButtonType);
        saveButton.setDisable(true);

        medicamentCombo.valueProperty().addListener(new ChangeListener<Medicament>() {
            @Override
            public void changed(ObservableValue<? extends Medicament> obs, Medicament old, Medicament newVal) {
                validerFormulaire(saveButton);
            }
        });
        medicamentCombo.valueProperty().addListener(new ChangeListener<Medicament>() {
            @Override
            public void changed(ObservableValue<? extends Medicament> obs, Medicament old, Medicament newVal) {
                if (newVal != null && prixField.getText().isEmpty()) {
                    prixField.setText(String.format("%.2f", newVal.getPrixPublic()));
                }
            }
        });
        prixField.textProperty().addListener(new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> obs, String old, String newVal) {
                validerFormulaire(saveButton);
            }
        });

        validerFormulaire(saveButton);

        setResultConverter(new Callback<ButtonType, LigneCommande>() {
            @Override
            public LigneCommande call(ButtonType dialogButton) {
                if (dialogButton == saveButtonType) {
                    return creerLigneCommande();
                }
                return null;
            }
        });

        javafx.application.Platform.runLater(new Runnable() {
            @Override
            public void run() {
                medicamentCombo.requestFocus();
            }
        });
    }

    private void validerFormulaire(Button saveButton) {
        boolean valid = medicamentCombo.getValue() != null && ValidationUtils.estPrixValide(prixField.getText());
        saveButton.setDisable(!valid);
    }

    private LigneCommande creerLigneCommande() {
        LigneCommande lc = new LigneCommande();
        if (ligne != null) {
            lc.setId(ligne.getId());
        }
        lc.setCommande(commande);
        lc.setMedicament(medicamentCombo.getValue());
        lc.setQuantite(quantiteSpinner.getValue());
        lc.setPrixAchat(ValidationUtils.extrairePrix(prixField.getText()));
        return lc;
    }
}
