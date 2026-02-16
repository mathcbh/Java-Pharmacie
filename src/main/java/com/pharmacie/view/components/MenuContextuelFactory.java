package com.pharmacie.view.components;

import com.pharmacie.util.SecuriteUtils;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;

/**
 * Factory statique pour construire les menus contextuels des contrôleurs.
 */
public class MenuContextuelFactory {

    private MenuContextuelFactory() {
    }

    /**
     * Menu contextuel CRUD standard (Médicaments, Fournisseurs, Stock, Utilisateurs).
     * Masque Modifier/Supprimer/Exporter si non pharmacien.
     */
    public static ContextMenu crud(Runnable onModifier, Runnable onSupprimer,
                                    Runnable onExporter, Runnable onActualiser) {
        ContextMenu menu = new ContextMenu();

        MenuItem editItem = creerItem("Modifier", onModifier);
        MenuItem deleteItem = creerItem("Supprimer", onSupprimer);
        MenuItem exportItem = creerItem("Exporter PDF", onExporter);
        MenuItem refreshItem = creerItem("Actualiser", onActualiser);

        boolean estPharmacien = SecuriteUtils.estPharmacien();
        if (!estPharmacien) {
            editItem.setVisible(false);
            deleteItem.setVisible(false);
            exportItem.setVisible(false);
        }

        menu.getItems().addAll(editItem, deleteItem,
            new SeparatorMenuItem(), exportItem, refreshItem);
        return menu;
    }

    /**
     * Menu contextuel pour les commandes (Voir Lignes, Réceptionner, Annuler, Exporter, Actualiser).
     * Masque Réceptionner/Annuler/Exporter si non pharmacien.
     */
    public static ContextMenu commandes(Runnable onLignes, Runnable onReceptionner,
                                         Runnable onAnnuler, Runnable onExporter,
                                         Runnable onActualiser) {
        ContextMenu menu = new ContextMenu();

        MenuItem lignesItem = creerItem("Voir Lignes", onLignes);
        MenuItem receiveItem = creerItem("Réceptionner", onReceptionner);
        MenuItem cancelItem = creerItem("Annuler", onAnnuler);
        MenuItem exportItem = creerItem("Exporter PDF", onExporter);
        MenuItem refreshItem = creerItem("Actualiser", onActualiser);

        boolean estPharmacien = SecuriteUtils.estPharmacien();
        if (!estPharmacien) {
            receiveItem.setVisible(false);
            cancelItem.setVisible(false);
            exportItem.setVisible(false);
        }

        menu.getItems().addAll(lignesItem, receiveItem, cancelItem,
            new SeparatorMenuItem(), exportItem, refreshItem);
        return menu;
    }

    /**
     * Menu contextuel pour les ventes (Voir détails, Actualiser).
     */
    public static ContextMenu ventes(Runnable onDetails, Runnable onActualiser) {
        ContextMenu menu = new ContextMenu();

        MenuItem detailsItem = creerItem("Voir détails", onDetails);
        MenuItem refreshItem = creerItem("Actualiser", onActualiser);

        menu.getItems().addAll(detailsItem, new SeparatorMenuItem(), refreshItem);
        return menu;
    }

    private static MenuItem creerItem(String texte, final Runnable action) {
        MenuItem item = new MenuItem(texte);
        item.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                action.run();
            }
        });
        return item;
    }
}
