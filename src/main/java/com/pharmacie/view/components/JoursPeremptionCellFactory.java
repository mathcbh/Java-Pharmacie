package com.pharmacie.view.components;

import com.pharmacie.util.DateFormatConstants;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.scene.control.TableColumn;
import javafx.util.Callback;

import java.util.Date;

/**
 * Cell value factory pour afficher le nombre de jours avant péremption.
 * Affiche "EXPIRE (Xj)" si la date est dépassée, sinon "X jours".
 *
 * @param <S> le type de la ligne du tableau
 */
public class JoursPeremptionCellFactory<S> implements Callback<TableColumn.CellDataFeatures<S, String>, ObservableValue<String>> {

    private final ExtracteurDate<S> extractor;

    /**
     * Interface fonctionnelle pour extraire une Date d'un objet.
     *
     * @param <S> le type de l'objet source
     */
    public interface ExtracteurDate<S> {
        Date extraire(S item);
    }

    /**
     * @param extractor extracteur de la date de péremption depuis l'objet de la ligne
     */
    public JoursPeremptionCellFactory(ExtracteurDate<S> extractor) {
        this.extractor = extractor;
    }

    @Override
    public ObservableValue<String> call(TableColumn.CellDataFeatures<S, String> cellData) {
        long days = DateFormatConstants.joursAvantDate(extractor.extraire(cellData.getValue()));
        if (days < 0) {
            return new SimpleStringProperty("EXPIRE (" + Math.abs(days) + "j)");
        }
        return new SimpleStringProperty(days + " jours");
    }
}
