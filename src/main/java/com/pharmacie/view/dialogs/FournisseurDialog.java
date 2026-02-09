package com.pharmacie.view.dialogs;

import com.pharmacie.model.Fournisseur;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.util.Callback;

/**
 * Dialog pour ajouter ou modifier un fournisseur.
 */
public class FournisseurDialog extends Dialog<Fournisseur> {

    private static final String APP_CSS = "/css/dashboard.css";

    private TextField nomField;
    private TextField contactField;
    private TextField adresseField;

    private Fournisseur fournisseur;

    public FournisseurDialog(Fournisseur fournisseur) {
        this.fournisseur = fournisseur;

        setTitle(fournisseur == null ? "Ajouter un fournisseur" : "Modifier le fournisseur");
        setHeaderText(fournisseur == null ? "Nouveau fournisseur" : "Modification de " + fournisseur.getNom());

        try {
            getDialogPane().getStylesheets().add(FournisseurDialog.class.getResource(APP_CSS).toExternalForm());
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
        nomField.setPromptText("Nom du fournisseur");
        nomField.setPrefWidth(300);

        contactField = new TextField();
        contactField.setPromptText("Téléphone, email...");

        adresseField = new TextField();
        adresseField.setPromptText("Adresse postale");

        // Fill fields if editing
        if (fournisseur != null) {
            nomField.setText(fournisseur.getNom());
            contactField.setText(fournisseur.getContact());
            adresseField.setText(fournisseur.getAdresse());
        }

        grid.add(new Label("Nom *"), 0, 0);
        grid.add(nomField, 1, 0);
        grid.add(new Label("Contact *"), 0, 1);
        grid.add(contactField, 1, 1);
        grid.add(new Label("Adresse *"), 0, 2);
        grid.add(adresseField, 1, 2);

        getDialogPane().setContent(grid);

        // Validation
        final Button saveButton = (Button) getDialogPane().lookupButton(saveButtonType);
        saveButton.setDisable(true);

        ChangeListener<String> validationListener = new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> obs, String old, String newVal) {
                validerFormulaire(saveButton);
            }
        };

        nomField.textProperty().addListener(validationListener);
        contactField.textProperty().addListener(validationListener);
        adresseField.textProperty().addListener(validationListener);

        validerFormulaire(saveButton);

        setResultConverter(new Callback<ButtonType, Fournisseur>() {
            @Override
            public Fournisseur call(ButtonType dialogButton) {
                if (dialogButton == saveButtonType) {
                    return creerFournisseur();
                }
                return null;
            }
        });

        javafx.application.Platform.runLater(new Runnable() {
            @Override
            public void run() {
                nomField.requestFocus();
            }
        });
    }

    private void validerFormulaire(Button saveButton) {
        boolean valid = !nomField.getText().trim().isEmpty()
            && !contactField.getText().trim().isEmpty()
            && !adresseField.getText().trim().isEmpty();

        saveButton.setDisable(!valid);
    }

    private Fournisseur creerFournisseur() {
        Fournisseur f = new Fournisseur();
        if (fournisseur != null) {
            f.setId(fournisseur.getId());
        }
        f.setNom(nomField.getText().trim());
        f.setContact(contactField.getText().trim());
        f.setAdresse(adresseField.getText().trim());
        return f;
    }
}
