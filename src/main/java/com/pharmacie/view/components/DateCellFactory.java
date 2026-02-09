package com.pharmacie.view.components;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.scene.control.TableColumn;
import javafx.util.Callback;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Cell value factory réutilisable pour afficher une date formatée.
 * Crée une instance locale de SimpleDateFormat pour la thread-safety.
 * Extrait le formatage de date de la couche contrôleur vers la couche vue.
 *
 * @param <S> le type de la ligne du tableau
 */
public class DateCellFactory<S> implements Callback<TableColumn.CellDataFeatures<S, String>, ObservableValue<String>> {

    private final ExtracteurDate<S> extractor;
    private final String pattern;
    private final String nullText;

    /**
     * Interface fonctionnelle pour extraire une Date d'un objet.
     *
     * @param <S> le type de l'objet source
     */
    public interface ExtracteurDate<S> {
        Date extraire(S item);
    }

    /**
     * @param extractor extracteur de la date depuis l'objet de la ligne
     * @param pattern   le pattern de format de date (ex: "dd/MM/yyyy HH:mm")
     */
    public DateCellFactory(ExtracteurDate<S> extractor, String pattern) {
        this(extractor, pattern, "-");
    }

    /**
     * @param extractor extracteur de la date depuis l'objet de la ligne
     * @param pattern   le pattern de format de date (ex: "dd/MM/yyyy HH:mm")
     * @param nullText  texte à afficher si la date est null
     */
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
