package com.pharmacie.controller;

import com.pharmacie.controller.service.MedicamentService;
import com.pharmacie.controller.service.VenteService;
import com.pharmacie.controller.service.dto.LigneVenteDto;
import com.pharmacie.controller.service.dto.VenteResultat;
import com.pharmacie.exception.MedicamentPerimeException;
import com.pharmacie.exception.OrdonnanceRequiseException;
import com.pharmacie.exception.StockInsuffisantException;
import com.pharmacie.model.Medicament;
import com.pharmacie.model.Vente;
import com.pharmacie.util.AlertUtils;
import com.pharmacie.util.Icons;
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
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.util.Callback;

import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Contrôleur pour la gestion des ventes.
 * Délègue la logique métier à VenteService.
 */
public class VentesController {

    // Nouvelle vente
    @FXML private ComboBox<Medicament> medicamentCombo;
    @FXML private Spinner<Integer> quantiteSpinner;
    @FXML private Button addToCartBtn;
    @FXML private TableView<LigneVenteTemp> cartTable;
    @FXML private TableColumn<LigneVenteTemp, String> cartNomCol;
    @FXML private TableColumn<LigneVenteTemp, Integer> cartQteCol;
    @FXML private TableColumn<LigneVenteTemp, String> cartPrixUnitCol;
    @FXML private TableColumn<LigneVenteTemp, String> cartSousTotalCol;
    @FXML private TableColumn<LigneVenteTemp, Void> cartActionCol;
    @FXML private CheckBox ordonnanceCheck;
    @FXML private Label totalLabel;
    @FXML private Button validateBtn;

    // Historique
    @FXML private TextField searchField;
    @FXML private Button refreshBtn;
    @FXML private TableView<Vente> historyTable;
    @FXML private TableColumn<Vente, Integer> histIdCol;
    @FXML private TableColumn<Vente, String> histDateCol;
    @FXML private TableColumn<Vente, String> histMontantCol;
    @FXML private TableColumn<Vente, String> histOrdonnanceCol;

    private ObservableList<Vente> ventesList;
    private FilteredList<Vente> filteredVentesList;
    private ObservableList<LigneVenteTemp> cartItems;
    private VenteService venteService;
    private MedicamentService medicamentService;

    @FXML
    public void initialize() {
        this.venteService = new VenteService();
        this.medicamentService = new MedicamentService();
        this.ventesList = FXCollections.observableArrayList();
        this.cartItems = FXCollections.observableArrayList();

        setupIcons();
        setupSpinner();
        setupMedicamentCombo();
        setupCartTable();
        setupHistoryTable();
        setupSearch();
        loadData();
    }

    private void setupIcons() {
        if (addToCartBtn != null) {
            addToCartBtn.setGraphic(Icons.add());
        }
        if (refreshBtn != null) {
            refreshBtn.setGraphic(Icons.refresh());
        }
    }

    private void setupSpinner() {
        quantiteSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 100, 1));
        quantiteSpinner.setEditable(true);
    }

    private void setupMedicamentCombo() {
        try {
            List<Medicament> medicaments = medicamentService.listerMedicaments();
            medicamentCombo.setItems(FXCollections.observableArrayList(medicaments));
            medicamentCombo.setCellFactory(new Callback<javafx.scene.control.ListView<Medicament>, ListCell<Medicament>>() {
                @Override
                public ListCell<Medicament> call(javafx.scene.control.ListView<Medicament> param) {
                    return new ListCell<Medicament>() {
                        @Override
                        protected void updateItem(Medicament item, boolean empty) {
                            super.updateItem(item, empty);
                            if (empty || item == null) {
                                setText(null);
                            } else {
                                setText(item.getNomCommercial() + " - " + item.getDosage());
                            }
                        }
                    };
                }
            });
            medicamentCombo.setButtonCell(new ListCell<Medicament>() {
                @Override
                protected void updateItem(Medicament item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                    } else {
                        setText(item.getNomCommercial() + " - " + item.getDosage());
                    }
                }
            });
        } catch (SQLException e) {
            AlertUtils.showError("Erreur", "Impossible de charger les médicaments: " + e.getMessage());
        }
    }

    private void setupCartTable() {
        TableViewHelper.configureNoReorder(cartTable);

        cartNomCol.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<LigneVenteTemp, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<LigneVenteTemp, String> cellData) {
                return new SimpleStringProperty(cellData.getValue().getMedicament().getNomCommercial());
            }
        });

        cartQteCol.setCellValueFactory(new PropertyValueFactory<LigneVenteTemp, Integer>("quantite"));

        cartPrixUnitCol.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<LigneVenteTemp, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<LigneVenteTemp, String> cellData) {
                return new SimpleStringProperty(String.format("%.2f €", cellData.getValue().getPrixUnitaire()));
            }
        });

        cartSousTotalCol.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<LigneVenteTemp, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<LigneVenteTemp, String> cellData) {
                return new SimpleStringProperty(String.format("%.2f €", cellData.getValue().getSousTotal()));
            }
        });

        cartActionCol.setCellFactory(new Callback<TableColumn<LigneVenteTemp, Void>, TableCell<LigneVenteTemp, Void>>() {
            @Override
            public TableCell<LigneVenteTemp, Void> call(TableColumn<LigneVenteTemp, Void> param) {
                return new TableCell<LigneVenteTemp, Void>() {
                    private final Button deleteBtn = new Button("X");

                    {
                        deleteBtn.getStyleClass().add("danger");
                        deleteBtn.getStyleClass().add("btn-compact");
                        deleteBtn.setOnAction(new EventHandler<ActionEvent>() {
                            @Override
                            public void handle(ActionEvent e) {
                                LigneVenteTemp item = getTableView().getItems().get(getIndex());
                                cartItems.remove(item);
                                updateTotal();
                            }
                        });
                    }

                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        setGraphic(empty ? null : deleteBtn);
                    }
                };
            }
        });

        cartTable.setItems(cartItems);
    }

    private void setupHistoryTable() {
        TableViewHelper.configureNoReorder(historyTable);

        histIdCol.setCellValueFactory(new PropertyValueFactory<Vente, Integer>("id"));

        histDateCol.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<Vente, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<Vente, String> cellData) {
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
                return new SimpleStringProperty(sdf.format(cellData.getValue().getDateHeure()));
            }
        });

        histMontantCol.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<Vente, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<Vente, String> cellData) {
                return new SimpleStringProperty(String.format("%.2f €", cellData.getValue().getMontantTotal()));
            }
        });

        histOrdonnanceCol.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<Vente, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<Vente, String> cellData) {
                return new SimpleStringProperty(cellData.getValue().isSurOrdonnance() ? "Oui" : "Non");
            }
        });

        historyTable.setRowFactory(new Callback<TableView<Vente>, TableRow<Vente>>() {
            @Override
            public TableRow<Vente> call(TableView<Vente> tv) {
                TableRow<Vente> row = new TableRow<Vente>();
                row.setOnMouseClicked(new EventHandler<MouseEvent>() {
                    @Override
                    public void handle(MouseEvent event) {
                        if (event.getClickCount() == 2 && !row.isEmpty()) {
                            showVenteDetails(row.getItem());
                        }
                    }
                });
                return row;
            }
        });

    }

    private void setupSearch() {
        if (searchField != null) {
            searchField.textProperty().addListener(new ChangeListener<String>() {
                @Override
                public void changed(ObservableValue<? extends String> obs, String old, String newVal) {
                    filterHistory(newVal);
                }
            });
        }
    }

    private void filterHistory(final String search) {
        if (filteredVentesList == null) {
            return;
        }

        filteredVentesList.setPredicate(new Predicate<Vente>() {
            @Override
            public boolean test(Vente vente) {
                if (search == null || search.isEmpty()) {
                    return true;
                }

                String lowerSearch = search.toLowerCase();

                // Recherche par date
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
                if (sdf.format(vente.getDateHeure()).toLowerCase().contains(lowerSearch)) {
                    return true;
                }

                // Recherche par montant
                if (String.format("%.2f", vente.getMontantTotal()).contains(lowerSearch)) {
                    return true;
                }

                // Recherche par ordonnance
                String ordonnanceText = vente.isSurOrdonnance() ? "oui" : "non";
                if (ordonnanceText.contains(lowerSearch)) {
                    return true;
                }

                // Recherche par ID
                if (String.valueOf(vente.getId()).contains(lowerSearch)) {
                    return true;
                }

                // Recherche par nom de médicament dans les lignes de vente
                try {
                    List<com.pharmacie.model.LigneVente> lignesVente = venteService.listerLignesVente(vente.getId());
                    for (com.pharmacie.model.LigneVente lv : lignesVente) {
                        if (lv.getMedicament().getNomCommercial().toLowerCase().contains(lowerSearch)) {
                            return true;
                        }
                    }
                } catch (SQLException e) {
                    // Ignorer les erreurs de recherche
                }

                return false;
            }
        });
    }

    private void showVenteDetails(Vente vente) {
        if (vente == null) {
            return;
        }
        VenteDetailsDialog dialog = new VenteDetailsDialog(venteService, vente);
        dialog.showAndWait();
    }

    private void loadData() {
        try {
            List<Vente> ventes = venteService.listerVentes();
            ventesList.clear();
            ventesList.addAll(ventes);

            filteredVentesList = new FilteredList<Vente>(ventesList, new Predicate<Vente>() {
                @Override
                public boolean test(Vente v) {
                    return true;
                }
            });
            historyTable.setItems(filteredVentesList);
        } catch (SQLException e) {
            AlertUtils.showError("Erreur", "Impossible de charger l'historique: " + e.getMessage());
        }
    }

    @FXML
    private void handleAddToCart() {
        Medicament selected = medicamentCombo.getValue();
        if (selected == null) {
            AlertUtils.showWarning("Sélection requise", "Veuillez sélectionner un médicament.");
            return;
        }

        int quantite = quantiteSpinner.getValue();
        double prixUnit = selected.getPrixPublic();
        double sousTotal = prixUnit * quantite;

        // Check if already in cart
        for (LigneVenteTemp item : cartItems) {
            if (item.getMedicament().getId().equals(selected.getId())) {
                item.setQuantite(item.getQuantite() + quantite);
                item.setSousTotal(item.getPrixUnitaire() * item.getQuantite());
                cartTable.refresh();
                updateTotal();
                return;
            }
        }

        LigneVenteTemp ligne = new LigneVenteTemp(selected, quantite, prixUnit, sousTotal);
        cartItems.add(ligne);
        updateTotal();

        // Reset form
        medicamentCombo.setValue(null);
        quantiteSpinner.getValueFactory().setValue(1);
    }

    private void updateTotal() {
        double total = 0;
        for (LigneVenteTemp item : cartItems) {
            total = total + item.getSousTotal();
        }
        totalLabel.setText(String.format("Total: %.2f €", total));
    }

    @FXML
    private void handleValidateSale() {
        if (cartItems.isEmpty()) {
            AlertUtils.showWarning("Panier vide", "Ajoutez des médicaments au panier avant de valider.");
            return;
        }

        // Convert cart items to DTOs for the service
        List<LigneVenteDto> lignesDto = new ArrayList<LigneVenteDto>();
        for (LigneVenteTemp item : cartItems) {
            lignesDto.add(new LigneVenteDto(
                item.getMedicament(),
                item.getQuantite(),
                item.getPrixUnitaire()
            ));
        }

        try {
            // Delegate to service
            VenteResultat resultat = venteService.creerVente(lignesDto, ordonnanceCheck.isSelected());

            AlertUtils.showSuccess("Vente enregistrée avec succès! (N° " + resultat.getVente().getId() + ")");

            // Show alert if any stock is below threshold
            if (resultat.hasAlertes()) {
                StringBuilder alertesStock = new StringBuilder();
                for (String nomMedicament : resultat.getAlertesStockBas()) {
                    alertesStock.append("- ").append(nomMedicament).append("\n");
                }
                AlertUtils.showWarning("Alerte Stock Bas",
                    "Les médicaments suivants sont sous le seuil minimum:\n" + alertesStock.toString());
            }

            // Clear cart
            cartItems.clear();
            ordonnanceCheck.setSelected(false);
            updateTotal();
            loadData();

        } catch (OrdonnanceRequiseException e) {
            AlertUtils.showWarning("Ordonnance requise", e.getMessage());
        } catch (StockInsuffisantException e) {
            AlertUtils.showWarning("Stock insuffisant", e.getMessage());
        } catch (MedicamentPerimeException e) {
            AlertUtils.showWarning("Stock indisponible", e.getMessage());
        } catch (SQLException e) {
            AlertUtils.showError("Erreur", "Impossible d'enregistrer la vente: " + e.getMessage());
        }
    }

    @FXML
    private void handleActualiser() {
        loadData();
    }

    // Temporary class for cart items (UI only)
    public static class LigneVenteTemp {
        private Medicament medicament;
        private int quantite;
        private double prixUnitaire;
        private double sousTotal;

        public LigneVenteTemp(Medicament medicament, int quantite, double prixUnitaire, double sousTotal) {
            this.medicament = medicament;
            this.quantite = quantite;
            this.prixUnitaire = prixUnitaire;
            this.sousTotal = sousTotal;
        }

        public Medicament getMedicament() {
            return medicament;
        }

        public int getQuantite() {
            return quantite;
        }

        public void setQuantite(int quantite) {
            this.quantite = quantite;
        }

        public double getPrixUnitaire() {
            return prixUnitaire;
        }

        public double getSousTotal() {
            return sousTotal;
        }

        public void setSousTotal(double sousTotal) {
            this.sousTotal = sousTotal;
        }
    }
}
