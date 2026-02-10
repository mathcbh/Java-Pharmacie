package com.pharmacie.view.components;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.scene.control.TableColumn;
import javafx.util.Callback;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Cell value factory pour afficher une date formatée.
 * Crée une instance locale de SimpleDateFormat (thread-safety).
 *
 * @param <S> le type de la ligne du tableau
 */
public class DateCellFactory<S> implements Callback<TableColumn.CellDataFeatures<S, String>, ObservableValue<String>> {

    private final ExtracteurDate<S> extractor;
    private final String pattern;
    private final String nullText;

    public interface ExtracteurDate<S> {
        Date extraire(S item);
    }

    public DateCellFactory(ExtracteurDate<S> extractor, String pattern) {
        this(extractor, pattern, "-");
    }

    public DateCellFactory(ExtracteurDate<S> extractor, String pattern, String nullText) {
        this.extractor = extractor;
        this.pattern = pattern;
        this.nullText = nullText;
    }

    @Override
    public ObservableValue<String> call(TableColumn.CellDataFeatures<S, String> cellData) {
        Date date = extractor.extraire(cellData.getValue());
        if (date == null) {
            return new SimpleStringProperty(nullText);
        }
        SimpleDateFormat sdf = new SimpleDateFormat(pattern);
        return new SimpleStringProperty(sdf.format(date));
    }
}
