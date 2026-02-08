package com.pharmacie.controller;

import com.pharmacie.controller.service.MedicamentService;
import com.pharmacie.controller.service.StockService;
import com.pharmacie.view.dialogs.StockDialog;
import com.pharmacie.exception.DroitsInsuffisantsException;
import com.pharmacie.model.Medicament;
import com.pharmacie.model.Stock;
import com.pharmacie.util.AlertUtils;
import com.pharmacie.util.DateFormatConstants;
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
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.application.Platform;
import javafx.util.Callback;

import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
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

    private final ExecutorService executor = ExecutorFactory.creerExecutor(1);

    @FXML
    public void initialize() {
        this.stockService = new StockService();
        this.medicamentService = new MedicamentService();
        this.stockList = FXCollections.observableArrayList();

        setupIcons();
        setupFilterCombo();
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

    private void setupFilterCombo() {
        filterCombo.getItems().addAll("Tous", "Stock bas",
                "Péremption proche (<" + DateFormatConstants.SEUIL_PEREMPTION_CRITIQUE_JOURS + "j)",
                "Stock critique");
        filterCombo.setValue("Tous");
        filterCombo.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                applyFilters();
            }
        });
    }

    private void setupTable() {
        TableViewHelper.configureNoReorder(tableView);

        idCol.setCellValueFactory(new PropertyValueFactory<Stock, Integer>("id"));

        medicamentCol.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<Stock, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<Stock, String> cellData) {
                return new SimpleStringProperty(cellData.getValue().getMedicament().getNomCommercial());
            }
        });

        dosageCol.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<Stock, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<Stock, String> cellData) {
                return new SimpleStringProperty(cellData.getValue().getMedicament().getDosage());
            }
        });

        quantiteCol.setCellValueFactory(new PropertyValueFactory<Stock, Integer>("quantite"));
        seuilCol.setCellValueFactory(new PropertyValueFactory<Stock, Integer>("seuilMinimum"));

        statutCol.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<Stock, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<Stock, String> cellData) {
                Stock stock = cellData.getValue();
                if (stock.getQuantite() == 0) {
                    return new SimpleStringProperty("RUPTURE");
                } else if (stock.estEnAlerte()) {
                    return new SimpleStringProperty("BAS");
                } else {
                    return new SimpleStringProperty("OK");
                }
            }
        });
        statutCol.setCellFactory(new Callback<TableColumn<Stock, String>, TableCell<Stock, String>>() {
            @Override
            public TableCell<Stock, String> call(TableColumn<Stock, String> col) {
                return new TableCell<Stock, String>() {
                    @Override
                    protected void updateItem(String item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || item == null) {
                            setText(null);
                            setStyle("");
                        } else {
                            setText(item);
                            if ("RUPTURE".equals(item)) {
                                setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                            } else if ("BAS".equals(item)) {
                                setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold;");
                            } else {
                                setStyle("-fx-text-fill: #27ae60;");
                            }
                        }
                    }
                };
            }
        });

        peremptionCol.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<Stock, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<Stock, String> cellData) {
                SimpleDateFormat sdf = new SimpleDateFormat(DateFormatConstants.UI_DATE);
                return new SimpleStringProperty(sdf.format(cellData.getValue().getDatePeremption()));
            }
        });
        peremptionCol.setCellFactory(new Callback<TableColumn<Stock, String>, TableCell<Stock, String>>() {
            @Override
            public TableCell<Stock, String> call(TableColumn<Stock, String> col) {
                return new TableCell<Stock, String>() {
                    @Override
                    protected void updateItem(String item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || item == null) {
                            setText(null);
                            setStyle("");
                        } else {
                            setText(item);
                            Stock stock = getTableRow().getItem();
                            if (stock != null) {
                                long daysUntilExpiry = getDaysUntilExpiry(stock.getDatePeremption());
                                if (daysUntilExpiry < 0) {
                                    setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                                } else if (daysUntilExpiry < DateFormatConstants.SEUIL_PEREMPTION_CRITIQUE_JOURS) {
                                    setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold;");
                                } else {
                                    setStyle("");
                                }
                            }
                        }
                    }
                };
            }
        });

        joursCol.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<Stock, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<Stock, String> cellData) {
                long days = getDaysUntilExpiry(cellData.getValue().getDatePeremption());
                if (days < 0) {
                    return new SimpleStringProperty("EXPIRE (" + Math.abs(days) + "j)");
                }
                return new SimpleStringProperty(days + " jours");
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

    private long getDaysUntilExpiry(Date expiryDate) {
        long diffInMillies = expiryDate.getTime() - new Date().getTime();
        return TimeUnit.DAYS.convert(diffInMillies, TimeUnit.MILLISECONDS);
    }

    private void loadData() {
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
                            applyFilters();
                        }
                    });
                } catch (final SQLException e) {
                    Platform.runLater(new Runnable() {
                        public void run() {
                            AlertUtils.showError("Erreur de chargement", "Impossible de charger le stock: " + e.getMessage());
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
                        matchesFilter = getDaysUntilExpiry(stock.getDatePeremption()) < DateFormatConstants.SEUIL_PEREMPTION_CRITIQUE_JOURS;
                    } else if ("Stock critique".equals(filter)) {
                        matchesFilter = stock.getQuantite() == 0;
                    }
                }

                return matchesSearch && matchesFilter;
            }
        });
    }

    @FXML
    private void handleAjouter() {
        addBtn.setDisable(true);

        // Phase 1 : charger les médicaments en background
        executor.execute(new Runnable() {
            public void run() {
                try {
                    final List<Medicament> medicaments = medicamentService.listerMedicaments();

                    // Phase 2 : afficher le dialog sur le thread FX
                    Platform.runLater(new Runnable() {
                        public void run() {
                            addBtn.setDisable(false);
                            StockDialog dialog = new StockDialog(medicaments, null);
                            Optional<Stock> result = dialog.showAndWait();

                            if (result.isPresent()) {
                                final Stock stock = result.get();
                                addBtn.setDisable(true);

                                // Phase 3 : sauvegarder en background
                                executor.execute(new Runnable() {
                                    public void run() {
                                        try {
                                            stockService.creerStock(stock);
                                            Platform.runLater(new Runnable() {
                                                public void run() {
                                                    addBtn.setDisable(false);
                                                    loadData();
                                                    AlertUtils.showSuccess("Lot de stock ajouté avec succès!");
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
                                                    AlertUtils.showError("Erreur", "Impossible d'ajouter le stock: " + e.getMessage());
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
                            addBtn.setDisable(false);
                            AlertUtils.showError("Erreur", "Impossible de charger les médicaments: " + e.getMessage());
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
            AlertUtils.showWarning("Sélection requise", "Veuillez sélectionner un lot de stock à modifier.");
            return;
        }

        editBtn.setDisable(true);

        // Phase 1 : charger les médicaments en background
        executor.execute(new Runnable() {
            public void run() {
                try {
                    final List<Medicament> medicaments = medicamentService.listerMedicaments();

                    // Phase 2 : afficher le dialog sur le thread FX
                    Platform.runLater(new Runnable() {
                        public void run() {
                            editBtn.setDisable(false);
                            StockDialog dialog = new StockDialog(medicaments, selected);
                            Optional<Stock> result = dialog.showAndWait();

                            if (result.isPresent()) {
                                final Stock stock = result.get();
                                editBtn.setDisable(true);

                                // Phase 3 : sauvegarder en background
                                executor.execute(new Runnable() {
                                    public void run() {
                                        try {
                                            stockService.modifierStock(stock);
                                            Platform.runLater(new Runnable() {
                                                public void run() {
                                                    editBtn.setDisable(false);
                                                    loadData();
                                                    AlertUtils.showSuccess("Stock modifié avec succès!");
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
                                                    AlertUtils.showError("Erreur", "Impossible de modifier le stock: " + e.getMessage());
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
                            editBtn.setDisable(false);
                            AlertUtils.showError("Erreur", "Impossible de charger les médicaments: " + e.getMessage());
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
            AlertUtils.showWarning("Sélection requise", "Veuillez sélectionner un lot de stock à supprimer.");
            return;
        }
        boolean confirm = AlertUtils.showConfirm(
                "Supprimer ce lot de stock?",
                "Voulez-vous vraiment supprimer ce lot de \"" + selected.getMedicament().getNomCommercial() + "\"?"
        );
        if (confirm) {
            final int stockId = selected.getId();
            deleteBtn.setDisable(true);
            executor.execute(new Runnable() {
                public void run() {
                    try {
                        stockService.supprimerStock(stockId);
                        Platform.runLater(new Runnable() {
                            public void run() {
                                deleteBtn.setDisable(false);
                                loadData();
                                AlertUtils.showSuccess("Lot de stock supprimé!");
                            }
                        });
                    } catch (final DroitsInsuffisantsException e) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                deleteBtn.setDisable(false);
                                AlertUtils.showWarning("Droits insuffisants", e.getMessage());
                            }
                        });
                    } catch (final SQLException e) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                deleteBtn.setDisable(false);
                                AlertUtils.showError("Erreur", "Impossible de supprimer le stock: " + e.getMessage());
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
