package com.pharmacie.view.components;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;

import java.util.Arrays;
import java.util.List;

/**
 * Utilitaire de la couche vue pour la gestion de l'état visuel des menus.
 * Centralise la sélection CSS et le filtrage de visibilité des boutons de menu.
 */
public class MenuHelper {

    private static final String CSS_SELECTED = "selected";

    /**
     * Bascule la classe CSS "selected" de l'ancien bouton vers le nouveau.
     *
     * @param ancien le bouton précédemment sélectionné (peut être null)
     * @param nouveau le bouton à sélectionner
     */
    public static void selectionnerBouton(Button ancien, Button nouveau) {
        if (ancien != null) {
            ancien.getStyleClass().remove(CSS_SELECTED);
        }
        nouveau.getStyleClass().add(CSS_SELECTED);
    }

    /**
     * Filtre la visibilité des boutons d'un conteneur de menu selon un texte de recherche.
     * Les boutons restreints (masqués par les permissions) ne sont jamais ré-affichés.
     *
     * @param menuContainer le conteneur VBox contenant les boutons de menu
     * @param search le texte de recherche
     * @param boutonsRestreints boutons à ne jamais rendre visibles (déjà masqués par permissions)
     */
    public static void filtrerBoutons(VBox menuContainer, String search, Button... boutonsRestreints) {
        String searchLower = search.toLowerCase();
        List<Button> restreints = Arrays.asList(boutonsRestreints);
        for (Node node : menuContainer.getChildren()) {
            if (node instanceof Button) {
                Button btn = (Button) node;
                if (restreints.contains(btn)) {
                    continue;
                }
                boolean visible = btn.getText().toLowerCase().contains(searchLower);
                btn.setVisible(visible);
                btn.setManaged(visible);
            }
        }
    }
}
