package com.pharmacie.controller;

import com.pharmacie.controller.service.IUtilisateurService;
import com.pharmacie.controller.service.UtilisateurService;
import com.pharmacie.view.components.DoubleClickRowFactory;
import com.pharmacie.view.dialogs.PasswordResetDialog;
import com.pharmacie.view.dialogs.UtilisateurDialog;
import com.pharmacie.view.components.RoleCell;
import com.pharmacie.exception.DroitsInsuffisantsException;
import com.pharmacie.model.Role;
import com.pharmacie.model.Utilisateur;
import com.pharmacie.util.AlertUtils;
import com.pharmacie.util.ExecutorFactory;
import com.pharmacie.util.Icons;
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
    private IUtilisateurService utilisateurService;
    private com.pharmacie.view.components.StatusBar statusBar;

    private final ExecutorService executor = ExecutorFactory.creerExecutor(1);

    @FXML
    public void initialize() {
        this.utilisateurService = new UtilisateurService();
        this.utilisateursList = FXCollections.observableArrayList();

        setupIcons();
        setupRoleFilter();
        setupTable();
        setupSearch();
        setupExport();
        com.pharmacie.view.components.SearchField.wrap(searchField);

        statusBar = new com.pharmacie.view.components.StatusBar();
        if (tableView.getParent() instanceof javafx.scene.layout.VBox) {
            ((javafx.scene.layout.VBox) tableView.getParent()).getChildren().add(statusBar);
        }

        loadData();
    }

    private void setupIcons() {
        Icons.setupCrudIcons(addBtn, editBtn, deleteBtn, refreshBtn);
    }

    private void setupRoleFilter() {
        roleFilter.getItems().addAll("Tous", "Pharmacien", "Préparateur");
        roleFilter.setValue("Tous");
        roleFilter.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                applyFilters();
            }
        });
    }

    private void setupTable() {
        TableViewHelper.configureNoReorder(tableView);

        idCol.setCellValueFactory(new PropertyValueFactory<Utilisateur, Integer>("id"));
        loginCol.setCellValueFactory(new PropertyValueFactory<Utilisateur, String>("login"));
        prenomCol.setCellValueFactory(new PropertyValueFactory<Utilisateur, String>("prenom"));
        nomCol.setCellValueFactory(new PropertyValueFactory<Utilisateur, String>("nom"));
        roleCol.setCellValueFactory(new PropertyValueFactory<Utilisateur, String>("role"));

        roleCol.setCellFactory(RoleCell.factory());

        tableView.setRowFactory(new DoubleClickRowFactory<Utilisateur>(new DoubleClickRowFactory.RowAction<Utilisateur>() {
            @Override
            public void execute(Utilisateur item) {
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
                handleExportPDF();
            }
        });
        if (!com.pharmacie.util.SecurityUtils.isPharmacien()) {
            exportItem.setVisible(false);
        }
        contextMenu.getItems().addAll(editItem, deleteItem, new javafx.scene.control.SeparatorMenuItem(), exportItem, refreshItem);
        if (!com.pharmacie.util.SecurityUtils.isPharmacien()) {
            editItem.setVisible(false);
            deleteItem.setVisible(false);
        }
        tableView.setContextMenu(contextMenu);
    }

    private void setupSearch() {
        searchField.textProperty().addListener(new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> obs, String old, String newVal) {
                applyFilters();
            }
        });
    }

    private void loadData() {
        tableView.setPlaceholder(com.pharmacie.view.components.EmptyState.loading());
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
                                tableView.setPlaceholder(com.pharmacie.view.components.EmptyState.noData("utilisateur"));
                            }
                            if (statusBar != null) {
                                statusBar.updateCount(utilisateursList.size(), utilisateursList.size());
                            }
                            applyFilters();
                        }
                    });
                } catch (final SQLException e) {
                    Platform.runLater(new Runnable() {
                        public void run() {
                            AlertUtils.showError("Erreur de chargement", "Impossible de charger les utilisateurs: " + e.getMessage());
                        }
                    });
                }
            }
        });
    }

    private void applyFilters() {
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
            statusBar.updateCount(filteredList.size(), utilisateursList.size());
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
                                loadData();
                                AlertUtils.showSuccess("Utilisateur créé avec succès!");
                            }
                        });
                    } catch (final DroitsInsuffisantsException e) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                setToolbarDisabled(false);
                                AlertUtils.showWarning("Droits insuffisants", e.getMessage());
                            }
                        });
                    } catch (final SQLException e) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                setToolbarDisabled(false);
                                AlertUtils.showError("Erreur", "Impossible de créer l'utilisateur: " + e.getMessage());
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
            AlertUtils.showWarning("Sélection requise", "Veuillez sélectionner un utilisateur à modifier.");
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
                                loadData();
                                AlertUtils.showSuccess("Utilisateur modifié avec succès!");
                            }
                        });
                    } catch (final DroitsInsuffisantsException e) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                setToolbarDisabled(false);
                                AlertUtils.showWarning("Droits insuffisants", e.getMessage());
                            }
                        });
                    } catch (final SQLException e) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                setToolbarDisabled(false);
                                AlertUtils.showError("Erreur", "Impossible de modifier l'utilisateur: " + e.getMessage());
                            }
                        });
                    }
                }
            });
        }
    }

    @FXML
    private void handleResetPassword() {
        Utilisateur selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtils.showWarning("Sélection requise", "Veuillez sélectionner un utilisateur.");
            return;
        }

        PasswordResetDialog dialog = new PasswordResetDialog(selected.getLogin());

        Optional<String> result = dialog.showAndWait();
        if (result.isPresent()) {
            final String newPassword = result.get();
            if (newPassword.trim().isEmpty()) {
                AlertUtils.showWarning("Mot de passe invalide", "Le mot de passe ne peut pas être vide.");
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
                                AlertUtils.showSuccess("Mot de passe réinitialisé avec succès!");
                            }
                        });
                    } catch (final DroitsInsuffisantsException e) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                setToolbarDisabled(false);
                                AlertUtils.showWarning("Droits insuffisants", e.getMessage());
                            }
                        });
                    } catch (final SQLException e) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                setToolbarDisabled(false);
                                AlertUtils.showError("Erreur", "Impossible de réinitialiser le mot de passe: " + e.getMessage());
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
            AlertUtils.showWarning("Sélection requise", "Veuillez sélectionner un utilisateur à supprimer.");
            return;
        }
        boolean confirm = AlertUtils.showConfirm(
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
                                loadData();
                                AlertUtils.showSuccess("Utilisateur supprimé!");
                            }
                        });
                    } catch (final DroitsInsuffisantsException e) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                setToolbarDisabled(false);
                                AlertUtils.showWarning("Droits insuffisants", e.getMessage());
                            }
                        });
                    } catch (final IllegalArgumentException e) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                setToolbarDisabled(false);
                                AlertUtils.showWarning("Suppression impossible", e.getMessage());
                            }
                        });
                    } catch (final SQLException e) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                setToolbarDisabled(false);
                                AlertUtils.showError("Erreur", "Impossible de supprimer l'utilisateur: " + e.getMessage());
                            }
                        });
                    }
                }
            });
        }
    }

    @FXML
    private void handleActualiser() {
        loadData();
    }

    /**
     * Configure le bouton d'export PDF dans la barre d'outils (Pharmacien uniquement).
     */
    private void setupExport() {
        if (!com.pharmacie.util.SecurityUtils.isPharmacien()) return;

        Button exportBtn = new Button("Exporter PDF");
        exportBtn.setGraphic(Icons.download());
        exportBtn.getStyleClass().add("btn-compact");
        exportBtn.setOnAction(new javafx.event.EventHandler<javafx.event.ActionEvent>() {
            @Override
            public void handle(javafx.event.ActionEvent e) {
                handleExportPDF();
            }
        });

        // Ajouter a la barre d'outils (le HBox parent du champ de recherche)
        if (searchField.getParent() instanceof javafx.scene.layout.HBox) {
            javafx.scene.layout.HBox toolbar = (javafx.scene.layout.HBox) searchField.getParent();
            toolbar.getChildren().add(exportBtn);
        }
    }

    /**
     * Exporte les utilisateurs visibles en PDF.
     */
    private void handleExportPDF() {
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
            com.pharmacie.util.PdfExporter.exporterTable("Utilisateurs", colonnes, lignes, fichier, utilisateursList.size());
            AlertUtils.showSuccess("Export PDF g\u00e9n\u00e9r\u00e9 : " + fichier.getName());
        } catch (Exception ex) {
            AlertUtils.showError("Erreur d'export", ex.getMessage());
        }
    }
}
