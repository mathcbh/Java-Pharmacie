package com.pharmacie.view.components;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.scene.control.TableColumn;
import javafx.util.Callback;

/**
 * Cell value factory pour afficher un booléen en "Oui" / "Non".
 *
 * @param <S> le type de la ligne du tableau
 */
public class BooleanOuiNonCellFactory<S> implements Callback<TableColumn.CellDataFeatures<S, String>, ObservableValue<String>> {

    private final ExtracteurBooleen<S> extractor;

    public interface ExtracteurBooleen<S> {
        boolean extraire(S item);
    }

    public BooleanOuiNonCellFactory(ExtracteurBooleen<S> extractor) {
        this.extractor = extractor;
    }

    @Override
    public ObservableValue<String> call(TableColumn.CellDataFeatures<S, String> cellData) {
        boolean value = extractor.extraire(cellData.getValue());
        return new SimpleStringProperty(value ? "Oui" : "Non");
    }
}
