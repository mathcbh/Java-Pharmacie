package com.pharmacie.view.components;

import com.pharmacie.model.Stock;
import com.pharmacie.util.DateFormatConstants;
import com.pharmacie.util.DateFormatConstants.StatutPeremption;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.util.Callback;

/**
 * Cellule de tableau pour afficher la date de péremption avec coloration.
 * Expiré = rouge, proche du seuil critique = orange, sinon style par défaut.
 */
public class DatePeremptionCell extends TableCell<Stock, String> {

    /**
     * Retourne une CellFactory prête à l'emploi pour les colonnes de date de péremption.
     */
    public static Callback<TableColumn<Stock, String>, TableCell<Stock, String>> factory() {
        return new Callback<TableColumn<Stock, String>, TableCell<Stock, String>>() {
            @Override
            public TableCell<Stock, String> call(TableColumn<Stock, String> col) {
                return new DatePeremptionCell();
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
            Stock stock = getTableRow().getItem();
            if (stock != null) {
                StatutPeremption statut = DateFormatConstants.evaluerPeremption(stock.getDatePeremption());
                switch (statut) {
                    case PERIME:
                        setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                        break;
                    case CRITIQUE:
                        setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold;");
                        break;
                    default:
                        setStyle("");
                        break;
                }
            }
        }
    }
}
