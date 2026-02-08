package com.pharmacie.view.dialogs;

import com.pharmacie.model.Medicament;
import com.pharmacie.model.Stock;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.Spinner;
import javafx.scene.layout.GridPane;
import javafx.util.Callback;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

/**
 * Dialog pour ajouter ou modifier un lot de stock.
 */
public class StockDialog extends Dialog<Stock> {

    private static final String APP_CSS = "/css/dashboard.css";

    private ComboBox<Medicament> medicamentCombo;
    private Spinner<Integer> quantiteSpinner;
    private Spinner<Integer> seuilSpinner;
    private DatePicker peremptionPicker;

    private Stock stock;

    public StockDialog(List<Medicament> medicaments, Stock stock) {
        this.stock = stock;

        setTitle(stock == null ? "Ajouter un lot de stock" : "Modifier le stock");
        setHeaderText(stock == null ? "Nouveau lot" : "Modification du lot");

        try {
            getDialogPane().getStylesheets().add(StockDialog.class.getResource(APP_CSS).toExternalForm());
        } catch (Exception e) {
            // Ignore
        }

        final ButtonType saveButtonType = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(20));

        // Medicament combo
        medicamentCombo = new ComboBox<Medicament>();
        medicamentCombo.setPrefWidth(250);
        medicamentCombo.setItems(FXCollections.observableArrayList(medicaments));
        medicamentCombo.setCellFactory(new Callback<ListView<Medicament>, ListCell<Medicament>>() {
            @Override
            public ListCell<Medicament> call(ListView<Medicament> param) {
                return new ListCell<Medicament>() {
                    @Override
                    protected void updateItem(Medicament item, boolean empty) {
                        super.updateItem(item, empty);
                        setText(empty || item == null ? null : item.getNomCommercial() + " - " + item.getDosage());
                    }
                };
            }
        });
        medicamentCombo.setButtonCell(new ListCell<Medicament>() {
            @Override
            protected void updateItem(Medicament item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getNomCommercial() + " - " + item.getDosage());
            }
        });

        // Spinners
        quantiteSpinner = new Spinner<Integer>(0, 10000, 0);
        quantiteSpinner.setEditable(true);
        quantiteSpinner.setPrefWidth(120);

        seuilSpinner = new Spinner<Integer>(1, 1000, 10);
        seuilSpinner.setEditable(true);
        seuilSpinner.setPrefWidth(120);

        // Date picker
        peremptionPicker = new DatePicker();
        peremptionPicker.setPrefWidth(150);

        // Fill fields if editing
        if (stock != null) {
            for (Medicament m : medicamentCombo.getItems()) {
                if (m.getId().equals(stock.getMedicament().getId())) {
                    medicamentCombo.setValue(m);
                    break;
                }
            }
            quantiteSpinner.getValueFactory().setValue(stock.getQuantite());
            seuilSpinner.getValueFactory().setValue(stock.getSeuilMinimum());
            // Convert Date to LocalDate
            LocalDate localDate = stock.getDatePeremption().toInstant()
                .atZone(ZoneId.systemDefault()).toLocalDate();
            peremptionPicker.setValue(localDate);
        }

        grid.add(new Label("Médicament *"), 0, 0);
        grid.add(medicamentCombo, 1, 0);
        grid.add(new Label("Quantité *"), 0, 1);
        grid.add(quantiteSpinner, 1, 1);
        grid.add(new Label("Seuil minimum *"), 0, 2);
        grid.add(seuilSpinner, 1, 2);
        grid.add(new Label("Date péremption *"), 0, 3);
        grid.add(peremptionPicker, 1, 3);

        getDialogPane().setContent(grid);

        // Validation
        final Button saveButton = (Button) getDialogPane().lookupButton(saveButtonType);
        saveButton.setDisable(true);

        medicamentCombo.valueProperty().addListener(new ChangeListener<Medicament>() {
            @Override
            public void changed(ObservableValue<? extends Medicament> obs, Medicament old, Medicament newVal) {
                validateForm(saveButton);
            }
        });
        peremptionPicker.valueProperty().addListener(new ChangeListener<LocalDate>() {
            @Override
            public void changed(ObservableValue<? extends LocalDate> obs, LocalDate old, LocalDate newVal) {
                validateForm(saveButton);
            }
        });

        validateForm(saveButton);

        setResultConverter(new Callback<ButtonType, Stock>() {
            @Override
            public Stock call(ButtonType dialogButton) {
                if (dialogButton == saveButtonType) {
                    return createStock();
                }
                return null;
            }
        });
    }

    private void validateForm(Button saveButton) {
        boolean valid = medicamentCombo.getValue() != null
            && peremptionPicker.getValue() != null;
        saveButton.setDisable(!valid);
    }

    private Stock createStock() {
        Stock s = new Stock();
        if (stock != null) {
            s.setId(stock.getId());
        }
        s.setMedicament(medicamentCombo.getValue());
        s.setQuantite(quantiteSpinner.getValue());
        s.setSeuilMinimum(seuilSpinner.getValue());
        // Convert LocalDate to Date
        LocalDate localDate = peremptionPicker.getValue();
        Date date = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        s.setDatePeremption(date);
        return s;
    }
}
