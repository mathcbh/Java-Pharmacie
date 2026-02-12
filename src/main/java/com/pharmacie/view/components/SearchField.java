package com.pharmacie.view.components;

import com.pharmacie.util.IconeUtils;
import javafx.beans.property.StringProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;

/**
 * Champ de recherche avec icône de recherche et bouton effacer.
 * Encapsule un TextField existant en ajoutant des éléments visuels.
 */
public class SearchField extends HBox {

    private TextField textField;
    private Button clearButton;
    private Node searchIcon;

    public SearchField(TextField existingField) {
        this.textField = existingField;

        getStyleClass().add("search-field-wrapper");
        setAlignment(Pos.CENTER_LEFT);
        setSpacing(0);

        // Icône de recherche
        searchIcon = IconeUtils.avecCouleur(IconeUtils.rechercher(), "#94A3B8");
        StackPane iconPane = new StackPane(searchIcon);
        iconPane.getStyleClass().add("search-icon-pane");
        iconPane.setMinWidth(32);
        iconPane.setMaxWidth(32);

        // Configurer le TextField
        textField.getStyleClass().remove("search-field");
        textField.getStyleClass().add("search-field-inner");
        HBox.setHgrow(textField, Priority.ALWAYS);

        // Bouton effacer
        clearButton = new Button("\u2715");
        clearButton.getStyleClass().add("search-clear-btn");
        clearButton.setVisible(false);
        clearButton.setManaged(false);
        clearButton.setFocusTraversable(false);
        clearButton.setOnAction(new EventHandler<javafx.event.ActionEvent>() {
            @Override
            public void handle(javafx.event.ActionEvent e) {
                textField.clear();
                textField.requestFocus();
            }
        });

        // Montrer/cacher le bouton clear selon le contenu
        textField.textProperty().addListener(new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> obs, String oldVal, String newVal) {
                boolean hasText = newVal != null && !newVal.isEmpty();
                clearButton.setVisible(hasText);
                clearButton.setManaged(hasText);
            }
        });

        // Escape pour effacer
        textField.setOnKeyPressed(new EventHandler<KeyEvent>() {
            @Override
            public void handle(KeyEvent e) {
                if (e.getCode() == KeyCode.ESCAPE) {
                    textField.clear();
                }
            }
        });

        getChildren().addAll(iconPane, textField, clearButton);
    }

    public StringProperty textProperty() {
        return textField.textProperty();
    }

    public String getText() {
        return textField.getText();
    }

    public void setText(String text) {
        textField.setText(text);
    }

    public void effacer() {
        textField.clear();
    }

    public TextField getTextField() {
        return textField;
    }

    /** Remplace un TextField existant dans son parent par un SearchField. */
    public static SearchField encapsuler(TextField textField) {
        if (textField.getParent() == null) return null;

        javafx.scene.Parent parent = textField.getParent();

        // Sauvegarder l'index AVANT de creer le SearchField,
        // car le constructeur retire le TextField de son parent
        int index = -1;
        if (parent instanceof HBox) {
            index = ((HBox) parent).getChildren().indexOf(textField);
        } else if (parent instanceof javafx.scene.layout.VBox) {
            index = ((javafx.scene.layout.VBox) parent).getChildren().indexOf(textField);
        }

        SearchField searchField = new SearchField(textField);

        if (index >= 0) {
            if (parent instanceof HBox) {
                ((HBox) parent).getChildren().add(index, searchField);
                HBox.setHgrow(searchField, Priority.SOMETIMES);
            } else if (parent instanceof javafx.scene.layout.VBox) {
                ((javafx.scene.layout.VBox) parent).getChildren().add(index, searchField);
            }
        }

        return searchField;
    }
}
