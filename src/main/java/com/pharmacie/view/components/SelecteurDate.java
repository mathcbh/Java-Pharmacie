package com.pharmacie.view.components;

import com.pharmacie.util.DateFormatUtils;
import javafx.scene.control.DatePicker;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * DatePicker réutilisable avec format français (dd/MM/yyyy),
 * largeur et style cohérents avec le design system.
 */
public class SelecteurDate extends DatePicker {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern(DateFormatUtils.FORMAT_DATE_IU);

    public SelecteurDate() {
        this(null);
    }

    public SelecteurDate(LocalDate valeurInitiale) {
        super(valeurInitiale);
        setPrefWidth(150);
        getStyleClass().add("selecteur-date");
        setConverter(new StringConverter<LocalDate>() {
            @Override
            public String toString(LocalDate date) {
                return date != null ? FORMATTER.format(date) : "";
            }

            @Override
            public LocalDate fromString(String texte) {
                if (texte == null || texte.trim().isEmpty()) {
                    return null;
                }
                try {
                    return LocalDate.parse(texte, FORMATTER);
                } catch (DateTimeParseException e) {
                    return null;
                }
            }
        });
    }

    /** DatePicker pour une date de péremption (vide par défaut). */
    public static SelecteurDate forPeremption() {
        return new SelecteurDate();
    }

    /** DatePicker pour une date de péremption avec valeur initiale. */
    public static SelecteurDate forPeremption(LocalDate valeurInitiale) {
        return new SelecteurDate(valeurInitiale);
    }
}
