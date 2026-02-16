package com.pharmacie.view.components;

import com.pharmacie.util.IconeUtils;
import com.pharmacie.util.SecuriteUtils;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

/**
 * Factory statique pour créer et configurer des boutons pré-configurés
 * (texte + icône + classe CSS).
 */
public class BoutonFactory {

    private BoutonFactory() {
    }

    // ========== Méthodes de création (boutons programmatiques) ==========

    /** Crée un bouton "Ajouter" accent avec icône +. */
    public static Button ajouter() {
        return ajouter("Ajouter");
    }

    /** Crée un bouton accent avec texte personnalisé et icône +. */
    public static Button ajouter(String texte) {
        Button btn = new Button(texte);
        btn.setGraphic(IconeUtils.ajouter());
        btn.getStyleClass().add("accent");
        return btn;
    }

    /** Crée un bouton "Modifier" par défaut avec icône crayon. */
    public static Button modifier() {
        Button btn = new Button("Modifier");
        btn.setGraphic(IconeUtils.modifier());
        return btn;
    }

    /** Crée un bouton "Supprimer" danger avec icône poubelle. */
    public static Button supprimer() {
        Button btn = new Button("Supprimer");
        btn.setGraphic(IconeUtils.supprimer());
        btn.getStyleClass().add("danger");
        return btn;
    }

    /** Crée un bouton success avec texte personnalisé et icône valider. */
    public static Button valider(String texte) {
        Button btn = new Button(texte);
        btn.setGraphic(IconeUtils.valider());
        btn.getStyleClass().add("success");
        return btn;
    }

    /** Crée un bouton "Annuler" danger avec icône fermer. */
    public static Button annuler() {
        Button btn = new Button("Annuler");
        btn.setGraphic(IconeUtils.fermer());
        btn.getStyleClass().add("danger");
        return btn;
    }

    /** Crée un bouton "Exporter PDF" par défaut avec icône télécharger. */
    public static Button exporter() {
        Button btn = new Button("Exporter PDF");
        btn.setGraphic(IconeUtils.telecharger());
        return btn;
    }

    /** Crée un bouton "Produits en alerte" par défaut avec icône avertissement. */
    public static Button alerte() {
        Button btn = new Button("Produits en alerte");
        btn.setGraphic(IconeUtils.avertissement());
        return btn;
    }

    // ========== Méthodes de configuration (boutons FXML existants) ==========

    /** Configure un bouton FXML existant avec l'icône ajouter (icône seule). */
    public static void configurerAjouter(Button btn) {
        if (btn != null) {
            btn.setGraphic(IconeUtils.ajouter());
            btn.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        }
    }

    /** Configure un bouton FXML existant avec l'icône modifier (icône seule). */
    public static void configurerModifier(Button btn) {
        if (btn != null) {
            btn.setGraphic(IconeUtils.modifier());
            btn.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        }
    }

    /** Configure un bouton FXML existant avec l'icône supprimer (icône seule). */
    public static void configurerSupprimer(Button btn) {
        if (btn != null) {
            btn.setGraphic(IconeUtils.supprimer());
            btn.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        }
    }

    /** Configure un bouton FXML existant avec l'icône valider. */
    public static void configurerValider(Button btn) {
        if (btn != null) {
            btn.setGraphic(IconeUtils.valider());
        }
    }

    /** Configure un bouton FXML existant avec l'icône fermer. */
    public static void configurerAnnuler(Button btn) {
        if (btn != null) {
            btn.setGraphic(IconeUtils.fermer());
        }
    }

    /** Configure un bouton FXML existant avec l'icône supprimer (vider). */
    public static void configurerVider(Button btn) {
        if (btn != null) {
            btn.setGraphic(IconeUtils.supprimer());
        }
    }

    // ========== Installation toolbar ==========

    /** Crée un bouton export et l'ajoute à la toolbar (HBox parent du searchField).
     *  Ne fait rien si l'utilisateur n'est pas pharmacien. */
    public static void installerExport(TextField searchField, final Runnable onExporter) {
        if (!SecuriteUtils.estPharmacien()) return;

        Button exportBtn = exporter();
        exportBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                onExporter.run();
            }
        });

        if (searchField.getParent() instanceof HBox) {
            ((HBox) searchField.getParent()).getChildren().add(exportBtn);
        }
    }

    // ========== Modificateur ==========

    /** Ajoute la classe btn-compact au bouton et le retourne pour chaînage. */
    public static Button compact(Button btn) {
        btn.getStyleClass().add("btn-compact");
        return btn;
    }
}
