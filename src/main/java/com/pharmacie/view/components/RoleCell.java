package com.pharmacie.view.components;

import com.pharmacie.model.Role;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.util.Callback;

/**
 * Cellule de tableau pour afficher le rôle d'un utilisateur avec coloration.
 * PHARMACIEN = indigo, PREPARATEUR = vert.
 *
 * @param <S> le type de la ligne du tableau (ex: Utilisateur)
 */
public class RoleCell<S> extends TableCell<S, String> {

    /**
     * Retourne une CellFactory prête à l'emploi pour les colonnes de rôle.
     */
    public static <S> Callback<TableColumn<S, String>, TableCell<S, String>> factory() {
        return new Callback<TableColumn<S, String>, TableCell<S, String>>() {
            @Override
            public TableCell<S, String> call(TableColumn<S, String> col) {
                return new RoleCell<S>();
            }
        };
    }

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
