package com.pharmacie.controller;

import com.pharmacie.controller.service.MedicamentService;
import com.pharmacie.controller.service.StockService;
import com.pharmacie.exception.DroitsInsuffisantsException;
import com.pharmacie.model.Medicament;
import com.pharmacie.model.Stock;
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
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.application.Platform;
import javafx.scene.layout.GridPane;
import javafx.util.Callback;

import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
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

    private final ExecutorService executor = Executors.newFixedThreadPool(1, new ThreadFactory() {
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r);
            t.setDaemon(true);
            return t;
        }
    });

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

    private void setupFilterCombo() {
        filterCombo.getItems().addAll("Tous", "Stock bas", "Péremption proche (<30j)", "Stock critique");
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
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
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
                                } else if (daysUntilExpiry < 30) {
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
                    } else if ("Péremption proche (<30j)".equals(filter)) {
                        matchesFilter = getDaysUntilExpiry(stock.getDatePeremption()) < 30;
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
        StockDialog dialog = new StockDialog(null);
        Optional<Stock> result = dialog.showAndWait();

        if (result.isPresent()) {
            final Stock stock = result.get();
            addBtn.setDisable(true);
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

    @FXML
    private void handleModifier() {
        Stock selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtils.showWarning("Sélection requise", "Veuillez sélectionner un lot de stock à modifier.");
            return;
        }

        StockDialog dialog = new StockDialog(selected);
        Optional<Stock> result = dialog.showAndWait();

        if (result.isPresent()) {
            final Stock stock = result.get();
            editBtn.setDisable(true);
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

    // ==================== DIALOG INNER CLASS ====================

    private class StockDialog extends Dialog<Stock> {

        private static final String APP_CSS = "/css/dashboard.css";

        private ComboBox<Medicament> medicamentCombo;
        private Spinner<Integer> quantiteSpinner;
        private Spinner<Integer> seuilSpinner;
        private DatePicker peremptionPicker;

        private Stock stock;

        public StockDialog(Stock stock) {
            this.stock = stock;

            setTitle(stock == null ? "Ajouter un lot de stock" : "Modifier le stock");
            setHeaderText(stock == null ? "Nouveau lot" : "Modification du lot");

            try {
                getDialogPane().getStylesheets().add(getClass().getResource(APP_CSS).toExternalForm());
            } catch (Exception e) {
                // Ignore
            }

            final ButtonType saveButtonType = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
            getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

            GridPane grid = new GridPane();
            grid.setHgap(15);
            grid.setVgap(15);
            grid.setPadding(new Insets(20));

            // Medicament combo
            medicamentCombo = new ComboBox<Medicament>();
            medicamentCombo.setPrefWidth(250);
            try {
                List<Medicament> medicaments = medicamentService.listerMedicaments();
                medicamentCombo.setItems(FXCollections.observableArrayList(medicaments));
                medicamentCombo.setCellFactory(new Callback<ListView<Medicament>, ListCell<Medicament>>() {
                    @Override
                    public ListCell<Medicament> call(ListView<Medicament> param) {
                        return new ListCell<Medicament>() {
                            @Override
                            protected void updateItem(Medicament item, boolean empty) {
                                super.updateItem(item, empty);
                                setText(empty || item == null ? null : item.getNomCommercial() + " - " + item.getDosage());
                            }
                        };
                    }
                });
                medicamentCombo.setButtonCell(new ListCell<Medicament>() {
                    @Override
                    protected void updateItem(Medicament item, boolean empty) {
                        super.updateItem(item, empty);
                        setText(empty || item == null ? null : item.getNomCommercial() + " - " + item.getDosage());
                    }
                });
            } catch (SQLException e) {
                // Ignore
            }

            // Spinners
            quantiteSpinner = new Spinner<Integer>(0, 10000, 0);
            quantiteSpinner.setEditable(true);
            quantiteSpinner.setPrefWidth(120);

            seuilSpinner = new Spinner<Integer>(1, 1000, 10);
            seuilSpinner.setEditable(true);
            seuilSpinner.setPrefWidth(120);

            // Date picker
            peremptionPicker = new DatePicker();
            peremptionPicker.setPrefWidth(150);

            // Fill fields if editing
            if (stock != null) {
                for (Medicament m : medicamentCombo.getItems()) {
                    if (m.getId().equals(stock.getMedicament().getId())) {
                        medicamentCombo.setValue(m);
                        break;
                    }
                }
                quantiteSpinner.getValueFactory().setValue(stock.getQuantite());
                seuilSpinner.getValueFactory().setValue(stock.getSeuilMinimum());
                // Convert Date to LocalDate
                LocalDate localDate = stock.getDatePeremption().toInstant()
                    .atZone(ZoneId.systemDefault()).toLocalDate();
                peremptionPicker.setValue(localDate);
            }

            grid.add(new Label("Médicament *"), 0, 0);
            grid.add(medicamentCombo, 1, 0);
            grid.add(new Label("Quantité *"), 0, 1);
            grid.add(quantiteSpinner, 1, 1);
            grid.add(new Label("Seuil minimum *"), 0, 2);
            grid.add(seuilSpinner, 1, 2);
            grid.add(new Label("Date péremption *"), 0, 3);
            grid.add(peremptionPicker, 1, 3);

            getDialogPane().setContent(grid);

            // Validation
            final Button saveButton = (Button) getDialogPane().lookupButton(saveButtonType);
            saveButton.setDisable(true);

            medicamentCombo.valueProperty().addListener(new ChangeListener<Medicament>() {
                @Override
                public void changed(ObservableValue<? extends Medicament> obs, Medicament old, Medicament newVal) {
                    validateForm(saveButton);
                }
            });
            peremptionPicker.valueProperty().addListener(new ChangeListener<LocalDate>() {
                @Override
                public void changed(ObservableValue<? extends LocalDate> obs, LocalDate old, LocalDate newVal) {
                    validateForm(saveButton);
                }
            });

            validateForm(saveButton);

            setResultConverter(new Callback<ButtonType, Stock>() {
                @Override
                public Stock call(ButtonType dialogButton) {
                    if (dialogButton == saveButtonType) {
                        return createStock();
                    }
                    return null;
                }
            });
        }

        private void validateForm(Button saveButton) {
            boolean valid = medicamentCombo.getValue() != null
                && peremptionPicker.getValue() != null;
            saveButton.setDisable(!valid);
        }

        private Stock createStock() {
            Stock s = new Stock();
            if (stock != null) {
                s.setId(stock.getId());
            }
            s.setMedicament(medicamentCombo.getValue());
            s.setQuantite(quantiteSpinner.getValue());
            s.setSeuilMinimum(seuilSpinner.getValue());
            // Convert LocalDate to Date
            LocalDate localDate = peremptionPicker.getValue();
            Date date = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
            s.setDatePeremption(date);
            return s;
        }
    }
}
