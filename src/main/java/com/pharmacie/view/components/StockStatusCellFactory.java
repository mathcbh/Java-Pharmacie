package com.pharmacie.view.components;

import com.pharmacie.model.StatutStock;
import com.pharmacie.model.Stock;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.scene.control.TableColumn;
import javafx.util.Callback;

/**
 * Cell value factory pour afficher le statut du stock (RUPTURE, BAS, OK).
 * Extrait la logique de détermination du statut de la couche contrôleur vers la couche vue.
 */
public class StockStatusCellFactory implements Callback<TableColumn.CellDataFeatures<Stock, String>, ObservableValue<String>> {

    @Override
    public ObservableValue<String> call(TableColumn.CellDataFeatures<Stock, String> cellData) {
        Stock stock = cellData.getValue();
        if (stock.getQuantite() == 0) {
            return new SimpleStringProperty(StatutStock.RUPTURE.name());
        } else if (stock.estEnAlerte()) {
            return new SimpleStringProperty(StatutStock.BAS.name());
        } else {
            return new SimpleStringProperty(StatutStock.OK.name());
        }
    }
}
