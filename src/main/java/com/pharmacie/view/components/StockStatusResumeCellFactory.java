package com.pharmacie.view.components;

import com.pharmacie.model.StockResume;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.scene.control.TableColumn;
import javafx.util.Callback;

/**
 * Cell value factory pour afficher le statut du stock agrégé (RUPTURE, BAS, OK).
 */
public class StockStatusResumeCellFactory implements Callback<TableColumn.CellDataFeatures<StockResume, String>, ObservableValue<String>> {

    @Override
    public ObservableValue<String> call(TableColumn.CellDataFeatures<StockResume, String> cellData) {
        StockResume resume = cellData.getValue();
        return new SimpleStringProperty(resume.evaluerStatutStock().name());
    }
}
