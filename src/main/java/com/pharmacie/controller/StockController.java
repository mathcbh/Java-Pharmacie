package com.pharmacie.controller;

import com.pharmacie.controller.service.MedicamentService;
import com.pharmacie.controller.service.StockService;
import com.pharmacie.view.components.DateCellFactory;
import com.pharmacie.view.components.JoursPeremptionCellFactory;
import com.pharmacie.view.components.NestedPropertyCellFactory;
import com.pharmacie.view.components.PermissionHelper;
import com.pharmacie.view.components.StockStatusCellFactory;
import com.pharmacie.view.components.StockStatusResumeCellFactory;
import com.pharmacie.view.dialogs.StockDialog;
import com.pharmacie.exception.DroitsInsuffisantsException;
import com.pharmacie.model.Medicament;
import com.pharmacie.model.Stock;
import com.pharmacie.model.StockResume;
import com.pharmacie.util.AlerteUtils;
import com.pharmacie.util.DateFormatUtils;
import com.pharmacie.util.SecuriteUtils;
import com.pharmacie.util.ExecutorFactory;
import com.pharmacie.view.components.BoutonFactory;
import com.pharmacie.util.TableViewHelper;
import com.pharmacie.view.components.DatePeremptionCell;
import com.pharmacie.view.components.StatutStockCell;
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
import javafx.scene.control.Label;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.application.Platform;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.function.Predicate;

/**
 * Contrôleur pour la gestion du stock avec vue maître-détail.
 * Tableau maître : un résumé agrégé par médicament.
 * Tableau détail : lots individuels du médicament sélectionné.
 */
public class StockController {

    @FXML private TextField searchField;
    @FXML private ComboBox<String> filterCombo;
    @FXML private Button addBtn;
    @FXML private Button editBtn;
    @FXML private Button deleteBtn;
    @FXML private SplitPane splitPane;

    // Tableau maître
    @FXML private TableView<StockResume> masterTableView;
    @FXML private TableColumn<StockResume, String> masterMedicamentCol;
    @FXML private TableColumn<StockResume, String> masterDosageCol;
    @FXML private TableColumn<StockResume, String> masterFormeCol;
    @FXML private TableColumn<StockResume, Integer> masterQuantiteCol;
    @FXML private TableColumn<StockResume, Integer> masterSeuilCol;
    @FXML private TableColumn<StockResume, String> masterStatutCol;
    @FXML private TableColumn<StockResume, Integer> masterLotsCol;
    @FXML private TableColumn<StockResume, String> masterPeremptionCol;

    // Tableau détail
    @FXML private Label detailTitleLabel;
    @FXML private TableView<Stock> detailTableView;
    @FXML private TableColumn<Stock, Integer> detailIdCol;
    @FXML private TableColumn<Stock, Integer> detailQuantiteCol;
    @FXML private TableColumn<Stock, Integer> detailSeuilCol;
    @FXML private TableColumn<Stock, String> detailStatutCol;
    @FXML private TableColumn<Stock, String> detailPeremptionCol;
    @FXML private TableColumn<Stock, String> detailJoursCol;

    private ObservableList<StockResume> masterList;
    private FilteredList<StockResume> filteredMasterList;
    private ObservableList<Stock> detailList;
    private StockService stockService;
    private MedicamentService medicamentService;
    private com.pharmacie.view.components.StatusBar statusBar;

    private final ExecutorService executor = ExecutorFactory.creerExecutor(1);

    @FXML
    public void initialize() {
        this.stockService = new StockService();
        this.medicamentService = new MedicamentService();
        this.masterList = FXCollections.observableArrayList();
        this.detailList = FXCollections.observableArrayList();

        configurerIcones();
        configurerComboFiltre();
        configurerTableMaitre();
        configurerTableDetail();
        configurerRecherche();
        configurerPermissions();
        configurerExport();
        com.pharmacie.view.components.SearchField.encapsuler(searchField);

        statusBar = com.pharmacie.view.components.StatusBar.installerSous(masterTableView);

        configurerHauteurTables();
        chargerDonnees();
    }

    private void configurerHauteurTables() {
        // Désactiver fitToHeight du ScrollPane parent pour permettre le défilement de page
        splitPane.sceneProperty().addListener(new ChangeListener<javafx.scene.Scene>() {
            @Override
            public void changed(ObservableValue<? extends javafx.scene.Scene> obs,
                                javafx.scene.Scene ancienne, javafx.scene.Scene nouvelle) {
                if (nouvelle != null) {
                    obs.removeListener(this);
                    javafx.scene.Parent parent = splitPane.getParent();
                    while (parent != null) {
                        if (parent instanceof javafx.scene.control.ScrollPane) {
                            ((javafx.scene.control.ScrollPane) parent).setFitToHeight(false);
                            break;
                        }
                        parent = parent.getParent();
                    }
                }
            }
        });

        masterTableView.setPrefHeight(450);
        masterTableView.setMinHeight(350);
        detailTableView.setPrefHeight(350);
        detailTableView.setMinHeight(250);
    }

    private void configurerIcones() {
        BoutonFactory.configurerAjouter(addBtn);
        BoutonFactory.configurerModifier(editBtn);
        BoutonFactory.configurerSupprimer(deleteBtn);
    }

    private void configurerPermissions() {
        PermissionHelper.masquerSiNonAutorise(SecuriteUtils.estPharmacien(), addBtn, editBtn, deleteBtn);
    }

    private void configurerComboFiltre() {
        filterCombo.getItems().addAll("Tous", "Stock bas",
                "Péremption proche (<" + DateFormatUtils.SEUIL_PEREMPTION_CRITIQUE_JOURS + "j)",
                "Stock critique");
        filterCombo.setValue("Tous");
        filterCombo.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                appliquerFiltres();
            }
        });
    }

    private void configurerTableMaitre() {
        TableViewHelper.configurerSansReordonnancement(masterTableView);

        masterMedicamentCol.setCellValueFactory(new NestedPropertyCellFactory<StockResume>(new NestedPropertyCellFactory.ExtracteurChaine<StockResume>() {
            @Override
            public String extraire(StockResume r) {
                return r.getMedicament().getNomCommercial();
            }
        }));

        masterDosageCol.setCellValueFactory(new NestedPropertyCellFactory<StockResume>(new NestedPropertyCellFactory.ExtracteurChaine<StockResume>() {
            @Override
            public String extraire(StockResume r) {
                return r.getMedicament().getDosage();
            }
        }));

        masterFormeCol.setCellValueFactory(new NestedPropertyCellFactory<StockResume>(new NestedPropertyCellFactory.ExtracteurChaine<StockResume>() {
            @Override
            public String extraire(StockResume r) {
                return r.getMedicament().getFormeGalenique();
            }
        }));

        masterQuantiteCol.setCellValueFactory(new PropertyValueFactory<StockResume, Integer>("quantiteTotale"));
        masterSeuilCol.setCellValueFactory(new PropertyValueFactory<StockResume, Integer>("seuilMinimum"));

        masterStatutCol.setCellValueFactory(new StockStatusResumeCellFactory());
        masterStatutCol.setCellFactory(StatutStockCell.fabrique());

        masterLotsCol.setCellValueFactory(new PropertyValueFactory<StockResume, Integer>("nombreLots"));

        masterPeremptionCol.setCellValueFactory(new DateCellFactory<StockResume>(new DateCellFactory.ExtracteurDate<StockResume>() {
            @Override
            public Date extraire(StockResume r) {
                return r.getProchainePeremption();
            }
        }, DateFormatUtils.FORMAT_DATE_IU, "-"));

        // Sélection maître → détail
        masterTableView.getSelectionModel().selectedItemProperty().addListener(new ChangeListener<StockResume>() {
            @Override
            public void changed(ObservableValue<? extends StockResume> obs, StockResume ancien, StockResume nouveau) {
                mettreAJourDetail(nouveau);
            }
        });

        // Menu contextuel maître : actualiser uniquement
        masterTableView.setContextMenu(com.pharmacie.view.components.MenuContextuelFactory.crud(
            new Runnable() { public void run() { handleModifier(); } },
            new Runnable() { public void run() { handleSupprimer(); } },
            new Runnable() { public void run() { handleExporterPDF(); } },
            new Runnable() { public void run() { handleActualiser(); } }
        ));
    }

    private void configurerTableDetail() {
        TableViewHelper.configurerSansReordonnancement(detailTableView);

        detailIdCol.setCellValueFactory(new PropertyValueFactory<Stock, Integer>("id"));
        detailQuantiteCol.setCellValueFactory(new PropertyValueFactory<Stock, Integer>("quantite"));
        detailSeuilCol.setCellValueFactory(new PropertyValueFactory<Stock, Integer>("seuilMinimum"));

        detailStatutCol.setCellValueFactory(new StockStatusCellFactory());
        detailStatutCol.setCellFactory(StatutStockCell.fabrique());

        detailPeremptionCol.setCellValueFactory(new DateCellFactory<Stock>(new DateCellFactory.ExtracteurDate<Stock>() {
            @Override
            public Date extraire(Stock s) {
                return s.getDatePeremption();
            }
        }, DateFormatUtils.FORMAT_DATE_IU));
        detailPeremptionCol.setCellFactory(DatePeremptionCell.fabrique());

        detailJoursCol.setCellValueFactory(new JoursPeremptionCellFactory<Stock>(new JoursPeremptionCellFactory.ExtracteurDate<Stock>() {
            @Override
            public java.util.Date extraire(Stock s) {
                return s.getDatePeremption();
            }
        }));

        // Double-clic sur un lot → modifier
        detailTableView.setRowFactory(new com.pharmacie.view.components.DoubleClickRowFactory<Stock>(new com.pharmacie.view.components.DoubleClickRowFactory.ActionLigne<Stock>() {
            @Override
            public void executer(Stock item) {
                handleModifier();
            }
        }));

        // Menu contextuel détail : CRUD complet
        detailTableView.setContextMenu(com.pharmacie.view.components.MenuContextuelFactory.crud(
            new Runnable() { public void run() { handleModifier(); } },
            new Runnable() { public void run() { handleSupprimer(); } },
            new Runnable() { public void run() { handleExporterPDF(); } },
            new Runnable() { public void run() { handleActualiser(); } }
        ));
    }

    private void mettreAJourDetail(StockResume resume) {
        detailList.clear();
        if (resume != null) {
            detailTitleLabel.setText("Lots de " + resume.getMedicament().getNomCommercial());
            detailList.addAll(resume.getLots());
        } else {
            detailTitleLabel.setText("Sélectionnez un médicament pour voir ses lots");
        }
        detailTableView.setItems(detailList);

        if (resume != null && resume.getLots().isEmpty()) {
            detailTableView.setPlaceholder(com.pharmacie.view.components.EmptyState.aucuneDonnee("lot"));
        }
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
        // Sauvegarder la sélection actuelle
        final StockResume selectionActuelle = masterTableView.getSelectionModel().getSelectedItem();
        final Integer medicamentSelectionneId = selectionActuelle != null ? selectionActuelle.getMedicament().getId() : null;

        masterTableView.setPlaceholder(com.pharmacie.view.components.EmptyState.chargement());
        executor.execute(new Runnable() {
            public void run() {
                try {
                    final List<StockResume> resumes = stockService.listerResumesStock();
                    Platform.runLater(new Runnable() {
                        public void run() {
                            masterList.clear();
                            masterList.addAll(resumes);
                            filteredMasterList = new FilteredList<StockResume>(masterList, new Predicate<StockResume>() {
                                @Override
                                public boolean test(StockResume p) {
                                    return true;
                                }
                            });
                            masterTableView.setItems(filteredMasterList);
                            if (masterList.isEmpty()) {
                                masterTableView.setPlaceholder(com.pharmacie.view.components.EmptyState.aucuneDonnee("lot de stock"));
                            }
                            if (statusBar != null) {
                                statusBar.mettreAJourCompteur(masterList.size(), masterList.size());
                            }
                            appliquerFiltres();
                            restaurerSelection(medicamentSelectionneId);
                        }
                    });
                } catch (final SQLException e) {
                    Platform.runLater(new Runnable() {
                        public void run() {
                            AlerteUtils.afficherErreur("Erreur de chargement", "Impossible de charger le stock: " + e.getMessage());
                        }
                    });
                }
            }
        });
    }

    private void restaurerSelection(Integer medicamentId) {
        if (medicamentId == null) {
            return;
        }
        for (StockResume resume : filteredMasterList) {
            if (resume.getMedicament().getId().equals(medicamentId)) {
                masterTableView.getSelectionModel().select(resume);
                return;
            }
        }
    }

    private void appliquerFiltres() {
        if (filteredMasterList == null) {
            return;
        }

        final String search = searchField.getText();
        final String filter = filterCombo.getValue();

        filteredMasterList.setPredicate(new Predicate<StockResume>() {
            @Override
            public boolean test(StockResume resume) {
                // Filtre recherche
                boolean matchesSearch = true;
                if (search != null && !search.isEmpty()) {
                    String lowerSearch = search.toLowerCase();
                    matchesSearch = resume.getMedicament().getNomCommercial().toLowerCase().contains(lowerSearch)
                        || resume.getMedicament().getDosage().toLowerCase().contains(lowerSearch)
                        || resume.getMedicament().getFormeGalenique().toLowerCase().contains(lowerSearch);
                }

                // Filtre type
                boolean matchesFilter = true;
                if (filter != null) {
                    if ("Stock bas".equals(filter)) {
                        matchesFilter = resume.estEnAlerte();
                    } else if (filter.startsWith("Péremption proche")) {
                        Date prochaine = resume.getProchainePeremption();
                        matchesFilter = prochaine != null
                            && DateFormatUtils.joursAvantDate(prochaine) < DateFormatUtils.SEUIL_PEREMPTION_CRITIQUE_JOURS;
                    } else if ("Stock critique".equals(filter)) {
                        matchesFilter = resume.getQuantiteTotale() == 0;
                    }
                }

                return matchesSearch && matchesFilter;
            }
        });

        if (statusBar != null && filteredMasterList != null) {
            statusBar.mettreAJourCompteur(filteredMasterList.size(), masterList.size());
        }

        if (filteredMasterList.isEmpty()) {
            if (masterList.isEmpty()) {
                masterTableView.setPlaceholder(com.pharmacie.view.components.EmptyState.aucuneDonnee("lot de stock"));
            } else {
                String terme = (search != null && !search.isEmpty()) ? search : filter;
                masterTableView.setPlaceholder(com.pharmacie.view.components.EmptyState.aucunResultat(terme != null ? terme : ""));
            }
        }
    }

    private void setToolbarDisabled(boolean disabled) {
        addBtn.setDisable(disabled);
        editBtn.setDisable(disabled);
        deleteBtn.setDisable(disabled);
    }

    @FXML
    private void handleAjouter() {
        setToolbarDisabled(true);

        // Pré-sélectionner le médicament si un résumé est sélectionné
        final StockResume selectionMaitre = masterTableView.getSelectionModel().getSelectedItem();

        executor.execute(new Runnable() {
            public void run() {
                try {
                    final List<Medicament> medicaments = medicamentService.listerMedicaments();

                    Platform.runLater(new Runnable() {
                        public void run() {
                            setToolbarDisabled(false);
                            StockDialog dialog = new StockDialog(medicaments, null);

                            // Pré-sélectionner le médicament
                            if (selectionMaitre != null) {
                                dialog.preselectionnerMedicament(selectionMaitre.getMedicament().getId());
                            }

                            Optional<Stock> result = dialog.showAndWait();

                            if (result.isPresent()) {
                                final Stock stock = result.get();
                                setToolbarDisabled(true);

                                executor.execute(new Runnable() {
                                    public void run() {
                                        try {
                                            stockService.creerStock(stock);
                                            Platform.runLater(new Runnable() {
                                                public void run() {
                                                    setToolbarDisabled(false);
                                                    chargerDonnees();
                                                    AlerteUtils.afficherSucces("Lot de stock ajouté avec succès!");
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
                                                    AlerteUtils.afficherErreur("Erreur", "Impossible d'ajouter le stock: " + e.getMessage());
                                                }
                                            });
                                        }
                                    }
                                });
                            }
                        }
                    });
                } catch (final SQLException e) {
                    Platform.runLater(new Runnable() {
                        public void run() {
                            setToolbarDisabled(false);
                            AlerteUtils.afficherErreur("Erreur", "Impossible de charger les médicaments: " + e.getMessage());
                        }
                    });
                }
            }
        });
    }

    @FXML
    private void handleModifier() {
        final Stock selected = detailTableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlerteUtils.afficherAvertissement("Sélection requise", "Veuillez sélectionner un lot dans le tableau de détail à modifier.");
            return;
        }

        setToolbarDisabled(true);

        executor.execute(new Runnable() {
            public void run() {
                try {
                    final List<Medicament> medicaments = medicamentService.listerMedicaments();

                    Platform.runLater(new Runnable() {
                        public void run() {
                            setToolbarDisabled(false);
                            StockDialog dialog = new StockDialog(medicaments, selected);
                            Optional<Stock> result = dialog.showAndWait();

                            if (result.isPresent()) {
                                final Stock stock = result.get();
                                setToolbarDisabled(true);

                                executor.execute(new Runnable() {
                                    public void run() {
                                        try {
                                            stockService.modifierStock(stock);
                                            Platform.runLater(new Runnable() {
                                                public void run() {
                                                    setToolbarDisabled(false);
                                                    chargerDonnees();
                                                    AlerteUtils.afficherSucces("Stock modifié avec succès!");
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
                                                    AlerteUtils.afficherErreur("Erreur", "Impossible de modifier le stock: " + e.getMessage());
                                                }
                                            });
                                        }
                                    }
                                });
                            }
                        }
                    });
                } catch (final SQLException e) {
                    Platform.runLater(new Runnable() {
                        public void run() {
                            setToolbarDisabled(false);
                            AlerteUtils.afficherErreur("Erreur", "Impossible de charger les médicaments: " + e.getMessage());
                        }
                    });
                }
            }
        });
    }

    @FXML
    private void handleSupprimer() {
        Stock selected = detailTableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlerteUtils.afficherAvertissement("Sélection requise", "Veuillez sélectionner un lot dans le tableau de détail à supprimer.");
            return;
        }
        boolean confirm = AlerteUtils.confirmer(
                "Supprimer ce lot de stock?",
                "Voulez-vous vraiment supprimer ce lot de \"" + selected.getMedicament().getNomCommercial() + "\"?"
        );
        if (confirm) {
            final int stockId = selected.getId();
            setToolbarDisabled(true);
            executor.execute(new Runnable() {
                public void run() {
                    try {
                        stockService.supprimerStock(stockId);
                        Platform.runLater(new Runnable() {
                            public void run() {
                                setToolbarDisabled(false);
                                chargerDonnees();
                                AlerteUtils.afficherSucces("Lot de stock supprimé!");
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
                                AlerteUtils.afficherErreur("Erreur", "Impossible de supprimer le stock: " + e.getMessage());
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
        BoutonFactory.installerExport(searchField, new Runnable() {
            public void run() { handleExporterPDF(); }
        });
    }

    private void handleExporterPDF() {
        javafx.stage.FileChooser fc = new javafx.stage.FileChooser();
        fc.setTitle("Exporter le stock en PDF");
        fc.setInitialFileName("stock.pdf");
        fc.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("PDF", "*.pdf"));
        java.io.File fichier = fc.showSaveDialog(masterTableView.getScene().getWindow());
        if (fichier == null) return;

        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat(DateFormatUtils.FORMAT_DATE_IU);
        java.util.List<String> colonnes = java.util.Arrays.asList("M\u00e9dicament", "Dosage", "Forme", "Qté totale", "Seuil Min.", "Statut", "Lots", "Proch. péremption");
        java.util.List<String[]> lignes = new java.util.ArrayList<String[]>();
        for (StockResume r : masterTableView.getItems()) {
            lignes.add(new String[]{
                r.getMedicament().getNomCommercial(),
                r.getMedicament().getDosage(),
                r.getMedicament().getFormeGalenique(),
                String.valueOf(r.getQuantiteTotale()),
                String.valueOf(r.getSeuilMinimum()),
                r.evaluerStatutStock().name(),
                String.valueOf(r.getNombreLots()),
                r.getProchainePeremption() != null ? sdf.format(r.getProchainePeremption()) : "-"
            });
        }
        try {
            com.pharmacie.util.PdfUtils.exporterTable("Stock", colonnes, lignes, fichier, masterList.size());
            AlerteUtils.afficherSucces("Export PDF g\u00e9n\u00e9r\u00e9 : " + fichier.getName());
        } catch (Exception ex) {
            AlerteUtils.afficherErreur("Erreur d'export", ex.getMessage());
        }
    }
}
