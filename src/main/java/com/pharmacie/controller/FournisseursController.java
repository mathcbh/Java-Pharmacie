package com.pharmacie.controller;

import com.pharmacie.controller.service.FournisseurService;
import com.pharmacie.exception.DroitsInsuffisantsException;
import com.pharmacie.exception.EnregistrementsLiesException;
import com.pharmacie.model.Fournisseur;
import com.pharmacie.util.AlertUtils;
import com.pharmacie.util.Icons;
import com.pharmacie.util.TableViewHelper;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.application.Platform;
import javafx.scene.layout.GridPane;
import javafx.util.Callback;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.function.Predicate;

/**
 * Contrôleur pour la gestion des fournisseurs (Pharmacien seulement).
 */
public class FournisseursController {

    @FXML private TextField searchField;
    @FXML private Button addBtn;
    @FXML private Button editBtn;
    @FXML private Button deleteBtn;
    @FXML private Button refreshBtn;
    @FXML private TableView<Fournisseur> tableView;
    @FXML private TableColumn<Fournisseur, Integer> idCol;
    @FXML private TableColumn<Fournisseur, String> nomCol;
    @FXML private TableColumn<Fournisseur, String> contactCol;
    @FXML private TableColumn<Fournisseur, String> adresseCol;

    private ObservableList<Fournisseur> fournisseursList;
    private FilteredList<Fournisseur> filteredList;
    private FournisseurService fournisseurService;

    private final ExecutorService executor = Executors.newFixedThreadPool(1, new ThreadFactory() {
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r);
            t.setDaemon(true);
            return t;
        }
    });

    @FXML
    public void initialize() {
        this.fournisseurService = new FournisseurService();
        this.fournisseursList = FXCollections.observableArrayList();

        setupIcons();
        setupTable();
        setupSearch();
        loadData();
    }

    private void setupIcons() {
        if (addBtn != null) {
            addBtn.setGraphic(Icons.add());
        }
        if (editBtn != null) {
            editBtn.setGraphic(Icons.edit());
        }
        if (deleteBtn != null) {
            deleteBtn.setGraphic(Icons.delete());
        }
        if (refreshBtn != null) {
            refreshBtn.setGraphic(Icons.refresh());
        }
    }

    private void setupTable() {
        TableViewHelper.configureNoReorder(tableView);

        idCol.setCellValueFactory(new PropertyValueFactory<Fournisseur, Integer>("id"));
        nomCol.setCellValueFactory(new PropertyValueFactory<Fournisseur, String>("nom"));
        contactCol.setCellValueFactory(new PropertyValueFactory<Fournisseur, String>("contact"));
        adresseCol.setCellValueFactory(new PropertyValueFactory<Fournisseur, String>("adresse"));

        // Double-click to edit
        tableView.setRowFactory(new Callback<TableView<Fournisseur>, TableRow<Fournisseur>>() {
            @Override
            public TableRow<Fournisseur> call(TableView<Fournisseur> tv) {
                final TableRow<Fournisseur> row = new TableRow<Fournisseur>();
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
                filterTable(newVal);
            }
        });
    }

    private void loadData() {
        executor.execute(new Runnable() {
            public void run() {
                try {
                    final List<Fournisseur> fournisseurs = fournisseurService.listerFournisseurs();
                    Platform.runLater(new Runnable() {
                        public void run() {
                            fournisseursList.clear();
                            fournisseursList.addAll(fournisseurs);
                            filteredList = new FilteredList<Fournisseur>(fournisseursList, new Predicate<Fournisseur>() {
                                @Override
                                public boolean test(Fournisseur p) {
                                    return true;
                                }
                            });
                            tableView.setItems(filteredList);
                        }
                    });
                } catch (final SQLException e) {
                    Platform.runLater(new Runnable() {
                        public void run() {
                            AlertUtils.showError("Erreur de chargement", "Impossible de charger les fournisseurs: " + e.getMessage());
                        }
                    });
                }
            }
        });
    }

    private void filterTable(final String search) {
        if (filteredList == null) {
            return;
        }

        filteredList.setPredicate(new Predicate<Fournisseur>() {
            @Override
            public boolean test(Fournisseur fournisseur) {
                if (search == null || search.isEmpty()) {
                    return true;
                }

                String lowerSearch = search.toLowerCase();
                return fournisseur.getNom().toLowerCase().contains(lowerSearch)
                    || fournisseur.getContact().toLowerCase().contains(lowerSearch)
                    || fournisseur.getAdresse().toLowerCase().contains(lowerSearch);
            }
        });
    }

    @FXML
    private void handleAjouter() {
        FournisseurDialog dialog = new FournisseurDialog(null);
        Optional<Fournisseur> result = dialog.showAndWait();

        if (result.isPresent()) {
            final Fournisseur fournisseur = result.get();
            addBtn.setDisable(true);
            executor.execute(new Runnable() {
                public void run() {
                    try {
                        fournisseurService.creerFournisseur(fournisseur);
                        Platform.runLater(new Runnable() {
                            public void run() {
                                addBtn.setDisable(false);
                                loadData();
                                AlertUtils.showSuccess("Fournisseur ajouté avec succès!");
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
                                AlertUtils.showError("Erreur", "Impossible d'ajouter le fournisseur: " + e.getMessage());
                            }
                        });
                    }
                }
            });
        }
    }

    @FXML
    private void handleModifier() {
        Fournisseur selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtils.showWarning("Sélection requise", "Veuillez sélectionner un fournisseur à modifier.");
            return;
        }

        FournisseurDialog dialog = new FournisseurDialog(selected);
        Optional<Fournisseur> result = dialog.showAndWait();

        if (result.isPresent()) {
            final Fournisseur fournisseur = result.get();
            editBtn.setDisable(true);
            executor.execute(new Runnable() {
                public void run() {
                    try {
                        fournisseurService.modifierFournisseur(fournisseur);
                        Platform.runLater(new Runnable() {
                            public void run() {
                                editBtn.setDisable(false);
                                loadData();
                                AlertUtils.showSuccess("Fournisseur modifié avec succès!");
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
                                AlertUtils.showError("Erreur", "Impossible de modifier le fournisseur: " + e.getMessage());
                            }
                        });
                    }
                }
            });
        }
    }

    @FXML
    private void handleSupprimer() {
        Fournisseur selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtils.showWarning("Sélection requise", "Veuillez sélectionner un fournisseur à supprimer.");
            return;
        }
        boolean confirm = AlertUtils.showConfirm(
                "Supprimer le fournisseur?",
                "Voulez-vous vraiment supprimer \"" + selected.getNom() + "\"?"
        );
        if (confirm) {
            final int fournisseurId = selected.getId();
            deleteBtn.setDisable(true);
            executor.execute(new Runnable() {
                public void run() {
                    try {
                        fournisseurService.supprimerFournisseur(fournisseurId);
                        Platform.runLater(new Runnable() {
                            public void run() {
                                deleteBtn.setDisable(false);
                                loadData();
                                AlertUtils.showSuccess("Fournisseur supprimé!");
                            }
                        });
                    } catch (final DroitsInsuffisantsException e) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                deleteBtn.setDisable(false);
                                AlertUtils.showWarning("Droits insuffisants", e.getMessage());
                            }
                        });
                    } catch (final EnregistrementsLiesException e) {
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
                                AlertUtils.showError("Erreur", "Impossible de supprimer le fournisseur: " + e.getMessage());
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

    // ==================== DIALOG INNER CLASS ====================

    private static class FournisseurDialog extends Dialog<Fournisseur> {

        private static final String APP_CSS = "/css/dashboard.css";

        private TextField nomField;
        private TextField contactField;
        private TextField adresseField;

        private Fournisseur fournisseur;

        public FournisseurDialog(Fournisseur fournisseur) {
            this.fournisseur = fournisseur;

            setTitle(fournisseur == null ? "Ajouter un fournisseur" : "Modifier le fournisseur");
            setHeaderText(fournisseur == null ? "Nouveau fournisseur" : "Modification de " + fournisseur.getNom());

            try {
                getDialogPane().getStylesheets().add(FournisseurDialog.class.getResource(APP_CSS).toExternalForm());
            } catch (Exception e) {
                // Ignore
            }

            final ButtonType saveButtonType = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
            getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

            GridPane grid = new GridPane();
            grid.setHgap(15);
            grid.setVgap(15);
            grid.setPadding(new Insets(20));

            nomField = new TextField();
            nomField.setPromptText("Nom du fournisseur");
            nomField.setPrefWidth(300);

            contactField = new TextField();
            contactField.setPromptText("Téléphone, email...");

            adresseField = new TextField();
            adresseField.setPromptText("Adresse postale");

            // Fill fields if editing
            if (fournisseur != null) {
                nomField.setText(fournisseur.getNom());
                contactField.setText(fournisseur.getContact());
                adresseField.setText(fournisseur.getAdresse());
            }

            grid.add(new Label("Nom *"), 0, 0);
            grid.add(nomField, 1, 0);
            grid.add(new Label("Contact *"), 0, 1);
            grid.add(contactField, 1, 1);
            grid.add(new Label("Adresse *"), 0, 2);
            grid.add(adresseField, 1, 2);

            getDialogPane().setContent(grid);

            // Validation
            final Button saveButton = (Button) getDialogPane().lookupButton(saveButtonType);
            saveButton.setDisable(true);

            ChangeListener<String> validationListener = new ChangeListener<String>() {
                @Override
                public void changed(ObservableValue<? extends String> obs, String old, String newVal) {
                    validateForm(saveButton);
                }
            };

            nomField.textProperty().addListener(validationListener);
            contactField.textProperty().addListener(validationListener);
            adresseField.textProperty().addListener(validationListener);

            validateForm(saveButton);

            setResultConverter(new Callback<ButtonType, Fournisseur>() {
                @Override
                public Fournisseur call(ButtonType dialogButton) {
                    if (dialogButton == saveButtonType) {
                        return createFournisseur();
                    }
                    return null;
                }
            });
        }

        private void validateForm(Button saveButton) {
            boolean valid = !nomField.getText().trim().isEmpty()
                && !contactField.getText().trim().isEmpty()
                && !adresseField.getText().trim().isEmpty();

            saveButton.setDisable(!valid);
        }

        private Fournisseur createFournisseur() {
            Fournisseur f = new Fournisseur();
            if (fournisseur != null) {
                f.setId(fournisseur.getId());
            }
            f.setNom(nomField.getText().trim());
            f.setContact(contactField.getText().trim());
            f.setAdresse(adresseField.getText().trim());
            return f;
        }
    }
}
