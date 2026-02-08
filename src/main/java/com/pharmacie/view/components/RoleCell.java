package com.pharmacie.view.components;

import com.pharmacie.model.Role;
import javafx.scene.control.TableCell;

/**
 * Cellule de tableau pour afficher le rôle d'un utilisateur avec coloration.
 * PHARMACIEN = indigo, PREPARATEUR = vert.
 *
 * @param <S> le type de la ligne du tableau (ex: Utilisateur)
 */
public class RoleCell<S> extends TableCell<S, String> {

    @Override
    protected void updateItem(String item, boolean empty) {
        super.updateItem(item, empty);
        if (empty || item == null) {
            setText(null);
            setStyle("");
        } else {
            setText(item);
            if (Role.PHARMACIEN.name().equals(item)) {
                setStyle("-fx-text-fill: #667eea; -fx-font-weight: bold;");
            } else {
                setStyle("-fx-text-fill: #27ae60;");
            }
        }
    }
}
