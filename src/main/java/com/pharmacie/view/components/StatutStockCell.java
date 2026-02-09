package com.pharmacie.view.components;

import com.pharmacie.model.StatutStock;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.util.Callback;

/**
 * Cellule de tableau pour afficher le statut du stock avec coloration.
 * RUPTURE = rouge, BAS = orange, OK = vert.
 *
 * @param <S> le type de la ligne du tableau (ex: Stock)
 */
public class StatutStockCell<S> extends TableCell<S, String> {

    /**
     * Retourne une CellFactory prête à l'emploi pour les colonnes de statut stock.
     */
    public static <S> Callback<TableColumn<S, String>, TableCell<S, String>> fabrique() {
        return new Callback<TableColumn<S, String>, TableCell<S, String>>() {
            @Override
            public TableCell<S, String> call(TableColumn<S, String> col) {
                return new StatutStockCell<S>();
            }
        };
    }

    @Override
    protected void updateItem(String item, boolean empty) {
        super.updateItem(item, empty);
        getStyleClass().removeAll("statut-rupture", "statut-bas", "statut-ok");
        if (empty || item == null) {
            setText(null);
        } else {
            setText(item);
            if (StatutStock.RUPTURE.name().equals(item)) {
                getStyleClass().add("statut-rupture");
            } else if (StatutStock.BAS.name().equals(item)) {
                getStyleClass().add("statut-bas");
            } else {
                getStyleClass().add("statut-ok");
            }
        }
    }
}
