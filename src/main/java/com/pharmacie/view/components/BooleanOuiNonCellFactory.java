package com.pharmacie.view.components;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.scene.control.TableColumn;
import javafx.util.Callback;

/**
 * Cell value factory réutilisable pour afficher un booléen en "Oui" / "Non".
 * Extrait la conversion booléen→texte de la couche contrôleur vers la couche vue.
 *
 * @param <S> le type de la ligne du tableau
 */
public class BooleanOuiNonCellFactory<S> implements Callback<TableColumn.CellDataFeatures<S, String>, ObservableValue<String>> {

    private final ExtracteurBooleen<S> extractor;

    /**
     * Interface fonctionnelle pour extraire la valeur booléenne d'un objet.
     *
     * @param <S> le type de l'objet source
     */
    public interface ExtracteurBooleen<S> {
        boolean extraire(S item);
    }

    /**
     * @param extractor extracteur de la valeur booléenne depuis l'objet de la ligne
     */
    public BooleanOuiNonCellFactory(ExtracteurBooleen<S> extractor) {
        this.extractor = extractor;
    }

    @Override
    public ObservableValue<String> call(TableColumn.CellDataFeatures<S, String> cellData) {
        boolean value = extractor.extraire(cellData.getValue());
        return new SimpleStringProperty(value ? "Oui" : "Non");
    }
}
