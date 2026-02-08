package com.pharmacie.controller;

import com.pharmacie.controller.service.MedicamentService;
import com.pharmacie.view.dialogs.MedicamentDialog;
import com.pharmacie.exception.DroitsInsuffisantsException;
import com.pharmacie.exception.EnregistrementsLiesException;
import com.pharmacie.model.Medicament;
import com.pharmacie.util.AlertUtils;
import com.pharmacie.util.ExecutorFactory;
import com.pharmacie.util.Icons;
import com.pharmacie.util.SecurityUtils;
import com.pharmacie.util.TableViewHelper;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.application.Platform;
import javafx.event.EventHandler;
import javafx.util.Callback;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.function.Predicate;

/**
 * Contrôleur pour la gestion des médicaments - CRUD complet.
 */
public class MedicamentsController {

    @FXML private TextField searchField;
    @FXML private Button addBtn;
    @FXML private Button editBtn;
    @FXML private Button deleteBtn;
    @FXML private Button refreshBtn;
    @FXML private TableView<Medicament> tableView;
    @FXML private TableColumn<Medicament, Integer> idCol;
    @FXML private TableColumn<Medicament, String> nomCol;
    @FXML private TableColumn<Medicament, String> principeCol;
    @FXML private TableColumn<Medicament, String> formeCol;
    @FXML private TableColumn<Medicament, String> dosageCol;
    @FXML private TableColumn<Medicament, String> prixCol;
    @FXML private TableColumn<Medicament, String> ordonnanceCol;

    private ObservableList<Medicament> medicamentsList;
    private FilteredList<Medicament> filteredList;
    private MedicamentService medicamentService;

    private final ExecutorService executor = ExecutorFactory.creerExecutor(1);

    @FXML
    public void initialize() {
        this.medicamentService = new MedicamentService();
        this.medicamentsList = FXCollections.observableArrayList();

        setupIcons();
        setupTable();
        setupSearch();
        setupPermissions();
        loadData();
    }

    private void setupIcons() {
        Icons.setupCrudIcons(addBtn, editBtn, deleteBtn, refreshBtn);
    }

    private void setupPermissions() {
        if (!SecurityUtils.isPharmacien()) {
            addBtn.setVisible(false);
            addBtn.setManaged(false);
            editBtn.setVisible(false);
            editBtn.setManaged(false);
            deleteBtn.setVisible(false);
            deleteBtn.setManaged(false);
        }
    }

    private void setupTable() {
        TableViewHelper.configureNoReorder(tableView);

        idCol.setCellValueFactory(new PropertyValueFactory<Medicament, Integer>("id"));
        nomCol.setCellValueFactory(new PropertyValueFactory<Medicament, String>("nomCommercial"));
        principeCol.setCellValueFactory(new PropertyValueFactory<Medicament, String>("principeActif"));
        formeCol.setCellValueFactory(new PropertyValueFactory<Medicament, String>("formeGalenique"));
        dosageCol.setCellValueFactory(new PropertyValueFactory<Medicament, String>("dosage"));

        prixCol.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<Medicament, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<Medicament, String> cellData) {
                return new SimpleStringProperty(String.format("%.2f €", cellData.getValue().getPrixPublic()));
            }
        });

        ordonnanceCol.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<Medicament, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<Medicament, String> cellData) {
                return new SimpleStringProperty(cellData.getValue().isNecessiteOrdonnance() ? "Oui" : "Non");
            }
        });

        // Double-click to edit
        tableView.setRowFactory(new Callback<TableView<Medicament>, TableRow<Medicament>>() {
            @Override
            public TableRow<Medicament> call(TableView<Medicament> tv) {
                final TableRow<Medicament> row = new TableRow<Medicament>();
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
                    final List<Medicament> medicaments = medicamentService.listerMedicaments();
                    Platform.runLater(new Runnable() {
                        public void run() {
                            medicamentsList.clear();
                            medicamentsList.addAll(medicaments);
                            filteredList = new FilteredList<Medicament>(medicamentsList, new Predicate<Medicament>() {
                                @Override
                                public boolean test(Medicament p) {
                                    return true;
                                }
                            });
                            tableView.setItems(filteredList);
                        }
                    });
                } catch (final SQLException e) {
                    Platform.runLater(new Runnable() {
                        public void run() {
                            AlertUtils.showError("Erreur de chargement", "Impossible de charger les médicaments: " + e.getMessage());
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

        filteredList.setPredicate(new Predicate<Medicament>() {
            @Override
            public boolean test(Medicament medicament) {
                if (search == null || search.isEmpty()) {
                    return true;
                }

                String lowerSearch = search.toLowerCase();
                return medicament.getNomCommercial().toLowerCase().contains(lowerSearch)
                    || medicament.getPrincipeActif().toLowerCase().contains(lowerSearch)
                    || medicament.getFormeGalenique().toLowerCase().contains(lowerSearch)
                    || medicament.getDosage().toLowerCase().contains(lowerSearch);
            }
        });
    }

    @FXML
    private void handleAjouter() {
        MedicamentDialog dialog = new MedicamentDialog(null);
        Optional<Medicament> result = dialog.showAndWait();

        if (result.isPresent()) {
            final Medicament medicament = result.get();
            addBtn.setDisable(true);
            executor.execute(new Runnable() {
                public void run() {
                    try {
                        medicamentService.creerMedicament(medicament);
                        Platform.runLater(new Runnable() {
                            public void run() {
                                addBtn.setDisable(false);
                                loadData();
                                AlertUtils.showSuccess("Médicament ajouté avec succès!");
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
                                AlertUtils.showError("Erreur", "Impossible d'ajouter le médicament: " + e.getMessage());
                            }
                        });
                    }
                }
            });
        }
    }

    @FXML
    private void handleModifier() {
        Medicament selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtils.showWarning("Sélection requise", "Veuillez sélectionner un médicament à modifier.");
            return;
        }

        MedicamentDialog dialog = new MedicamentDialog(selected);
        Optional<Medicament> result = dialog.showAndWait();

        if (result.isPresent()) {
            final Medicament medicament = result.get();
            editBtn.setDisable(true);
            executor.execute(new Runnable() {
                public void run() {
                    try {
                        medicamentService.modifierMedicament(medicament);
                        Platform.runLater(new Runnable() {
                            public void run() {
                                editBtn.setDisable(false);
                                loadData();
                                AlertUtils.showSuccess("Médicament modifié avec succès!");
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
                                AlertUtils.showError("Erreur", "Impossible de modifier le médicament: " + e.getMessage());
                            }
                        });
                    }
                }
            });
        }
    }

    @FXML
    private void handleSupprimer() {
        Medicament selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtils.showWarning("Sélection requise", "Veuillez sélectionner un médicament à supprimer.");
            return;
        }
        boolean confirm = AlertUtils.showConfirm(
                "Supprimer le médicament?",
                "Voulez-vous vraiment supprimer \"" + selected.getNomCommercial() + "\"?"
        );
        if (confirm) {
            final int medicamentId = selected.getId();
            deleteBtn.setDisable(true);
            executor.execute(new Runnable() {
                public void run() {
                    try {
                        medicamentService.supprimerMedicament(medicamentId);
                        Platform.runLater(new Runnable() {
                            public void run() {
                                deleteBtn.setDisable(false);
                                loadData();
                                AlertUtils.showSuccess("Médicament supprimé avec succès!");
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
                                AlertUtils.showError("Erreur", "Impossible de supprimer le médicament: " + e.getMessage());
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
