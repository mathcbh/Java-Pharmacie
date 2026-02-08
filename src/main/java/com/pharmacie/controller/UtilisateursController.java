package com.pharmacie.controller;

import com.pharmacie.controller.service.UtilisateurService;
import com.pharmacie.view.dialogs.UtilisateurDialog;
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
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.application.Platform;
import javafx.util.Callback;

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

    private final ExecutorService executor = ExecutorFactory.creerExecutor(1);

    @FXML
    public void initialize() {
        this.utilisateurService = new UtilisateurService();
        this.utilisateursList = FXCollections.observableArrayList();

        setupIcons();
        setupRoleFilter();
        setupTable();
        setupSearch();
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

        roleCol.setCellFactory(new Callback<TableColumn<Utilisateur, String>, TableCell<Utilisateur, String>>() {
            @Override
            public TableCell<Utilisateur, String> call(TableColumn<Utilisateur, String> col) {
                return new TableCell<Utilisateur, String>() {
                    @Override
                    protected void updateItem(String item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || item == null) {
                            setText(null);
                            setStyle("");
                        } else {
                            setText(item);
                            if (Role.PHARMACIEN.name().equals(item)) {
                                setStyle("-fx-text-fill: #667eea; -fx-font-weight: bold;");
                            } else {
                                setStyle("-fx-text-fill: #27ae60;");
                            }
                        }
                    }
                };
            }
        });

        // Double-click to edit
        tableView.setRowFactory(new Callback<TableView<Utilisateur>, TableRow<Utilisateur>>() {
            @Override
            public TableRow<Utilisateur> call(TableView<Utilisateur> tv) {
                final TableRow<Utilisateur> row = new TableRow<Utilisateur>();
                row.setOnMouseClicked(new EventHandler<MouseEvent>() {
                    @Override
                    public void handle(MouseEvent event) {
                        if (event.getClickCount() == 2 && !row.isEmpty()) {
                            handleModifier();
                        }
                    }
                });
                return row;
            }
        });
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
    }

    @FXML
    private void handleAjouter() {
        UtilisateurDialog dialog = new UtilisateurDialog(null);
        Optional<Utilisateur> result = dialog.showAndWait();

        if (result.isPresent()) {
            final Utilisateur utilisateur = result.get();
            addBtn.setDisable(true);
            executor.execute(new Runnable() {
                public void run() {
                    try {
                        utilisateurService.creerUtilisateur(utilisateur);
                        Platform.runLater(new Runnable() {
                            public void run() {
                                addBtn.setDisable(false);
                                loadData();
                                AlertUtils.showSuccess("Utilisateur créé avec succès!");
                            }
                        });
                    } catch (final DroitsInsuffisantsException e) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                addBtn.setDisable(false);
                                AlertUtils.showWarning("Droits insuffisants", e.getMessage());
                            }
                        });
                    } catch (final SQLException e) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                addBtn.setDisable(false);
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
            editBtn.setDisable(true);
            executor.execute(new Runnable() {
                public void run() {
                    try {
                        utilisateurService.modifierUtilisateur(utilisateur);
                        Platform.runLater(new Runnable() {
                            public void run() {
                                editBtn.setDisable(false);
                                loadData();
                                AlertUtils.showSuccess("Utilisateur modifié avec succès!");
                            }
                        });
                    } catch (final DroitsInsuffisantsException e) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                editBtn.setDisable(false);
                                AlertUtils.showWarning("Droits insuffisants", e.getMessage());
                            }
                        });
                    } catch (final SQLException e) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                editBtn.setDisable(false);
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

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Réinitialiser le mot de passe");
        dialog.setHeaderText("Nouveau mot de passe pour " + selected.getLogin());
        dialog.setContentText("Mot de passe:");

        Optional<String> result = dialog.showAndWait();
        if (result.isPresent()) {
            final String newPassword = result.get();
            if (newPassword.trim().isEmpty()) {
                AlertUtils.showWarning("Mot de passe invalide", "Le mot de passe ne peut pas être vide.");
                return;
            }

            final int utilisateurId = selected.getId();
            resetPwdBtn.setDisable(true);
            executor.execute(new Runnable() {
                public void run() {
                    try {
                        utilisateurService.reinitialiserMotDePasse(utilisateurId, newPassword);
                        Platform.runLater(new Runnable() {
                            public void run() {
                                resetPwdBtn.setDisable(false);
                                AlertUtils.showSuccess("Mot de passe réinitialisé avec succès!");
                            }
                        });
                    } catch (final DroitsInsuffisantsException e) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                resetPwdBtn.setDisable(false);
                                AlertUtils.showWarning("Droits insuffisants", e.getMessage());
                            }
                        });
                    } catch (final SQLException e) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                resetPwdBtn.setDisable(false);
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
            deleteBtn.setDisable(true);
            executor.execute(new Runnable() {
                public void run() {
                    try {
                        utilisateurService.supprimerUtilisateur(utilisateurId);
                        Platform.runLater(new Runnable() {
                            public void run() {
                                deleteBtn.setDisable(false);
                                loadData();
                                AlertUtils.showSuccess("Utilisateur supprimé!");
                            }
                        });
                    } catch (final DroitsInsuffisantsException e) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                deleteBtn.setDisable(false);
                                AlertUtils.showWarning("Droits insuffisants", e.getMessage());
                            }
                        });
                    } catch (final IllegalArgumentException e) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                deleteBtn.setDisable(false);
                                AlertUtils.showWarning("Suppression impossible", e.getMessage());
                            }
                        });
                    } catch (final SQLException e) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                deleteBtn.setDisable(false);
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
}
