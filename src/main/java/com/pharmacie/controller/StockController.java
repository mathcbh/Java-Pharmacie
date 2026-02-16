package com.pharmacie.controller;

import com.pharmacie.controller.service.MedicamentService;
import com.pharmacie.controller.service.StockService;
import com.pharmacie.view.components.DateCellFactory;
import com.pharmacie.view.components.JoursPeremptionCellFactory;
import com.pharmacie.view.components.NestedPropertyCellFactory;
import com.pharmacie.view.components.PermissionHelper;
import com.pharmacie.view.components.StockStatusCellFactory;
import com.pharmacie.view.dialogs.StockDialog;
import com.pharmacie.exception.DroitsInsuffisantsException;
import com.pharmacie.model.Medicament;
import com.pharmacie.model.Stock;
import com.pharmacie.util.AlerteUtils;
import com.pharmacie.util.DateFormatUtils;
import com.pharmacie.util.SecuriteUtils;
import com.pharmacie.util.ExecutorFactory;
import com.pharmacie.util.IconeUtils;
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
 * Contrôleur pour la gestion du stock et des alertes.
 */
public class StockController {

    @FXML private TextField searchField;
    @FXML private ComboBox<String> filterCombo;
    @FXML private Button addBtn;
    @FXML private Button editBtn;
    @FXML private Button deleteBtn;
    @FXML private Button refreshBtn;
    @FXML private TableView<Stock> tableView;
    @FXML private TableColumn<Stock, Integer> idCol;
    @FXML private TableColumn<Stock, String> medicamentCol;
    @FXML private TableColumn<Stock, String> dosageCol;
    @FXML private TableColumn<Stock, Integer> quantiteCol;
    @FXML private TableColumn<Stock, Integer> seuilCol;
    @FXML private TableColumn<Stock, String> statutCol;
    @FXML private TableColumn<Stock, String> peremptionCol;
    @FXML private TableColumn<Stock, String> joursCol;

    private ObservableList<Stock> stockList;
    private FilteredList<Stock> filteredList;
    private StockService stockService;
    private MedicamentService medicamentService;
    private com.pharmacie.view.components.StatusBar statusBar;

    private final ExecutorService executor = ExecutorFactory.creerExecutor(1);

    @FXML
    public void initialize() {
        this.stockService = new StockService();
        this.medicamentService = new MedicamentService();
        this.stockList = FXCollections.observableArrayList();

        configurerIcones();
        configurerComboFiltre();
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

    private void configurerTable() {
        TableViewHelper.configurerSansReordonnancement(tableView);

        idCol.setCellValueFactory(new PropertyValueFactory<Stock, Integer>("id"));

        medicamentCol.setCellValueFactory(new NestedPropertyCellFactory<Stock>(new NestedPropertyCellFactory.ExtracteurChaine<Stock>() {
            @Override
            public String extraire(Stock s) {
                return s.getMedicament().getNomCommercial();
            }
        }));

        dosageCol.setCellValueFactory(new NestedPropertyCellFactory<Stock>(new NestedPropertyCellFactory.ExtracteurChaine<Stock>() {
            @Override
            public String extraire(Stock s) {
                return s.getMedicament().getDosage();
            }
        }));

        quantiteCol.setCellValueFactory(new PropertyValueFactory<Stock, Integer>("quantite"));
        seuilCol.setCellValueFactory(new PropertyValueFactory<Stock, Integer>("seuilMinimum"));

        statutCol.setCellValueFactory(new StockStatusCellFactory());
        statutCol.setCellFactory(StatutStockCell.fabrique());

        peremptionCol.setCellValueFactory(new DateCellFactory<Stock>(new DateCellFactory.ExtracteurDate<Stock>() {
            @Override
            public Date extraire(Stock s) {
                return s.getDatePeremption();
            }
        }, DateFormatUtils.FORMAT_DATE_IU));
        peremptionCol.setCellFactory(DatePeremptionCell.fabrique());

        joursCol.setCellValueFactory(new JoursPeremptionCellFactory<Stock>(new JoursPeremptionCellFactory.ExtracteurDate<Stock>() {
            @Override
            public java.util.Date extraire(Stock s) {
                return s.getDatePeremption();
            }
        }));

        tableView.setRowFactory(new com.pharmacie.view.components.DoubleClickRowFactory<Stock>(new com.pharmacie.view.components.DoubleClickRowFactory.ActionLigne<Stock>() {
            @Override
            public void executer(Stock item) {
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
                    final List<Stock> stocks = stockService.listerStock();
                    Platform.runLater(new Runnable() {
                        public void run() {
                            stockList.clear();
                            stockList.addAll(stocks);
                            filteredList = new FilteredList<Stock>(stockList, new Predicate<Stock>() {
                                @Override
                                public boolean test(Stock p) {
                                    return true;
                                }
                            });
                            tableView.setItems(filteredList);
                            if (stockList.isEmpty()) {
                                tableView.setPlaceholder(com.pharmacie.view.components.EmptyState.aucuneDonnee("lot de stock"));
                            }
                            if (statusBar != null) {
                                statusBar.mettreAJourCompteur(stockList.size(), stockList.size());
                            }
                            appliquerFiltres();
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

    private void appliquerFiltres() {
        if (filteredList == null) {
            return;
        }

        final String search = searchField.getText();
        final String filter = filterCombo.getValue();

        filteredList.setPredicate(new Predicate<Stock>() {
            @Override
            public boolean test(Stock stock) {
                // Search filter
                boolean matchesSearch = true;
                if (search != null && !search.isEmpty()) {
                    String lowerSearch = search.toLowerCase();
                    matchesSearch = stock.getMedicament().getNomCommercial().toLowerCase().contains(lowerSearch)
                        || stock.getMedicament().getDosage().toLowerCase().contains(lowerSearch);
                }

                // Type filter
                boolean matchesFilter = true;
                if (filter != null) {
                    if ("Stock bas".equals(filter)) {
                        matchesFilter = stock.estEnAlerte();
                    } else if (filter.startsWith("Péremption proche")) {
                        matchesFilter = DateFormatUtils.joursAvantDate(stock.getDatePeremption()) < DateFormatUtils.SEUIL_PEREMPTION_CRITIQUE_JOURS;
                    } else if ("Stock critique".equals(filter)) {
                        matchesFilter = stock.getQuantite() == 0;
                    }
                }

                return matchesSearch && matchesFilter;
            }
        });

        if (statusBar != null && filteredList != null) {
            statusBar.mettreAJourCompteur(filteredList.size(), stockList.size());
        }

        if (filteredList.isEmpty()) {
            if (stockList.isEmpty()) {
                tableView.setPlaceholder(com.pharmacie.view.components.EmptyState.aucuneDonnee("lot de stock"));
            } else {
                String terme = (search != null && !search.isEmpty()) ? search : filter;
                tableView.setPlaceholder(com.pharmacie.view.components.EmptyState.aucunResultat(terme != null ? terme : ""));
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
        setToolbarDisabled(true);

        // Phase 1 : charger les médicaments en background
        executor.execute(new Runnable() {
            public void run() {
                try {
                    final List<Medicament> medicaments = medicamentService.listerMedicaments();

                    // Phase 2 : afficher le dialog sur le thread FX
                    Platform.runLater(new Runnable() {
                        public void run() {
                            setToolbarDisabled(false);
                            StockDialog dialog = new StockDialog(medicaments, null);
                            Optional<Stock> result = dialog.showAndWait();

                            if (result.isPresent()) {
                                final Stock stock = result.get();
                                setToolbarDisabled(true);

                                // Phase 3 : sauvegarder en background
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
        final Stock selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlerteUtils.afficherAvertissement("Sélection requise", "Veuillez sélectionner un lot de stock à modifier.");
            return;
        }

        setToolbarDisabled(true);

        // Phase 1 : charger les médicaments en background
        executor.execute(new Runnable() {
            public void run() {
                try {
                    final List<Medicament> medicaments = medicamentService.listerMedicaments();

                    // Phase 2 : afficher le dialog sur le thread FX
                    Platform.runLater(new Runnable() {
                        public void run() {
                            setToolbarDisabled(false);
                            StockDialog dialog = new StockDialog(medicaments, selected);
                            Optional<Stock> result = dialog.showAndWait();

                            if (result.isPresent()) {
                                final Stock stock = result.get();
                                setToolbarDisabled(true);

                                // Phase 3 : sauvegarder en background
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
        Stock selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlerteUtils.afficherAvertissement("Sélection requise", "Veuillez sélectionner un lot de stock à supprimer.");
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
        fc.setTitle("Exporter le stock en PDF");
        fc.setInitialFileName("stock.pdf");
        fc.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("PDF", "*.pdf"));
        java.io.File fichier = fc.showSaveDialog(tableView.getScene().getWindow());
        if (fichier == null) return;

        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat(DateFormatUtils.FORMAT_DATE_IU);
        java.util.List<String> colonnes = java.util.Arrays.asList("ID", "M\u00e9dicament", "Quantit\u00e9", "Seuil Min.", "Date P\u00e9remption");
        java.util.List<String[]> lignes = new java.util.ArrayList<String[]>();
        for (Stock s : tableView.getItems()) {
            lignes.add(new String[]{
                String.valueOf(s.getId()),
                s.getMedicament().getNomCommercial(),
                String.valueOf(s.getQuantite()),
                String.valueOf(s.getSeuilMinimum()),
                s.getDatePeremption() != null ? sdf.format(s.getDatePeremption()) : ""
            });
        }
        try {
            com.pharmacie.util.PdfUtils.exporterTable("Stock", colonnes, lignes, fichier, stockList.size());
            AlerteUtils.afficherSucces("Export PDF g\u00e9n\u00e9r\u00e9 : " + fichier.getName());
        } catch (Exception ex) {
            AlerteUtils.afficherErreur("Erreur d'export", ex.getMessage());
        }
    }
}
