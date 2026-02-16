package com.pharmacie.controller;

import com.pharmacie.controller.service.UtilisateurService;
import com.pharmacie.view.components.DoubleClickRowFactory;
import com.pharmacie.view.dialogs.PasswordResetDialog;
import com.pharmacie.view.dialogs.UtilisateurDialog;
import com.pharmacie.view.components.RoleCell;
import com.pharmacie.exception.DroitsInsuffisantsException;
import com.pharmacie.model.Role;
import com.pharmacie.model.Utilisateur;
import com.pharmacie.util.AlerteUtils;
import com.pharmacie.util.ExecutorFactory;
import com.pharmacie.util.IconeUtils;
import com.pharmacie.util.TableViewHelper;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.application.Platform;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.function.Predicate;

/**
 * Contrôleur pour la gestion des utilisateurs (Pharmacien seulement).
 */
public class UtilisateursController {

    @FXML private TextField searchField;
    @FXML private ComboBox<String> roleFilter;
    @FXML private Button addBtn;
    @FXML private Button editBtn;
    @FXML private Button resetPwdBtn;
    @FXML private Button deleteBtn;
    @FXML private Button refreshBtn;
    @FXML private TableView<Utilisateur> tableView;
    @FXML private TableColumn<Utilisateur, Integer> idCol;
    @FXML private TableColumn<Utilisateur, String> loginCol;
    @FXML private TableColumn<Utilisateur, String> prenomCol;
    @FXML private TableColumn<Utilisateur, String> nomCol;
    @FXML private TableColumn<Utilisateur, String> roleCol;

    private ObservableList<Utilisateur> utilisateursList;
    private FilteredList<Utilisateur> filteredList;
    private UtilisateurService utilisateurService;
    private com.pharmacie.view.components.StatusBar statusBar;

    private final ExecutorService executor = ExecutorFactory.creerExecutor(1);

    @FXML
    public void initialize() {
        this.utilisateurService = new UtilisateurService();
        this.utilisateursList = FXCollections.observableArrayList();

        configurerIcones();
        configurerFiltreRole();
        configurerTable();
        configurerRecherche();
        configurerExport();
        com.pharmacie.view.components.SearchField.encapsuler(searchField);

        statusBar = new com.pharmacie.view.components.StatusBar();
        if (tableView.getParent() instanceof javafx.scene.layout.VBox) {
            ((javafx.scene.layout.VBox) tableView.getParent()).getChildren().add(statusBar);
        }

        chargerDonnees();
    }

    private void configurerIcones() {
        IconeUtils.configurerIconesCrud(addBtn, editBtn, deleteBtn, refreshBtn);
    }

    private void configurerFiltreRole() {
        roleFilter.getItems().addAll("Tous", "Pharmacien", "Préparateur");
        roleFilter.setValue("Tous");
        roleFilter.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                appliquerFiltres();
            }
        });
    }

    private void configurerTable() {
        TableViewHelper.configurerSansReordonnancement(tableView);

        idCol.setCellValueFactory(new PropertyValueFactory<Utilisateur, Integer>("id"));
        loginCol.setCellValueFactory(new PropertyValueFactory<Utilisateur, String>("login"));
        prenomCol.setCellValueFactory(new PropertyValueFactory<Utilisateur, String>("prenom"));
        nomCol.setCellValueFactory(new PropertyValueFactory<Utilisateur, String>("nom"));
        roleCol.setCellValueFactory(new PropertyValueFactory<Utilisateur, String>("role"));

        roleCol.setCellFactory(RoleCell.fabrique());

        tableView.setRowFactory(new DoubleClickRowFactory<Utilisateur>(new DoubleClickRowFactory.ActionLigne<Utilisateur>() {
            @Override
            public void executer(Utilisateur item) {
                handleModifier();
            }
        }));

        final javafx.scene.control.ContextMenu contextMenu = new javafx.scene.control.ContextMenu();
        javafx.scene.control.MenuItem editItem = new javafx.scene.control.MenuItem("Modifier");
        editItem.setOnAction(new javafx.event.EventHandler<javafx.event.ActionEvent>() {
            @Override
            public void handle(javafx.event.ActionEvent e) {
                handleModifier();
            }
        });
        javafx.scene.control.MenuItem deleteItem = new javafx.scene.control.MenuItem("Supprimer");
        deleteItem.setOnAction(new javafx.event.EventHandler<javafx.event.ActionEvent>() {
            @Override
            public void handle(javafx.event.ActionEvent e) {
                handleSupprimer();
            }
        });
        javafx.scene.control.MenuItem refreshItem = new javafx.scene.control.MenuItem("Actualiser");
        refreshItem.setOnAction(new javafx.event.EventHandler<javafx.event.ActionEvent>() {
            @Override
            public void handle(javafx.event.ActionEvent e) {
                handleActualiser();
            }
        });
        javafx.scene.control.MenuItem exportItem = new javafx.scene.control.MenuItem("Exporter PDF");
        exportItem.setOnAction(new javafx.event.EventHandler<javafx.event.ActionEvent>() {
            @Override
            public void handle(javafx.event.ActionEvent e) {
                handleExporterPDF();
            }
        });
        if (!com.pharmacie.util.SecuriteUtils.estPharmacien()) {
            exportItem.setVisible(false);
        }
        contextMenu.getItems().addAll(editItem, deleteItem, new javafx.scene.control.SeparatorMenuItem(), exportItem, refreshItem);
        if (!com.pharmacie.util.SecuriteUtils.estPharmacien()) {
            editItem.setVisible(false);
            deleteItem.setVisible(false);
        }
        tableView.setContextMenu(contextMenu);
    }

    private void configurerRecherche() {
        searchField.textProperty().addListener(new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> obs, String old, String newVal) {
                appliquerFiltres();
            }
        });
    }

    private void chargerDonnees() {
        tableView.setPlaceholder(com.pharmacie.view.components.EmptyState.chargement());
        executor.execute(new Runnable() {
            public void run() {
                try {
                    final List<Utilisateur> utilisateurs = utilisateurService.listerUtilisateurs();
                    Platform.runLater(new Runnable() {
                        public void run() {
                            utilisateursList.clear();
                            utilisateursList.addAll(utilisateurs);
                            filteredList = new FilteredList<Utilisateur>(utilisateursList, new Predicate<Utilisateur>() {
                                @Override
                                public boolean test(Utilisateur p) {
                                    return true;
                                }
                            });
                            tableView.setItems(filteredList);
                            if (utilisateursList.isEmpty()) {
                                tableView.setPlaceholder(com.pharmacie.view.components.EmptyState.aucuneDonnee("utilisateur"));
                            }
                            if (statusBar != null) {
                                statusBar.mettreAJourCompteur(utilisateursList.size(), utilisateursList.size());
                            }
                            appliquerFiltres();
                        }
                    });
                } catch (final SQLException e) {
                    Platform.runLater(new Runnable() {
                        public void run() {
                            AlerteUtils.afficherErreur("Erreur de chargement", "Impossible de charger les utilisateurs: " + e.getMessage());
                        }
                    });
                }
            }
        });
    }

    private void appliquerFiltres() {
        if (filteredList == null) {
            return;
        }

        final String search = searchField.getText();
        final String role = roleFilter.getValue();

        filteredList.setPredicate(new Predicate<Utilisateur>() {
            @Override
            public boolean test(Utilisateur utilisateur) {
                // Search filter
                boolean matchesSearch = true;
                if (search != null && !search.isEmpty()) {
                    String lowerSearch = search.toLowerCase();
                    matchesSearch = utilisateur.getLogin().toLowerCase().contains(lowerSearch)
                        || utilisateur.getNom().toLowerCase().contains(lowerSearch)
                        || utilisateur.getPrenom().toLowerCase().contains(lowerSearch);
                }

                // Role filter
                boolean matchesRole = true;
                if (role != null && !"Tous".equals(role)) {
                    if ("Pharmacien".equals(role)) {
                        matchesRole = Role.PHARMACIEN.name().equals(utilisateur.getRole());
                    } else if ("Préparateur".equals(role)) {
                        matchesRole = Role.PREPARATEUR.name().equals(utilisateur.getRole());
                    }
                }

                return matchesSearch && matchesRole;
            }
        });

        if (statusBar != null && filteredList != null) {
            statusBar.mettreAJourCompteur(filteredList.size(), utilisateursList.size());
        }

        if (filteredList.isEmpty()) {
            if (utilisateursList.isEmpty()) {
                tableView.setPlaceholder(com.pharmacie.view.components.EmptyState.aucuneDonnee("utilisateur"));
            } else {
                String terme = (search != null && !search.isEmpty()) ? search : role;
                tableView.setPlaceholder(com.pharmacie.view.components.EmptyState.aucunResultat(terme != null ? terme : ""));
            }
        }
    }

    private void setToolbarDisabled(boolean disabled) {
        addBtn.setDisable(disabled);
        editBtn.setDisable(disabled);
        resetPwdBtn.setDisable(disabled);
        deleteBtn.setDisable(disabled);
        refreshBtn.setDisable(disabled);
    }

    @FXML
    private void handleAjouter() {
        UtilisateurDialog dialog = new UtilisateurDialog(null);
        Optional<Utilisateur> result = dialog.showAndWait();

        if (result.isPresent()) {
            final Utilisateur utilisateur = result.get();
            setToolbarDisabled(true);
            executor.execute(new Runnable() {
                public void run() {
                    try {
                        utilisateurService.creerUtilisateur(utilisateur);
                        Platform.runLater(new Runnable() {
                            public void run() {
                                setToolbarDisabled(false);
                                chargerDonnees();
                                AlerteUtils.afficherSucces("Utilisateur créé avec succès!");
                            }
                        });
                    } catch (final DroitsInsuffisantsException e) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                setToolbarDisabled(false);
                                AlerteUtils.afficherAvertissement("Droits insuffisants", e.getMessage());
                            }
                        });
                    } catch (final SQLException e) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                setToolbarDisabled(false);
                                AlerteUtils.afficherErreur("Erreur", "Impossible de créer l'utilisateur: " + e.getMessage());
                            }
                        });
                    }
                }
            });
        }
    }

    @FXML
    private void handleModifier() {
        Utilisateur selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlerteUtils.afficherAvertissement("Sélection requise", "Veuillez sélectionner un utilisateur à modifier.");
            return;
        }

        UtilisateurDialog dialog = new UtilisateurDialog(selected);
        Optional<Utilisateur> result = dialog.showAndWait();

        if (result.isPresent()) {
            final Utilisateur utilisateur = result.get();
            setToolbarDisabled(true);
            executor.execute(new Runnable() {
                public void run() {
                    try {
                        utilisateurService.modifierUtilisateur(utilisateur);
                        Platform.runLater(new Runnable() {
                            public void run() {
                                setToolbarDisabled(false);
                                chargerDonnees();
                                AlerteUtils.afficherSucces("Utilisateur modifié avec succès!");
                            }
                        });
                    } catch (final DroitsInsuffisantsException e) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                setToolbarDisabled(false);
                                AlerteUtils.afficherAvertissement("Droits insuffisants", e.getMessage());
                            }
                        });
                    } catch (final SQLException e) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                setToolbarDisabled(false);
                                AlerteUtils.afficherErreur("Erreur", "Impossible de modifier l'utilisateur: " + e.getMessage());
                            }
                        });
                    }
                }
            });
        }
    }

    @FXML
    private void handleReinitialiserMotDePasse() {
        Utilisateur selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlerteUtils.afficherAvertissement("Sélection requise", "Veuillez sélectionner un utilisateur.");
            return;
        }

        PasswordResetDialog dialog = new PasswordResetDialog(selected.getLogin());

        Optional<String> result = dialog.showAndWait();
        if (result.isPresent()) {
            final String newPassword = result.get();
            if (newPassword.trim().isEmpty()) {
                AlerteUtils.afficherAvertissement("Mot de passe invalide", "Le mot de passe ne peut pas être vide.");
                return;
            }

            final int utilisateurId = selected.getId();
            setToolbarDisabled(true);
            executor.execute(new Runnable() {
                public void run() {
                    try {
                        utilisateurService.reinitialiserMotDePasse(utilisateurId, newPassword);
                        Platform.runLater(new Runnable() {
                            public void run() {
                                setToolbarDisabled(false);
                                AlerteUtils.afficherSucces("Mot de passe réinitialisé avec succès!");
                            }
                        });
                    } catch (final DroitsInsuffisantsException e) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                setToolbarDisabled(false);
                                AlerteUtils.afficherAvertissement("Droits insuffisants", e.getMessage());
                            }
                        });
                    } catch (final SQLException e) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                setToolbarDisabled(false);
                                AlerteUtils.afficherErreur("Erreur", "Impossible de réinitialiser le mot de passe: " + e.getMessage());
                            }
                        });
                    }
                }
            });
        }
    }

    @FXML
    private void handleSupprimer() {
        Utilisateur selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlerteUtils.afficherAvertissement("Sélection requise", "Veuillez sélectionner un utilisateur à supprimer.");
            return;
        }
        boolean confirm = AlerteUtils.confirmer(
                "Supprimer l'utilisateur?",
                "Voulez-vous vraiment supprimer \"" + selected.getLogin() + "\"?"
        );
        if (confirm) {
            final int utilisateurId = selected.getId();
            setToolbarDisabled(true);
            executor.execute(new Runnable() {
                public void run() {
                    try {
                        utilisateurService.supprimerUtilisateur(utilisateurId);
                        Platform.runLater(new Runnable() {
                            public void run() {
                                setToolbarDisabled(false);
                                chargerDonnees();
                                AlerteUtils.afficherSucces("Utilisateur supprimé!");
                            }
                        });
                    } catch (final DroitsInsuffisantsException e) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                setToolbarDisabled(false);
                                AlerteUtils.afficherAvertissement("Droits insuffisants", e.getMessage());
                            }
                        });
                    } catch (final IllegalArgumentException e) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                setToolbarDisabled(false);
                                AlerteUtils.afficherAvertissement("Suppression impossible", e.getMessage());
                            }
                        });
                    } catch (final SQLException e) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                setToolbarDisabled(false);
                                AlerteUtils.afficherErreur("Erreur", "Impossible de supprimer l'utilisateur: " + e.getMessage());
                            }
                        });
                    }
                }
            });
        }
    }

    @FXML
    private void handleActualiser() {
        chargerDonnees();
    }

    private void configurerExport() {
        if (!com.pharmacie.util.SecuriteUtils.estPharmacien()) return;

        Button exportBtn = new Button("Exporter PDF");
        exportBtn.setGraphic(IconeUtils.telecharger());
        exportBtn.getStyleClass().add("btn-compact");
        exportBtn.setOnAction(new javafx.event.EventHandler<javafx.event.ActionEvent>() {
            @Override
            public void handle(javafx.event.ActionEvent e) {
                handleExporterPDF();
            }
        });

        // Ajouter a la barre d'outils (le HBox parent du champ de recherche)
        if (searchField.getParent() instanceof javafx.scene.layout.HBox) {
            javafx.scene.layout.HBox toolbar = (javafx.scene.layout.HBox) searchField.getParent();
            toolbar.getChildren().add(exportBtn);
        }
    }

    private void handleExporterPDF() {
        javafx.stage.FileChooser fc = new javafx.stage.FileChooser();
        fc.setTitle("Exporter les utilisateurs en PDF");
        fc.setInitialFileName("utilisateurs.pdf");
        fc.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("PDF", "*.pdf"));
        java.io.File fichier = fc.showSaveDialog(tableView.getScene().getWindow());
        if (fichier == null) return;

        java.util.List<String> colonnes = java.util.Arrays.asList("ID", "Nom", "Pr\u00e9nom", "Login", "R\u00f4le");
        java.util.List<String[]> lignes = new java.util.ArrayList<String[]>();
        for (Utilisateur u : tableView.getItems()) {
            lignes.add(new String[]{
                String.valueOf(u.getId()),
                u.getNom(),
                u.getPrenom(),
                u.getLogin(),
                u.getRole()
            });
        }
        try {
            com.pharmacie.util.PdfUtils.exporterTable("Utilisateurs", colonnes, lignes, fichier, utilisateursList.size());
            AlerteUtils.afficherSucces("Export PDF g\u00e9n\u00e9r\u00e9 : " + fichier.getName());
        } catch (Exception ex) {
            AlerteUtils.afficherErreur("Erreur d'export", ex.getMessage());
        }
    }
}
