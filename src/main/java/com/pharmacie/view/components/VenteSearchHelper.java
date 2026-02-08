package com.pharmacie.view.components;

import com.pharmacie.model.LigneVente;
import com.pharmacie.model.Vente;
import com.pharmacie.util.DateFormatConstants;

import java.text.SimpleDateFormat;
import java.util.List;

/**
 * Utilitaire de recherche pour les ventes.
 * Centralise le formatage des champs pour la recherche textuelle,
 * en cohérence avec les cell factories utilisées dans le tableau.
 */
public class VenteSearchHelper {

    /**
     * Teste si une vente correspond au texte de recherche.
     * Compare la recherche contre : date formatée, montant, statut ordonnance, ID,
     * et noms de médicaments des lignes de vente.
     *
     * @param vente la vente à tester
     * @param lowerSearch le texte de recherche en minuscules
     * @param lignesVente les lignes de vente associées (peut être null)
     * @return true si la vente correspond à la recherche
     */
    public static boolean correspond(Vente vente, String lowerSearch, List<LigneVente> lignesVente) {
        // Recherche par date (même format que DateCellFactory)
        SimpleDateFormat sdf = new SimpleDateFormat(DateFormatConstants.UI_DATE_HEURE);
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
