package com.pharmacie.view.components;

import com.pharmacie.model.Stock;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.scene.control.TableColumn;
import javafx.util.Callback;

/**
 * Cell value factory pour afficher le statut du stock (RUPTURE, BAS, OK).
 * Délègue la logique de détermination du statut au modèle Stock.
 */
public class StockStatusCellFactory implements Callback<TableColumn.CellDataFeatures<Stock, String>, ObservableValue<String>> {

    @Override
    public ObservableValue<String> call(TableColumn.CellDataFeatures<Stock, String> cellData) {
        Stock stock = cellData.getValue();
        return new SimpleStringProperty(stock.evaluerStatutStock().name());
    }
}
