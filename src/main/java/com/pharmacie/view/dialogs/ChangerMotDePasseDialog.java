package com.pharmacie.view.dialogs;

import javafx.application.Platform;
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

import com.pharmacie.util.Icons;

/**
 * Dialog pour permettre à un utilisateur de changer son propre mot de passe.
 * Retourne un tableau String[] {ancienMdp, nouveauMdp} ou null si annulé.
 */
public class ChangerMotDePasseDialog extends Dialog<String[]> {

    private static final String APP_CSS = "/css/dashboard.css";
    private static final int MIN_PASSWORD_LENGTH = 6;

    private PasswordField ancienMdpField;
    private PasswordField nouveauMdpField;
    private PasswordField confirmMdpField;
    private Label errorLabel;

    public ChangerMotDePasseDialog() {
        setTitle("Changer mon mot de passe");
        setHeaderText("Modification du mot de passe");

        try {
            getDialogPane().getStylesheets().add(
                    getClass().getResource(APP_CSS).toExternalForm());
        } catch (Exception e) {
            // Ignore si la feuille de style n'est pas trouvée
        }

        // Icône dans le header
        setGraphic(Icons.avecCouleur(Icons.utilisateurs(), "#059669"));

        ButtonType validerButtonType = new ButtonType("Valider", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(validerButtonType, ButtonType.CANCEL);

        // Grille de formulaire
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(12);
        grid.setPadding(new Insets(20));

        ancienMdpField = new PasswordField();
        ancienMdpField.setPromptText("Mot de passe actuel");
        ancienMdpField.setPrefWidth(280);

        nouveauMdpField = new PasswordField();
        nouveauMdpField.setPromptText("Minimum " + MIN_PASSWORD_LENGTH + " caractères");
        nouveauMdpField.setPrefWidth(280);

        confirmMdpField = new PasswordField();
        confirmMdpField.setPromptText("Confirmer le nouveau mot de passe");
        confirmMdpField.setPrefWidth(280);

        errorLabel = new Label();
        errorLabel.getStyleClass().add("field-error");
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
        errorLabel.setWrapText(true);

        grid.add(new Label("Ancien mot de passe *"), 0, 0);
        grid.add(ancienMdpField, 1, 0);
        grid.add(new Label("Nouveau mot de passe *"), 0, 1);
        grid.add(nouveauMdpField, 1, 1);
        grid.add(new Label("Confirmation *"), 0, 2);
        grid.add(confirmMdpField, 1, 2);

        VBox content = new VBox(12);
        content.getChildren().addAll(grid, errorLabel);
        getDialogPane().setContent(content);

        // Bouton valider désactivé par défaut
        final Button validerButton = (Button) getDialogPane().lookupButton(validerButtonType);
        validerButton.setDisable(true);

        // Listener de validation sur les 3 champs
        ChangeListener<String> validationListener = new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> obs, String old, String newVal) {
                validerFormulaire(validerButton);
            }
        };

        ancienMdpField.textProperty().addListener(validationListener);
        nouveauMdpField.textProperty().addListener(validationListener);
        confirmMdpField.textProperty().addListener(validationListener);

        // Convertisseur de résultat
        final ButtonType finalValiderType = validerButtonType;
        setResultConverter(new Callback<ButtonType, String[]>() {
            @Override
            public String[] call(ButtonType dialogButton) {
                if (dialogButton == finalValiderType) {
                    return new String[]{ancienMdpField.getText(), nouveauMdpField.getText()};
                }
                return null;
            }
        });

        // Focus initial sur l'ancien mot de passe
        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                ancienMdpField.requestFocus();
            }
        });
    }

    /**
     * Valide le formulaire et active/désactive le bouton de validation.
     */
    private void validerFormulaire(Button validerButton) {
        String ancien = ancienMdpField.getText();
        String nouveau = nouveauMdpField.getText();
        String confirm = confirmMdpField.getText();

        if (ancien == null || ancien.isEmpty()) {
            afficherErreur("L'ancien mot de passe est requis");
            validerButton.setDisable(true);
        } else if (nouveau == null || nouveau.length() < MIN_PASSWORD_LENGTH) {
            afficherErreur("Le nouveau mot de passe doit contenir au moins "
                    + MIN_PASSWORD_LENGTH + " caractères");
            validerButton.setDisable(true);
        } else if (!nouveau.equals(confirm)) {
            afficherErreur("Les mots de passe ne correspondent pas");
            validerButton.setDisable(true);
        } else {
            masquerErreur();
            validerButton.setDisable(false);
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
