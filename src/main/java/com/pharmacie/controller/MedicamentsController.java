package com.pharmacie.controller;

import com.pharmacie.controller.service.MedicamentService;
import com.pharmacie.exception.DroitsInsuffisantsException;
import com.pharmacie.exception.EnregistrementsLiesException;
import com.pharmacie.model.Medicament;
import com.pharmacie.model.Role;
import com.pharmacie.util.AlertUtils;
import com.pharmacie.util.Icons;
import com.pharmacie.util.SessionManager;
import com.pharmacie.util.TableViewHelper;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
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
import javafx.event.EventHandler;
import javafx.util.Callback;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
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

    private final ExecutorService executor = Executors.newFixedThreadPool(1, new ThreadFactory() {
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r);
            t.setDaemon(true);
            return t;
        }
    });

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

    private void setupPermissions() {
        if (!Role.PHARMACIEN.name().equals(SessionManager.getInstance().getUtilisateur().getRole())) {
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

    // ==================== DIALOG INNER CLASS ====================

    private static class MedicamentDialog extends Dialog<Medicament> {

        private static final String APP_CSS = "/css/dashboard.css";

        private TextField nomField;
        private TextField principeField;
        private TextField formeField;
        private TextField dosageField;
        private TextField prixField;
        private CheckBox ordonnanceCheck;

        private Medicament medicament;

        public MedicamentDialog(Medicament medicament) {
            this.medicament = medicament;

            setTitle(medicament == null ? "Ajouter un médicament" : "Modifier le médicament");
            setHeaderText(medicament == null ? "Nouveau médicament" : "Modification de " + medicament.getNomCommercial());

            try {
                getDialogPane().getStylesheets().add(MedicamentDialog.class.getResource(APP_CSS).toExternalForm());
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
            nomField.setPromptText("Ex: Doliprane");
            nomField.setPrefWidth(250);

            principeField = new TextField();
            principeField.setPromptText("Ex: Paracétamol");

            formeField = new TextField();
            formeField.setPromptText("Ex: Comprimé, Sirop, Crème...");

            dosageField = new TextField();
            dosageField.setPromptText("Ex: 500mg, 100ml...");

            prixField = new TextField();
            prixField.setPromptText("Ex: 3.50");

            ordonnanceCheck = new CheckBox("Nécessite une ordonnance");

            // Fill fields if editing
            if (medicament != null) {
                nomField.setText(medicament.getNomCommercial());
                principeField.setText(medicament.getPrincipeActif());
                formeField.setText(medicament.getFormeGalenique());
                dosageField.setText(medicament.getDosage());
                prixField.setText(String.format("%.2f", medicament.getPrixPublic()));
                ordonnanceCheck.setSelected(medicament.isNecessiteOrdonnance());
            }

            grid.add(new Label("Nom commercial *"), 0, 0);
            grid.add(nomField, 1, 0);
            grid.add(new Label("Principe actif *"), 0, 1);
            grid.add(principeField, 1, 1);
            grid.add(new Label("Forme galénique *"), 0, 2);
            grid.add(formeField, 1, 2);
            grid.add(new Label("Dosage *"), 0, 3);
            grid.add(dosageField, 1, 3);
            grid.add(new Label("Prix public (€) *"), 0, 4);
            grid.add(prixField, 1, 4);
            grid.add(ordonnanceCheck, 1, 5);

            getDialogPane().setContent(grid);

            // Validation
            final Button saveButton = (Button) getDialogPane().lookupButton(saveButtonType);
            saveButton.setDisable(true);

            // Enable button only when all required fields are filled
            ChangeListener<String> validationListener = new ChangeListener<String>() {
                @Override
                public void changed(ObservableValue<? extends String> obs, String old, String newVal) {
                    validateForm(saveButton);
                }
            };

            nomField.textProperty().addListener(validationListener);
            principeField.textProperty().addListener(validationListener);
            formeField.textProperty().addListener(validationListener);
            dosageField.textProperty().addListener(validationListener);
            prixField.textProperty().addListener(validationListener);

            // Initial validation
            validateForm(saveButton);

            setResultConverter(new Callback<ButtonType, Medicament>() {
                @Override
                public Medicament call(ButtonType dialogButton) {
                    if (dialogButton == saveButtonType) {
                        return createMedicament();
                    }
                    return null;
                }
            });
        }

        private void validateForm(Button saveButton) {
            boolean valid = !nomField.getText().trim().isEmpty()
                && !principeField.getText().trim().isEmpty()
                && !formeField.getText().trim().isEmpty()
                && !dosageField.getText().trim().isEmpty()
                && isValidPrice(prixField.getText());

            saveButton.setDisable(!valid);
        }

        private boolean isValidPrice(String text) {
            if (text == null || text.trim().isEmpty()) {
                return false;
            }
            try {
                double price = Double.parseDouble(text.replace(",", "."));
                return price >= 0;
            } catch (NumberFormatException e) {
                return false;
            }
        }

        private Medicament createMedicament() {
            Medicament m = new Medicament();
            if (medicament != null) {
                m.setId(medicament.getId());
            }
            m.setNomCommercial(nomField.getText().trim());
            m.setPrincipeActif(principeField.getText().trim());
            m.setFormeGalenique(formeField.getText().trim());
            m.setDosage(dosageField.getText().trim());
            m.setPrixPublic(Double.parseDouble(prixField.getText().replace(",", ".")));
            m.setNecessiteOrdonnance(ordonnanceCheck.isSelected());
            return m;
        }
    }
}
