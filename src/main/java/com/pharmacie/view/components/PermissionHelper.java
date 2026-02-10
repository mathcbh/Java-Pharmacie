package com.pharmacie.view.components;

import javafx.scene.Node;

/**
 * Centralise setVisible/setManaged pour masquer des nœuds selon les permissions.
 */
public class PermissionHelper {

    public static void masquerSiNonAutorise(boolean estAutorise, Node... nodes) {
        if (!estAutorise) {
            for (Node node : nodes) {
                if (node != null) {
                    node.setVisible(false);
                    node.setManaged(false);
                }
            }
        }
    }
}
