package com.pharmacie.view.components;

import com.pharmacie.model.StatutCommande;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.util.Callback;

/**
 * Cellule de tableau pour afficher le statut d'une commande avec coloration.
 * EN_COURS = bleu, RECUE = vert, ANNULEE = rouge.
 *
 * @param <S> le type de la ligne du tableau (ex: Commande)
 */
public class StatutCommandeCell<S> extends TableCell<S, String> {

    /**
     * Retourne une CellFactory prête à l'emploi pour les colonnes de statut commande.
     */
    public static <S> Callback<TableColumn<S, String>, TableCell<S, String>> factory() {
        return new Callback<TableColumn<S, String>, TableCell<S, String>>() {
            @Override
            public TableCell<S, String> call(TableColumn<S, String> col) {
                return new StatutCommandeCell<S>();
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
            if (StatutCommande.EN_COURS.name().equals(item)) {
                setStyle("-fx-text-fill: #3498db; -fx-font-weight: bold;");
            } else if (StatutCommande.RECUE.name().equals(item)) {
                setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
            } else if (StatutCommande.ANNULEE.name().equals(item)) {
                setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
            } else {
                setStyle("");
            }
        }
    }
}
