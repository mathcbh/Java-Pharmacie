package com.pharmacie.controller;

import com.pharmacie.controller.service.FournisseurService;
import com.pharmacie.model.Commande;
import com.pharmacie.model.Fournisseur;
import com.pharmacie.model.StatutCommande;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.layout.GridPane;
import javafx.util.Callback;
import javafx.geometry.Insets;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

class CommandeDialog extends Dialog<Commande> {

    private static final String APP_CSS = "/css/dashboard.css";

    private ComboBox<Fournisseur> fournisseurCombo;

    public CommandeDialog(FournisseurService fournisseurService) {
        setTitle("Nouvelle commande");
        setHeaderText("Créer une nouvelle commande fournisseur");

        try {
            getDialogPane().getStylesheets().add(getClass().getResource(APP_CSS).toExternalForm());
        } catch (Exception e) {
            // Ignore
        }

        ButtonType saveButtonType = new ButtonType("Créer", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(20));

        // Fournisseur combo
        fournisseurCombo = new ComboBox<Fournisseur>();
        fournisseurCombo.setPrefWidth(300);
        fournisseurCombo.setPromptText("Sélectionner un fournisseur");
        try {
            List<Fournisseur> fournisseurs = fournisseurService.listerFournisseurs();
            fournisseurCombo.setItems(FXCollections.observableArrayList(fournisseurs));
            fournisseurCombo.setCellFactory(new Callback<javafx.scene.control.ListView<Fournisseur>, ListCell<Fournisseur>>() {
                @Override
                public ListCell<Fournisseur> call(javafx.scene.control.ListView<Fournisseur> param) {
                    return new ListCell<Fournisseur>() {
                        @Override
                        protected void updateItem(Fournisseur item, boolean empty) {
                            super.updateItem(item, empty);
                            setText(empty || item == null ? null : item.getNom() + " - " + item.getContact());
                        }
                    };
                }
            });
            fournisseurCombo.setButtonCell(new ListCell<Fournisseur>() {
                @Override
                protected void updateItem(Fournisseur item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? null : item.getNom());
                }
            });
        } catch (SQLException e) {
            // Ignore
        }

        grid.add(new Label("Fournisseur *"), 0, 0);
        grid.add(fournisseurCombo, 1, 0);

        Label infoLabel = new Label("Note: Les lignes de commande pourront être ajoutées après création.");
        infoLabel.getStyleClass().add("hint-label");
        grid.add(infoLabel, 0, 1, 2, 1);

        getDialogPane().setContent(grid);

        // Validation
        Button saveButton = (Button) getDialogPane().lookupButton(saveButtonType);
        saveButton.setDisable(true);

        fournisseurCombo.valueProperty().addListener(new ChangeListener<Fournisseur>() {
            @Override
            public void changed(ObservableValue<? extends Fournisseur> obs, Fournisseur old, Fournisseur newVal) {
                saveButton.setDisable(newVal == null);
            }
        });

        setResultConverter(new Callback<ButtonType, Commande>() {
            @Override
            public Commande call(ButtonType dialogButton) {
                if (dialogButton == saveButtonType) {
                    Commande commande = new Commande();
                    commande.setFournisseur(fournisseurCombo.getValue());
                    commande.setDateCommande(new Date());
                    commande.setStatut(StatutCommande.EN_COURS.name());
                    return commande;
                }
                return null;
            }
        });
    }
}

