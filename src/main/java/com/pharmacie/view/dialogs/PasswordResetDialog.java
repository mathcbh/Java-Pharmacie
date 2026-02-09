package com.pharmacie.view.dialogs;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.util.Callback;
import javafx.application.Platform;

/**
 * Dialog pour réinitialiser le mot de passe d'un utilisateur.
 * Utilise des PasswordField (masqués) avec confirmation et validation.
 */
public class PasswordResetDialog extends Dialog<String> {

    private static final String APP_CSS = "/css/dashboard.css";
    private static final int MIN_PASSWORD_LENGTH = 6;

    private PasswordField passwordField;
    private PasswordField confirmField;
    private Label errorLabel;

    public PasswordResetDialog(String login) {
        setTitle("Réinitialiser le mot de passe");
        setHeaderText("Nouveau mot de passe pour " + login);

        try {
            getDialogPane().getStylesheets().add(PasswordResetDialog.class.getResource(APP_CSS).toExternalForm());
        } catch (Exception e) {
            // Ignore
        }

        ButtonType saveButtonType = new ButtonType("Réinitialiser", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(12);
        grid.setPadding(new Insets(20));

        passwordField = new PasswordField();
        passwordField.setPromptText("Minimum " + MIN_PASSWORD_LENGTH + " caractères");
        passwordField.setPrefWidth(280);

        confirmField = new PasswordField();
        confirmField.setPromptText("Confirmer le mot de passe");
        confirmField.setPrefWidth(280);

        errorLabel = new Label();
        errorLabel.getStyleClass().add("field-error");
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
        errorLabel.setWrapText(true);

        grid.add(new Label("Nouveau mot de passe *"), 0, 0);
        grid.add(passwordField, 1, 0);
        grid.add(new Label("Confirmation *"), 0, 1);
        grid.add(confirmField, 1, 1);

        VBox content = new VBox(12);
        content.getChildren().addAll(grid, errorLabel);
        getDialogPane().setContent(content);

        final Button saveButton = (Button) getDialogPane().lookupButton(saveButtonType);
        saveButton.setDisable(true);

        ChangeListener<String> validationListener = new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> obs, String old, String newVal) {
                validerFormulaire(saveButton);
            }
        };

        passwordField.textProperty().addListener(validationListener);
        confirmField.textProperty().addListener(validationListener);

        setResultConverter(new Callback<ButtonType, String>() {
            @Override
            public String call(ButtonType dialogButton) {
                if (dialogButton == saveButtonType) {
                    return passwordField.getText();
                }
                return null;
            }
        });

        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                passwordField.requestFocus();
            }
        });
    }

    private void validerFormulaire(Button saveButton) {
        String password = passwordField.getText();
        String confirm = confirmField.getText();

        if (password.length() < MIN_PASSWORD_LENGTH) {
            afficherErreur("Le mot de passe doit contenir au moins " + MIN_PASSWORD_LENGTH + " caractères");
            saveButton.setDisable(true);
        } else if (!password.equals(confirm)) {
            afficherErreur("Les mots de passe ne correspondent pas");
            saveButton.setDisable(true);
        } else {
            masquerErreur();
            saveButton.setDisable(false);
        }
    }

    private void afficherErreur(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void masquerErreur() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }

}
