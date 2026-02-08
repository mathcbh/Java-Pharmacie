package com.pharmacie.view.dialogs;

import javafx.scene.control.TextInputDialog;

import java.util.Optional;

/**
 * Dialog pour réinitialiser le mot de passe d'un utilisateur.
 */
public class PasswordResetDialog {

    private final TextInputDialog dialog;

    /**
     * @param login le login de l'utilisateur concerné
     */
    public PasswordResetDialog(String login) {
        dialog = new TextInputDialog();
        dialog.setTitle("Réinitialiser le mot de passe");
        dialog.setHeaderText("Nouveau mot de passe pour " + login);
        dialog.setContentText("Mot de passe:");
    }

    /**
     * Affiche le dialog et attend le résultat.
     *
     * @return le nouveau mot de passe saisi, ou vide si annulé
     */
    public Optional<String> showAndWait() {
        return dialog.showAndWait();
    }
}
