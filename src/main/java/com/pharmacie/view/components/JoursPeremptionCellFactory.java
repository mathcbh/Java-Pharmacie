package com.pharmacie.view.components;

import com.pharmacie.util.DateFormatUtils;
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

    public interface ExtracteurDate<S> {
        Date extraire(S item);
    }

    public JoursPeremptionCellFactory(ExtracteurDate<S> extractor) {
        this.extractor = extractor;
    }

    @Override
    public ObservableValue<String> call(TableColumn.CellDataFeatures<S, String> cellData) {
        Date date = extractor.extraire(cellData.getValue());
        if (date == null) {
            return new SimpleStringProperty("-");
        }
        long days = DateFormatUtils.joursAvantDate(date);
        if (days < 0) {
            return new SimpleStringProperty("EXPIRE (" + Math.abs(days) + "j)");
        }
        return new SimpleStringProperty(days + " jours");
    }
}
