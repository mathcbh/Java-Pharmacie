package com.pharmacie.view.components;

import javafx.scene.Node;

/**
 * Utilitaire de la couche vue pour gérer la visibilité des nœuds
 * en fonction des permissions utilisateur.
 * Centralise le pattern setVisible/setManaged qui était dupliqué
 * dans chaque contrôleur.
 */
public class PermissionHelper {

    /**
     * Masque les nœuds donnés si l'utilisateur n'est pas autorisé.
     * Les nœuds sont rendus invisibles ET non gérés (ne prennent plus d'espace).
     *
     * @param estAutorise true si l'utilisateur a les droits, false sinon
     * @param nodes les nœuds à masquer si non autorisé
     */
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
