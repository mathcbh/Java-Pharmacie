package com.pharmacie.view.components;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.scene.control.TableColumn;
import javafx.util.Callback;

/**
 * Cell value factory pour afficher une propriété imbriquée (ex: commande.getFournisseur().getNom()).
 *
 * @param <S> le type de la ligne du tableau
 */
public class NestedPropertyCellFactory<S> implements Callback<TableColumn.CellDataFeatures<S, String>, ObservableValue<String>> {

    private final ExtracteurChaine<S> extractor;

    public interface ExtracteurChaine<S> {
        String extraire(S item);
    }

    public NestedPropertyCellFactory(ExtracteurChaine<S> extractor) {
        this.extractor = extractor;
    }

    @Override
    public ObservableValue<String> call(TableColumn.CellDataFeatures<S, String> cellData) {
        return new SimpleStringProperty(extractor.extraire(cellData.getValue()));
    }
}
