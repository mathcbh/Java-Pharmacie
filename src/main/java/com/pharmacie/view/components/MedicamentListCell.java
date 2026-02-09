package com.pharmacie.view.components;

import com.pharmacie.model.Medicament;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.util.Callback;

/**
 * Cellule de liste pour afficher un médicament sous la forme "NomCommercial - Dosage".
 * Utilisée dans les ComboBox de sélection de médicaments.
 */
public class MedicamentListCell extends ListCell<Medicament> {

    /**
     * Retourne une CellFactory prête à l'emploi pour les ComboBox de médicaments.
     */
    public static Callback<ListView<Medicament>, ListCell<Medicament>> fabrique() {
        return new Callback<ListView<Medicament>, ListCell<Medicament>>() {
            @Override
            public ListCell<Medicament> call(ListView<Medicament> param) {
                return new MedicamentListCell();
            }
        };
    }

    @Override
    protected void updateItem(Medicament item, boolean empty) {
        super.updateItem(item, empty);
        if (empty || item == null) {
            setText(null);
        } else {
            String label = item.getNomCommercial() + " - " + item.getDosage();
            if (item.isNecessiteOrdonnance()) {
                label += "  [Rx]";
            }
            setText(label);
        }
    }
}
