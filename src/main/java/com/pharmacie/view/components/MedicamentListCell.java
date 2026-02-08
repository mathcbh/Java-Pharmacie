package com.pharmacie.view.components;

import com.pharmacie.model.Medicament;
import javafx.scene.control.ListCell;

/**
 * Cellule de liste pour afficher un médicament sous la forme "NomCommercial - Dosage".
 * Utilisée dans les ComboBox de sélection de médicaments.
 */
public class MedicamentListCell extends ListCell<Medicament> {

    @Override
    protected void updateItem(Medicament item, boolean empty) {
        super.updateItem(item, empty);
        if (empty || item == null) {
            setText(null);
        } else {
            setText(item.getNomCommercial() + " - " + item.getDosage());
        }
    }
}
