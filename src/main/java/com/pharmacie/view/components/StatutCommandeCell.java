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
    public static <S> Callback<TableColumn<S, String>, TableCell<S, String>> fabrique() {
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
        getStyleClass().removeAll("statut-en-cours", "statut-recue", "statut-annulee");
        if (empty || item == null) {
            setText(null);
        } else {
            setText(item);
            if (StatutCommande.EN_COURS.name().equals(item)) {
                getStyleClass().add("statut-en-cours");
            } else if (StatutCommande.RECUE.name().equals(item)) {
                getStyleClass().add("statut-recue");
            } else if (StatutCommande.ANNULEE.name().equals(item)) {
                getStyleClass().add("statut-annulee");
            }
        }
    }
}
