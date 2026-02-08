package com.pharmacie.view.dialogs;

import com.pharmacie.model.Pharmacien;
import com.pharmacie.model.Preparateur;
import com.pharmacie.model.Role;
import com.pharmacie.model.Utilisateur;
import com.pharmacie.util.PasswordUtils;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.util.Callback;

/**
 * Dialog pour ajouter ou modifier un utilisateur.
 */
public class UtilisateurDialog extends Dialog<Utilisateur> {

    private static final String APP_CSS = "/css/dashboard.css";

    private TextField loginField;
    private PasswordField passwordField;
    private TextField nomField;
    private TextField prenomField;
    private ComboBox<String> roleCombo;

    private Utilisateur utilisateur;

    public UtilisateurDialog(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;

        setTitle(utilisateur == null ? "Ajouter un utilisateur" : "Modifier l'utilisateur");
        setHeaderText(utilisateur == null ? "Nouvel utilisateur" : "Modification de " + utilisateur.getLogin());

        try {
            getDialogPane().getStylesheets().add(UtilisateurDialog.class.getResource(APP_CSS).toExternalForm());
        } catch (Exception e) {
            // Ignore
        }

        final ButtonType saveButtonType = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(20));

        loginField = new TextField();
        loginField.setPromptText("Identifiant unique");
        loginField.setPrefWidth(250);

        passwordField = new PasswordField();
        passwordField.setPromptText(utilisateur == null ? "Mot de passe" : "Laisser vide pour garder l'actuel");

        nomField = new TextField();
        nomField.setPromptText("Nom de famille");

        prenomField = new TextField();
        prenomField.setPromptText("Prénom");

        roleCombo = new ComboBox<String>();
        roleCombo.getItems().addAll(Role.PHARMACIEN.name(), Role.PREPARATEUR.name());
        roleCombo.setValue(Role.PREPARATEUR.name());

        // Fill fields if editing
        if (utilisateur != null) {
            loginField.setText(utilisateur.getLogin());
            nomField.setText(utilisateur.getNom());
            prenomField.setText(utilisateur.getPrenom());
            roleCombo.setValue(utilisateur.getRole());
        }

        grid.add(new Label("Login *"), 0, 0);
        grid.add(loginField, 1, 0);
        grid.add(new Label("Mot de passe" + (utilisateur == null ? " *" : "")), 0, 1);
        grid.add(passwordField, 1, 1);
        grid.add(new Label("Prénom *"), 0, 2);
        grid.add(prenomField, 1, 2);
        grid.add(new Label("Nom *"), 0, 3);
        grid.add(nomField, 1, 3);
        grid.add(new Label("Rôle *"), 0, 4);
        grid.add(roleCombo, 1, 4);

        getDialogPane().setContent(grid);

        // Validation
        final Button saveButton = (Button) getDialogPane().lookupButton(saveButtonType);
        saveButton.setDisable(true);

        loginField.textProperty().addListener(new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> obs, String old, String newVal) {
                validateForm(saveButton);
            }
        });
        passwordField.textProperty().addListener(new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> obs, String old, String newVal) {
                validateForm(saveButton);
            }
        });
        nomField.textProperty().addListener(new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> obs, String old, String newVal) {
                validateForm(saveButton);
            }
        });
        prenomField.textProperty().addListener(new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> obs, String old, String newVal) {
                validateForm(saveButton);
            }
        });

        validateForm(saveButton);

        setResultConverter(new Callback<ButtonType, Utilisateur>() {
            @Override
            public Utilisateur call(ButtonType dialogButton) {
                if (dialogButton == saveButtonType) {
                    return createUtilisateur();
                }
                return null;
            }
        });
    }

    private void validateForm(Button saveButton) {
        boolean valid = !loginField.getText().trim().isEmpty()
            && !nomField.getText().trim().isEmpty()
            && !prenomField.getText().trim().isEmpty();

        // Password required only for new users
        if (utilisateur == null) {
            valid = valid && !passwordField.getText().isEmpty();
        }

        saveButton.setDisable(!valid);
    }

    private Utilisateur createUtilisateur() {
        String role = roleCombo.getValue();
        Utilisateur u;

        if (Role.PHARMACIEN.name().equals(role)) {
            u = new Pharmacien();
        } else {
            u = new Preparateur();
        }

        if (utilisateur != null) {
            u.setId(utilisateur.getId());
            // Keep existing password if not changed
            if (passwordField.getText().isEmpty()) {
                u.setPasswordHash(utilisateur.getPasswordHash());
            } else {
                u.setPasswordHash(PasswordUtils.hashPassword(passwordField.getText()));
            }
        } else {
            u.setPasswordHash(PasswordUtils.hashPassword(passwordField.getText()));
        }

        u.setLogin(loginField.getText().trim());
        u.setNom(nomField.getText().trim());
        u.setPrenom(prenomField.getText().trim());
        u.setRole(role);

        return u;
    }
}
