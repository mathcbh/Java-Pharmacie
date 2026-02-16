package com.pharmacie.view.components;

import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextFormatter;

import java.util.function.UnaryOperator;

/**
 * Spinner réutilisable pour les quantités entières.
 * Configure automatiquement l'éditabilité, la largeur et un TextFormatter
 * qui n'accepte que les chiffres.
 */
public class SpinnerQuantite extends Spinner<Integer> {

    public SpinnerQuantite(int min, int max, int defaut) {
        setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(min, max, defaut));
        setEditable(true);
        setPrefWidth(120);
        getStyleClass().add("spinner-quantite");
        appliquerFiltreNumerique(this);
    }

    /** Spinner pour les ventes (1–100, défaut 1). */
    public static SpinnerQuantite forVente() {
        return new SpinnerQuantite(1, 100, 1);
    }

    /** Spinner pour les lots de stock (0–10000, défaut 0). */
    public static SpinnerQuantite forStock() {
        return new SpinnerQuantite(0, 10000, 0);
    }

    /** Spinner pour les lignes de commande (1–10000, défaut 1). */
    public static SpinnerQuantite forCommande() {
        return new SpinnerQuantite(1, 10000, 1);
    }

    /**
     * Applique la même configuration sur un spinner FXML existant
     * (éditabilité, value factory, filtre numérique).
     */
    public static void configurer(Spinner<Integer> spinner, int min, int max, int defaut) {
        spinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(min, max, defaut));
        spinner.setEditable(true);
        appliquerFiltreNumerique(spinner);
    }

    private static void appliquerFiltreNumerique(Spinner<Integer> spinner) {
        spinner.getEditor().setTextFormatter(new TextFormatter<String>(new UnaryOperator<TextFormatter.Change>() {
            @Override
            public TextFormatter.Change apply(TextFormatter.Change change) {
                if (change.getText().matches("[0-9]*")) {
                    return change;
                }
                return null;
            }
        }));
    }
}
