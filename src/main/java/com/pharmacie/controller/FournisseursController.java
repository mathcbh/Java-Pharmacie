package com.pharmacie.controller;

import com.pharmacie.controller.service.FournisseurService;
import com.pharmacie.view.components.DoubleClickRowFactory;
import com.pharmacie.view.components.PermissionHelper;
import com.pharmacie.view.dialogs.FournisseurDialog;
import com.pharmacie.exception.DroitsInsuffisantsException;
import com.pharmacie.exception.EnregistrementsLiesException;
import com.pharmacie.model.Fournisseur;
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
    private com.pharmacie.view.components.StatusBar statusBar;

    private final ExecutorService executor = ExecutorFactory.creerExecutor(1);

    @FXML
    public void initialize() {
        this.fournisseurService = new FournisseurService();
        this.fournisseursList = FXCollections.observableArrayList();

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

        idCol.setCellValueFactory(new PropertyValueFactory<Fournisseur, Integer>("id"));
        nomCol.setCellValueFactory(new PropertyValueFactory<Fournisseur, String>("nom"));
        contactCol.setCellValueFactory(new PropertyValueFactory<Fournisseur, String>("contact"));
        adresseCol.setCellValueFactory(new PropertyValueFactory<Fournisseur, String>("adresse"));

        tableView.setRowFactory(new DoubleClickRowFactory<Fournisseur>(new DoubleClickRowFactory.ActionLigne<Fournisseur>() {
            @Override
            public void executer(Fournisseur item) {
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
                            if (fournisseursList.isEmpty()) {
                                tableView.setPlaceholder(com.pharmacie.view.components.EmptyState.aucuneDonnee("fournisseur"));
                            }
                            if (statusBar != null) {
                                statusBar.mettreAJourCompteur(fournisseursList.size(), fournisseursList.size());
                            }
                        }
                    });
                } catch (final SQLException e) {
                    Platform.runLater(new Runnable() {
                        public void run() {
                            AlerteUtils.afficherErreur("Erreur de chargement", "Impossible de charger les fournisseurs: " + e.getMessage());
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

        if (statusBar != null && filteredList != null) {
            statusBar.mettreAJourCompteur(filteredList.size(), fournisseursList.size());
        }

        if (filteredList.isEmpty()) {
            if (fournisseursList.isEmpty()) {
                tableView.setPlaceholder(com.pharmacie.view.components.EmptyState.aucuneDonnee("fournisseur"));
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
        FournisseurDialog dialog = new FournisseurDialog(null);
        Optional<Fournisseur> result = dialog.showAndWait();

        if (result.isPresent()) {
            final Fournisseur fournisseur = result.get();
            setToolbarDisabled(true);
            executor.execute(new Runnable() {
                public void run() {
                    try {
                        fournisseurService.creerFournisseur(fournisseur);
                        Platform.runLater(new Runnable() {
                            public void run() {
                                setToolbarDisabled(false);
                                chargerDonnees();
                                AlerteUtils.afficherSucces("Fournisseur ajouté avec succès!");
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
                                AlerteUtils.afficherErreur("Erreur", "Impossible d'ajouter le fournisseur: " + e.getMessage());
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
            AlerteUtils.afficherAvertissement("Sélection requise", "Veuillez sélectionner un fournisseur à modifier.");
            return;
        }

        FournisseurDialog dialog = new FournisseurDialog(selected);
        Optional<Fournisseur> result = dialog.showAndWait();

        if (result.isPresent()) {
            final Fournisseur fournisseur = result.get();
            setToolbarDisabled(true);
            executor.execute(new Runnable() {
                public void run() {
                    try {
                        fournisseurService.modifierFournisseur(fournisseur);
                        Platform.runLater(new Runnable() {
                            public void run() {
                                setToolbarDisabled(false);
                                chargerDonnees();
                                AlerteUtils.afficherSucces("Fournisseur modifié avec succès!");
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
                                AlerteUtils.afficherErreur("Erreur", "Impossible de modifier le fournisseur: " + e.getMessage());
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
            AlerteUtils.afficherAvertissement("Sélection requise", "Veuillez sélectionner un fournisseur à supprimer.");
            return;
        }
        boolean confirm = AlerteUtils.confirmer(
                "Supprimer le fournisseur?",
                "Voulez-vous vraiment supprimer \"" + selected.getNom() + "\"?"
        );
        if (confirm) {
            final int fournisseurId = selected.getId();
            setToolbarDisabled(true);
            executor.execute(new Runnable() {
                public void run() {
                    try {
                        fournisseurService.supprimerFournisseur(fournisseurId);
                        Platform.runLater(new Runnable() {
                            public void run() {
                                setToolbarDisabled(false);
                                chargerDonnees();
                                AlerteUtils.afficherSucces("Fournisseur supprimé!");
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
                                AlerteUtils.afficherErreur("Erreur", "Impossible de supprimer le fournisseur: " + e.getMessage());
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
        fc.setTitle("Exporter les fournisseurs en PDF");
        fc.setInitialFileName("fournisseurs.pdf");
        fc.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("PDF", "*.pdf"));
        java.io.File fichier = fc.showSaveDialog(tableView.getScene().getWindow());
        if (fichier == null) return;

        java.util.List<String> colonnes = java.util.Arrays.asList("ID", "Nom", "Contact", "Adresse");
        java.util.List<String[]> lignes = new java.util.ArrayList<String[]>();
        for (Fournisseur f : tableView.getItems()) {
            lignes.add(new String[]{
                String.valueOf(f.getId()),
                f.getNom(),
                f.getContact(),
                f.getAdresse()
            });
        }
        try {
            com.pharmacie.util.PdfUtils.exporterTable("Fournisseurs", colonnes, lignes, fichier, fournisseursList.size());
            AlerteUtils.afficherSucces("Export PDF g\u00e9n\u00e9r\u00e9 : " + fichier.getName());
        } catch (Exception ex) {
            AlerteUtils.afficherErreur("Erreur d'export", ex.getMessage());
        }
    }
}
