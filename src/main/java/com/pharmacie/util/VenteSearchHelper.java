package com.pharmacie.util;

import com.pharmacie.model.LigneVente;
import com.pharmacie.model.Vente;

import java.text.SimpleDateFormat;
import java.util.List;

public class VenteSearchHelper {

    /** Cherche dans : date, montant, ordonnance oui/non, ID, noms de médicaments. */
    public static boolean correspond(Vente vente, String lowerSearch, List<LigneVente> lignesVente) {
        // Recherche par date (même format que DateCellFactory)
        SimpleDateFormat sdf = new SimpleDateFormat(DateFormatConstants.FORMAT_DATE_HEURE_IU);
        if (sdf.format(vente.getDateHeure()).toLowerCase().contains(lowerSearch)) {
            return true;
        }

        // Recherche par montant (même format que CurrencyCellFactory)
        if (String.format("%.2f", vente.getMontantTotal()).contains(lowerSearch)) {
            return true;
        }

        // Recherche par ordonnance (même format que BooleanOuiNonCellFactory)
        String ordonnanceText = vente.isSurOrdonnance() ? "oui" : "non";
        if (ordonnanceText.contains(lowerSearch)) {
            return true;
        }

        // Recherche par ID
        if (String.valueOf(vente.getId()).contains(lowerSearch)) {
            return true;
        }

        // Recherche par nom de médicament dans les lignes de vente
        if (lignesVente != null) {
            for (LigneVente lv : lignesVente) {
                if (lv.getMedicament().getNomCommercial().toLowerCase().contains(lowerSearch)) {
                    return true;
                }
            }
        }

        return false;
    }
}
