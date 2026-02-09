package com.pharmacie.view.components;

import com.pharmacie.util.Icons;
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

    /**
     * Crée un SearchField qui encapsule un TextField existant.
     * @param existingField le TextField à encapsuler (venant de FXML par exemple)
     */
    public SearchField(TextField existingField) {
        this.textField = existingField;

        getStyleClass().add("search-field-wrapper");
        setAlignment(Pos.CENTER_LEFT);
        setSpacing(0);

        // Icône de recherche
        searchIcon = Icons.avecCouleur(Icons.rechercher(), "#94A3B8");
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

    /**
     * Retourne la propriété texte du TextField interne.
     */
    public StringProperty textProperty() {
        return textField.textProperty();
    }

    /**
     * Retourne le texte du champ.
     */
    public String getText() {
        return textField.getText();
    }

    /**
     * Définit le texte du champ.
     */
    public void setText(String text) {
        textField.setText(text);
    }

    /**
     * Efface le champ.
     */
    public void effacer() {
        textField.clear();
    }

    /**
     * Retourne le TextField interne.
     */
    public TextField getTextField() {
        return textField;
    }

    /**
     * Crée un SearchField en encapsulant un TextField existant dans son conteneur parent.
     * Le TextField est remplacé in-place par le SearchField.
     * @param textField le TextField à encapsuler
     * @return le SearchField créé, ou null si le parent n'est pas un HBox/VBox
     */
    public static SearchField encapsuler(TextField textField) {
        if (textField.getParent() == null) return null;

        javafx.scene.Parent parent = textField.getParent();
        SearchField searchField = new SearchField(textField);
        if (parent instanceof HBox) {
            HBox hbox = (HBox) parent;
            int index = hbox.getChildren().indexOf(textField);
            if (index >= 0) {
                hbox.getChildren().set(index, searchField);
                HBox.setHgrow(searchField, Priority.SOMETIMES);
            }
        } else if (parent instanceof javafx.scene.layout.VBox) {
            javafx.scene.layout.VBox vbox = (javafx.scene.layout.VBox) parent;
            int index = vbox.getChildren().indexOf(textField);
            if (index >= 0) {
                vbox.getChildren().set(index, searchField);
            }
        }

        return searchField;
    }
}
