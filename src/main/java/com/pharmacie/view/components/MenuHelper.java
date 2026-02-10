package com.pharmacie.view.components;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;

import java.util.Arrays;
import java.util.List;

/**
 * Utilitaire pour la gestion de l'état visuel des menus (sélection CSS, filtrage).
 */
public class MenuHelper {

    private static final String CSS_SELECTED = "selected";

    public static void selectionnerBouton(Button ancien, Button nouveau) {
        if (ancien != null) {
            ancien.getStyleClass().remove(CSS_SELECTED);
        }
        nouveau.getStyleClass().add(CSS_SELECTED);
    }

    /** Les boutons restreints (masqués par permissions) ne sont jamais ré-affichés. */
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
