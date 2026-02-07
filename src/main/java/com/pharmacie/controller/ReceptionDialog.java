package com.pharmacie.controller;

import com.pharmacie.controller.service.CommandeService;
import com.pharmacie.controller.service.dto.LigneCommandeDto;
import com.pharmacie.exception.DroitsInsuffisantsException;
import com.pharmacie.model.Commande;
import com.pharmacie.model.LigneCommande;
import com.pharmacie.util.AlertUtils;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.util.Callback;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

class ReceptionDialog extends Dialog<Boolean> {

    private static final String APP_CSS = "/css/dashboard.css";

    private CommandeService commandeService;
    private Commande commande;
    private List<LigneCommande> lignes;
    private List<DatePicker> datePickers;
    private List<Spinner<Integer>> seuilSpinners;

    public ReceptionDialog(CommandeService commandeService, Commande commande, List<LigneCommande> lignes) {
        this.commandeService = commandeService;
        this.commande = commande;
        this.lignes = lignes;
        this.datePickers = new java.util.ArrayList<DatePicker>();
        this.seuilSpinners = new java.util.ArrayList<Spinner<Integer>>();

        setTitle("Réception de commande N°" + commande.getId());
        setHeaderText("Entrez les dates de péremption pour chaque lot");

        try {
            getDialogPane().getStylesheets().add(getClass().getResource(APP_CSS).toExternalForm());
        } catch (Exception e) {
            // Ignore
        }

        ButtonType receiveButtonType = new ButtonType("Réceptionner", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(receiveButtonType, ButtonType.CANCEL);

        VBox content = new VBox(15);
        content.setPadding(new Insets(20));

        // Info
        Label infoLabel = new Label("Fournisseur: " + commande.getFournisseur().getNom());
        infoLabel.getStyleClass().add("card-title");
        content.getChildren().add(infoLabel);

        // Grid for each line
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(10);
        grid.setPadding(new Insets(10, 0, 0, 0));

        // Headers
        Label hMed = new Label("Médicament");
        hMed.getStyleClass().add("field-label");
        Label hQte = new Label("Quantité");
        hQte.getStyleClass().add("field-label");
        Label hDate = new Label("Date péremption *");
        hDate.getStyleClass().add("field-label");
        Label hSeuil = new Label("Seuil alerte");
        hSeuil.getStyleClass().add("field-label");
        grid.add(hMed, 0, 0);
        grid.add(hQte, 1, 0);
        grid.add(hDate, 2, 0);
        grid.add(hSeuil, 3, 0);

        int row = 1;
        LocalDate defaultDate = LocalDate.now().plusYears(1);
        for (LigneCommande lc : lignes) {
            Label medLabel = new Label(lc.getMedicament().getNomCommercial());
            Label qteLabel = new Label(String.valueOf(lc.getQuantite()));

            DatePicker datePicker = new DatePicker(defaultDate);
            datePicker.setPrefWidth(140);
            datePickers.add(datePicker);

            Spinner<Integer> seuilSpinner = new Spinner<Integer>();
            seuilSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 10000, 10));
            seuilSpinner.setPrefWidth(80);
            seuilSpinner.setEditable(true);
            seuilSpinners.add(seuilSpinner);

            grid.add(medLabel, 0, row);
            grid.add(qteLabel, 1, row);
            grid.add(datePicker, 2, row);
            grid.add(seuilSpinner, 3, row);
            row++;
        }

        content.getChildren().add(grid);

        // Validation
        Button receiveButton = (Button) getDialogPane().lookupButton(receiveButtonType);
        receiveButton.setDisable(false);

        // Check all dates are filled
        for (DatePicker dp : datePickers) {
            dp.valueProperty().addListener(new ChangeListener<LocalDate>() {
                @Override
                public void changed(ObservableValue<? extends LocalDate> obs, LocalDate old, LocalDate newVal) {
                    validateDates(receiveButton);
                }
            });
        }

        getDialogPane().setContent(content);
        getDialogPane().setPrefWidth(550);

        setResultConverter(new Callback<ButtonType, Boolean>() {
            @Override
            public Boolean call(ButtonType dialogButton) {
                if (dialogButton == receiveButtonType) {
                    return processReception();
                }
                return false;
            }
        });
    }

    private void validateDates(Button receiveButton) {
        boolean allValid = true;
        for (DatePicker dp : datePickers) {
            if (dp.getValue() == null) {
                allValid = false;
                break;
            }
        }
        receiveButton.setDisable(!allValid);
    }

    private boolean processReception() {
        try {
            // Build LigneCommandeDto list with expiration dates and thresholds
            java.util.List<LigneCommandeDto> lignesDto = new java.util.ArrayList<LigneCommandeDto>();

            for (int i = 0; i < lignes.size(); i++) {
                LigneCommande lc = lignes.get(i);
                LocalDate localDate = datePickers.get(i).getValue();
                int seuil = seuilSpinners.get(i).getValue();

                // Convert LocalDate to Date
                Date datePeremption = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());

                LigneCommandeDto dto = new LigneCommandeDto(
                    lc.getMedicament().getId(),
                    lc.getQuantite(),
                    lc.getPrixAchat(),
                    datePeremption,
                    seuil
                );
                lignesDto.add(dto);
            }

            // Delegate to service
            commandeService.receptionnerCommande(commande.getId(), lignesDto);

            return true;
        } catch (DroitsInsuffisantsException e) {
            AlertUtils.showWarning("Droits insuffisants", e.getMessage());
            return false;
        } catch (SQLException e) {
            AlertUtils.showError("Erreur", "Erreur lors de la réception: " + e.getMessage());
            return false;
        } catch (IllegalArgumentException e) {
            AlertUtils.showWarning("Erreur de validation", e.getMessage());
            return false;
        }
    }
}

