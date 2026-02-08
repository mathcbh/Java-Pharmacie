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
    public static <S> Callback<TableColumn<S, String>, TableCell<S, String>> factory() {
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
        if (empty || item == null) {
            setText(null);
            setStyle("");
        } else {
            setText(item);
            if (StatutStock.RUPTURE.name().equals(item)) {
                setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
            } else if (StatutStock.BAS.name().equals(item)) {
                setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold;");
            } else {
                setStyle("-fx-text-fill: #27ae60;");
            }
        }
    }
}
