package com.pharmacie.view.components;

import com.pharmacie.util.SecurityUtils;
import javafx.scene.Node;

/**
 * Utilitaire de la couche vue pour gérer la visibilité des nœuds
 * en fonction des permissions utilisateur.
 * Centralise le pattern setVisible/setManaged qui était dupliqué
 * dans chaque contrôleur.
 */
public class PermissionHelper {

    /**
     * Masque les nœuds donnés si l'utilisateur courant n'est pas Pharmacien.
     * Les nœuds sont rendus invisibles ET non gérés (ne prennent plus d'espace).
     *
     * @param nodes les nœuds à masquer pour les non-pharmaciens
     */
    public static void masquerSiNonPharmacien(Node... nodes) {
        if (!SecurityUtils.isPharmacien()) {
            for (Node node : nodes) {
                if (node != null) {
                    node.setVisible(false);
                    node.setManaged(false);
                }
            }
        }
    }
}
