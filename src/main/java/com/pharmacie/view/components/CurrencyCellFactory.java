package com.pharmacie.view.components;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.scene.control.TableColumn;
import javafx.util.Callback;

/**
 * Cell value factory réutilisable pour afficher un montant en euros.
 * Extrait le formatage de devise de la couche contrôleur vers la couche vue.
 *
 * @param <S> le type de la ligne du tableau
 */
public class CurrencyCellFactory<S> implements Callback<TableColumn.CellDataFeatures<S, String>, ObservableValue<String>> {

    private final ExtracteurValeur<S> extractor;

    /**
     * Interface fonctionnelle pour extraire la valeur double d'un objet.
     *
     * @param <S> le type de l'objet source
     */
    public interface ExtracteurValeur<S> {
        double extraire(S item);
    }

    /**
     * @param extractor extracteur de la valeur monétaire depuis l'objet de la ligne
     */
    public CurrencyCellFactory(ExtracteurValeur<S> extractor) {
        this.extractor = extractor;
    }

    @Override
    public ObservableValue<String> call(TableColumn.CellDataFeatures<S, String> cellData) {
        double value = extractor.extraire(cellData.getValue());
        return new SimpleStringProperty(String.format("%.2f \u20AC", value));
    }
}
