package com.pharmacie.view.components;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.scene.control.TableColumn;
import javafx.util.Callback;

/**
 * Cell value factory réutilisable pour afficher une propriété imbriquée sous forme de String.
 * Utile quand la valeur à afficher est issue d'un objet imbriqué
 * (ex: commande.getFournisseur().getNom()).
 * Extrait l'accès aux propriétés imbriquées de la couche contrôleur vers la couche vue.
 *
 * @param <S> le type de la ligne du tableau
 */
public class NestedPropertyCellFactory<S> implements Callback<TableColumn.CellDataFeatures<S, String>, ObservableValue<String>> {

    private final ExtracteurChaine<S> extractor;

    /**
     * Interface fonctionnelle pour extraire une String d'un objet.
     *
     * @param <S> le type de l'objet source
     */
    public interface ExtracteurChaine<S> {
        String extraire(S item);
    }

    /**
     * @param extractor extracteur de la chaîne depuis l'objet de la ligne
     */
    public NestedPropertyCellFactory(ExtracteurChaine<S> extractor) {
        this.extractor = extractor;
    }

    @Override
    public ObservableValue<String> call(TableColumn.CellDataFeatures<S, String> cellData) {
        return new SimpleStringProperty(extractor.extraire(cellData.getValue()));
    }
}
