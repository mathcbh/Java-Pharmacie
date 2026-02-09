package com.pharmacie.view.dialogs;

import com.pharmacie.model.Medicament;
import com.pharmacie.util.ValidationUtils;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.geometry.Insets;
import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.util.Callback;

/**
 * Dialog pour ajouter ou modifier un médicament.
 */
public class MedicamentDialog extends Dialog<Medicament> {

    private static final String APP_CSS = "/css/dashboard.css";

    private TextField nomField;
    private TextField principeField;
    private ComboBox<String> formeCombo;
    private TextField dosageField;
    private TextField prixField;
    private CheckBox ordonnanceCheck;

    private Medicament medicament;

    public MedicamentDialog(Medicament medicament) {
        this.medicament = medicament;

        setTitle(medicament == null ? "Ajouter un médicament" : "Modifier le médicament");
        setHeaderText(medicament == null ? "Nouveau médicament" : "Modification de " + medicament.getNomCommercial());

        try {
            getDialogPane().getStylesheets().add(MedicamentDialog.class.getResource(APP_CSS).toExternalForm());
        } catch (Exception e) {
            // Ignore
        }

        final ButtonType saveButtonType = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(20));

        nomField = new TextField();
        nomField.setPromptText("Ex: Doliprane");
        nomField.setPrefWidth(250);

        principeField = new TextField();
        principeField.setPromptText("Ex: Paracétamol");

        formeCombo = new ComboBox<String>();
        formeCombo.setEditable(true);
        formeCombo.setPromptText("Sélectionner ou saisir...");
        formeCombo.setPrefWidth(250);
        formeCombo.getItems().addAll(
            "Comprimé", "Comprimé effervescent", "Comprimé enrobé",
            "Gélule", "Sirop", "Solution buvable", "Suspension buvable",
            "Poudre", "Granulés", "Sachet",
            "Crème", "Pommade", "Gel", "Lotion",
            "Collyre", "Solution ophtalmique",
            "Suppositoire", "Ovule",
            "Solution injectable", "Ampoule",
            "Spray nasal", "Spray buccal",
            "Inhalateur", "Patch transdermique"
        );

        dosageField = new TextField();
        dosageField.setPromptText("Ex: 500mg, 100ml...");

        prixField = new TextField();
        prixField.setPromptText("Ex: 3.50");

        ordonnanceCheck = new CheckBox("Nécessite une ordonnance");

        // Fill fields if editing
        if (medicament != null) {
            nomField.setText(medicament.getNomCommercial());
            principeField.setText(medicament.getPrincipeActif());
            formeCombo.setValue(medicament.getFormeGalenique());
            dosageField.setText(medicament.getDosage());
            prixField.setText(String.format("%.2f", medicament.getPrixPublic()));
            ordonnanceCheck.setSelected(medicament.isNecessiteOrdonnance());
        }

        grid.add(new Label("Nom commercial *"), 0, 0);
        grid.add(nomField, 1, 0);
        grid.add(new Label("Principe actif *"), 0, 1);
        grid.add(principeField, 1, 1);
        grid.add(new Label("Forme galénique *"), 0, 2);
        grid.add(formeCombo, 1, 2);
        grid.add(new Label("Dosage *"), 0, 3);
        grid.add(dosageField, 1, 3);
        grid.add(new Label("Prix public (€) *"), 0, 4);
        grid.add(prixField, 1, 4);
        grid.add(ordonnanceCheck, 1, 5);

        getDialogPane().setContent(grid);

        // Validation
        final Button saveButton = (Button) getDialogPane().lookupButton(saveButtonType);
        saveButton.setDisable(true);

        // Enable button only when all required fields are filled
        ChangeListener<String> validationListener = new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> obs, String old, String newVal) {
                validerFormulaire(saveButton);
            }
        };

        nomField.textProperty().addListener(validationListener);
        principeField.textProperty().addListener(validationListener);
        formeCombo.getEditor().textProperty().addListener(validationListener);
        dosageField.textProperty().addListener(validationListener);
        prixField.textProperty().addListener(validationListener);

        // Initial validation
        validerFormulaire(saveButton);

        setResultConverter(new Callback<ButtonType, Medicament>() {
            @Override
            public Medicament call(ButtonType dialogButton) {
                if (dialogButton == saveButtonType) {
                    return creerMedicament();
                }
                return null;
            }
        });

        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                nomField.requestFocus();
            }
        });
    }

    private void validerFormulaire(Button saveButton) {
        boolean valid = !nomField.getText().trim().isEmpty()
            && !principeField.getText().trim().isEmpty()
            && !(formeCombo.getEditor().getText() == null || formeCombo.getEditor().getText().trim().isEmpty())
            && !dosageField.getText().trim().isEmpty()
            && ValidationUtils.estPrixValide(prixField.getText());

        saveButton.setDisable(!valid);
    }

    private Medicament creerMedicament() {
        Medicament m = new Medicament();
        if (medicament != null) {
            m.setId(medicament.getId());
        }
        m.setNomCommercial(nomField.getText().trim());
        m.setPrincipeActif(principeField.getText().trim());
        m.setFormeGalenique(formeCombo.getEditor().getText().trim());
        m.setDosage(dosageField.getText().trim());
        m.setPrixPublic(ValidationUtils.extrairePrix(prixField.getText()));
        m.setNecessiteOrdonnance(ordonnanceCheck.isSelected());
        return m;
    }
}
