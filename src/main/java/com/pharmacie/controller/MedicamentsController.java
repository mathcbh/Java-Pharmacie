package com.pharmacie.controller;

import com.pharmacie.controller.service.MedicamentService;
import com.pharmacie.view.components.BooleanCellFactory;
import com.pharmacie.view.components.CurrencyCellFactory;
import com.pharmacie.view.components.DoubleClickRowFactory;
import com.pharmacie.view.components.PermissionHelper;
import com.pharmacie.view.dialogs.MedicamentDialog;
import com.pharmacie.exception.DroitsInsuffisantsException;
import com.pharmacie.exception.EnregistrementsLiesException;
import com.pharmacie.model.Medicament;
import com.pharmacie.util.AlerteUtils;
import com.pharmacie.util.SecuriteUtils;
import com.pharmacie.util.ExecutorFactory;
import com.pharmacie.util.IconeUtils;
import com.pharmacie.util.TableViewHelper;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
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
    private com.pharmacie.view.components.StatusBar statusBar;

    private final ExecutorService executor = ExecutorFactory.creerExecutor(1);

    @FXML
    public void initialize() {
        this.medicamentService = new MedicamentService();
        this.medicamentsList = FXCollections.observableArrayList();

        configurerIcones();
        configurerTable();
        configurerRecherche();
        configurerPermissions();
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

    private void configurerPermissions() {
        PermissionHelper.masquerSiNonAutorise(SecuriteUtils.estPharmacien(), addBtn, editBtn, deleteBtn);
    }

    private void configurerTable() {
        TableViewHelper.configurerSansReordonnancement(tableView);

        idCol.setCellValueFactory(new PropertyValueFactory<Medicament, Integer>("id"));
        nomCol.setCellValueFactory(new PropertyValueFactory<Medicament, String>("nomCommercial"));
        principeCol.setCellValueFactory(new PropertyValueFactory<Medicament, String>("principeActif"));
        formeCol.setCellValueFactory(new PropertyValueFactory<Medicament, String>("formeGalenique"));
        dosageCol.setCellValueFactory(new PropertyValueFactory<Medicament, String>("dosage"));

        prixCol.setCellValueFactory(new CurrencyCellFactory<Medicament>(new CurrencyCellFactory.ExtracteurValeur<Medicament>() {
            @Override
            public double extraire(Medicament m) {
                return m.getPrixPublic();
            }
        }));

        ordonnanceCol.setCellValueFactory(new BooleanCellFactory<Medicament>(new BooleanCellFactory.ExtracteurBooleen<Medicament>() {
            @Override
            public boolean extraire(Medicament m) {
                return m.isNecessiteOrdonnance();
            }
        }));

        tableView.setRowFactory(new DoubleClickRowFactory<Medicament>(new DoubleClickRowFactory.ActionLigne<Medicament>() {
            @Override
            public void executer(Medicament item) {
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
                filtrerTable(newVal);
            }
        });
    }

    private void chargerDonnees() {
        tableView.setPlaceholder(com.pharmacie.view.components.EmptyState.chargement());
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
                            if (medicamentsList.isEmpty()) {
                                tableView.setPlaceholder(com.pharmacie.view.components.EmptyState.aucuneDonnee("médicament"));
                            }
                            if (statusBar != null) {
                                statusBar.mettreAJourCompteur(medicamentsList.size(), medicamentsList.size());
                            }
                        }
                    });
                } catch (final SQLException e) {
                    Platform.runLater(new Runnable() {
                        public void run() {
                            AlerteUtils.afficherErreur("Erreur de chargement", "Impossible de charger les médicaments: " + e.getMessage());
                        }
                    });
                }
            }
        });
    }

    private void filtrerTable(final String search) {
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

        if (statusBar != null && filteredList != null) {
            statusBar.mettreAJourCompteur(filteredList.size(), medicamentsList.size());
        }

        if (filteredList.isEmpty()) {
            if (medicamentsList.isEmpty()) {
                tableView.setPlaceholder(com.pharmacie.view.components.EmptyState.aucuneDonnee("médicament"));
            } else {
                tableView.setPlaceholder(com.pharmacie.view.components.EmptyState.aucunResultat(search != null ? search : ""));
            }
        }
    }

    private void setToolbarDisabled(boolean disabled) {
        addBtn.setDisable(disabled);
        editBtn.setDisable(disabled);
        deleteBtn.setDisable(disabled);
        refreshBtn.setDisable(disabled);
    }

    @FXML
    private void handleAjouter() {
        MedicamentDialog dialog = new MedicamentDialog(null);
        Optional<Medicament> result = dialog.showAndWait();

        if (result.isPresent()) {
            final Medicament medicament = result.get();
            setToolbarDisabled(true);
            executor.execute(new Runnable() {
                public void run() {
                    try {
                        medicamentService.creerMedicament(medicament);
                        Platform.runLater(new Runnable() {
                            public void run() {
                                setToolbarDisabled(false);
                                chargerDonnees();
                                AlerteUtils.afficherSucces("Médicament ajouté avec succès!");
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
                                AlerteUtils.afficherErreur("Erreur", "Impossible d'ajouter le médicament: " + e.getMessage());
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
            AlerteUtils.afficherAvertissement("Sélection requise", "Veuillez sélectionner un médicament à modifier.");
            return;
        }

        MedicamentDialog dialog = new MedicamentDialog(selected);
        Optional<Medicament> result = dialog.showAndWait();

        if (result.isPresent()) {
            final Medicament medicament = result.get();
            setToolbarDisabled(true);
            executor.execute(new Runnable() {
                public void run() {
                    try {
                        medicamentService.modifierMedicament(medicament);
                        Platform.runLater(new Runnable() {
                            public void run() {
                                setToolbarDisabled(false);
                                chargerDonnees();
                                AlerteUtils.afficherSucces("Médicament modifié avec succès !");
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
                                AlerteUtils.afficherErreur("Erreur", "Impossible de modifier le médicament: " + e.getMessage());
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
            AlerteUtils.afficherAvertissement("Sélection requise", "Veuillez sélectionner un médicament à supprimer.");
            return;
        }
        boolean confirm = AlerteUtils.confirmer(
                "Supprimer le médicament?",
                "Voulez-vous vraiment supprimer \"" + selected.getNomCommercial() + "\"?"
        );
        if (confirm) {
            final int medicamentId = selected.getId();
            setToolbarDisabled(true);
            executor.execute(new Runnable() {
                public void run() {
                    try {
                        medicamentService.supprimerMedicament(medicamentId);
                        Platform.runLater(new Runnable() {
                            public void run() {
                                setToolbarDisabled(false);
                                chargerDonnees();
                                AlerteUtils.afficherSucces("Médicament supprimé avec succès!");
                            }
                        });
                    } catch (final DroitsInsuffisantsException e) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                setToolbarDisabled(false);
                                AlerteUtils.afficherAvertissement("Droits insuffisants", e.getMessage());
                            }
                        });
                    } catch (final EnregistrementsLiesException e) {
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
                                AlerteUtils.afficherErreur("Erreur", "Impossible de supprimer le médicament: " + e.getMessage());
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
        fc.setTitle("Exporter les m\u00e9dicaments en PDF");
        fc.setInitialFileName("medicaments.pdf");
        fc.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("PDF", "*.pdf"));
        java.io.File fichier = fc.showSaveDialog(tableView.getScene().getWindow());
        if (fichier == null) return;

        java.util.List<String> colonnes = java.util.Arrays.asList("ID", "Nom Commercial", "Principe Actif", "Forme", "Dosage", "Prix", "Ordonnance");
        java.util.List<String[]> lignes = new java.util.ArrayList<String[]>();
        for (Medicament m : tableView.getItems()) {
            lignes.add(new String[]{
                String.valueOf(m.getId()),
                m.getNomCommercial(),
                m.getPrincipeActif(),
                m.getFormeGalenique(),
                m.getDosage(),
                com.pharmacie.util.FormatUtils.formaterMonnaie(m.getPrixPublic()),
                m.isNecessiteOrdonnance() ? "Oui" : "Non"
            });
        }
        try {
            com.pharmacie.util.PdfUtils.exporterTable("M\u00e9dicaments", colonnes, lignes, fichier, medicamentsList.size());
            AlerteUtils.afficherSucces("Export PDF g\u00e9n\u00e9r\u00e9 : " + fichier.getName());
        } catch (Exception ex) {
            AlerteUtils.afficherErreur("Erreur d'export", ex.getMessage());
        }
    }
}
