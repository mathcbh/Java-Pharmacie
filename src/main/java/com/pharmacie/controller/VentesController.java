package com.pharmacie.controller;

import com.pharmacie.controller.service.MedicamentService;
import com.pharmacie.controller.service.VenteService;
import com.pharmacie.model.LigneVente;
import com.pharmacie.view.components.ActionButtonCell;
import com.pharmacie.view.components.BooleanCellFactory;
import com.pharmacie.view.components.CurrencyCellFactory;
import com.pharmacie.view.components.DateCellFactory;
import com.pharmacie.view.components.DoubleClickRowFactory;
import com.pharmacie.view.components.MedicamentListCell;
import com.pharmacie.view.components.NestedPropertyCellFactory;
import com.pharmacie.util.VenteRechercheHelper;
import com.pharmacie.view.dialogs.VenteDetailsDialog;
import com.pharmacie.controller.service.dto.LigneVenteDto;
import com.pharmacie.controller.service.dto.VenteResultat;
import com.pharmacie.exception.MedicamentPerimeException;
import com.pharmacie.exception.OrdonnanceRequiseException;
import com.pharmacie.exception.StockInsuffisantException;
import com.pharmacie.model.Medicament;
import com.pharmacie.model.Vente;
import com.pharmacie.util.AlerteUtils;
import com.pharmacie.util.DateFormatUtils;
import com.pharmacie.util.ExecutorFactory;
import com.pharmacie.util.FormatUtils;
import com.pharmacie.util.IconeUtils;
import com.pharmacie.util.TableViewHelper;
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
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.application.Platform;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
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
    @FXML private Button clearCartBtn;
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
    /** Cache des lignes de vente par ID de vente, pré-chargé pour éviter des requêtes DB dans le filtre. */
    private Map<Integer, List<com.pharmacie.model.LigneVente>> lignesVenteCache;

    private final ExecutorService executor = ExecutorFactory.creerExecutor(2);

    @FXML
    public void initialize() {
        this.venteService = new VenteService();
        this.medicamentService = new MedicamentService();
        this.ventesList = FXCollections.observableArrayList();
        this.cartItems = FXCollections.observableArrayList();

        configurerIcones();
        configurerSpinner();
        configurerComboMedicament();
        configurerTablePanier();
        configurerTableHistorique();
        configurerRecherche();
        com.pharmacie.view.components.SearchField.encapsuler(searchField);
        chargerDonnees();
    }

    private void configurerIcones() {
        if (addToCartBtn != null) {
            addToCartBtn.setGraphic(IconeUtils.ajouter());
        }
        if (refreshBtn != null) {
            refreshBtn.setGraphic(IconeUtils.rafraichir());
        }
    }

    private void configurerSpinner() {
        quantiteSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 100, 1));
        quantiteSpinner.setEditable(true);
    }

    private void configurerComboMedicament() {
        medicamentCombo.setCellFactory(MedicamentListCell.fabrique());
        medicamentCombo.setButtonCell(new MedicamentListCell());

        executor.execute(new Runnable() {
            public void run() {
                try {
                    final List<Medicament> medicaments = medicamentService.listerMedicaments();
                    Platform.runLater(new Runnable() {
                        public void run() {
                            medicamentCombo.setItems(FXCollections.observableArrayList(medicaments));
                        }
                    });
                } catch (final SQLException e) {
                    Platform.runLater(new Runnable() {
                        public void run() {
                            AlerteUtils.afficherErreur("Erreur", "Impossible de charger les médicaments: " + e.getMessage());
                        }
                    });
                }
            }
        });
    }

    private void configurerTablePanier() {
        TableViewHelper.configurerSansReordonnancement(cartTable);

        cartNomCol.setCellValueFactory(new NestedPropertyCellFactory<LigneVenteTemp>(new NestedPropertyCellFactory.ExtracteurChaine<LigneVenteTemp>() {
            @Override
            public String extraire(LigneVenteTemp item) {
                return item.getMedicament().getNomCommercial();
            }
        }));

        cartQteCol.setCellValueFactory(new PropertyValueFactory<LigneVenteTemp, Integer>("quantite"));

        cartPrixUnitCol.setCellValueFactory(new CurrencyCellFactory<LigneVenteTemp>(new CurrencyCellFactory.ExtracteurValeur<LigneVenteTemp>() {
            @Override
            public double extraire(LigneVenteTemp item) {
                return item.getPrixUnitaire();
            }
        }));

        cartSousTotalCol.setCellValueFactory(new CurrencyCellFactory<LigneVenteTemp>(new CurrencyCellFactory.ExtracteurValeur<LigneVenteTemp>() {
            @Override
            public double extraire(LigneVenteTemp item) {
                return item.getSousTotal();
            }
        }));

        cartActionCol.setCellFactory(ActionButtonCell.fabrique(cartItems, new Runnable() {
            @Override
            public void run() {
                mettreAJourTotal();
            }
        }));

        cartTable.setItems(cartItems);
    }

    private void configurerTableHistorique() {
        TableViewHelper.configurerSansReordonnancement(historyTable);

        histIdCol.setCellValueFactory(new PropertyValueFactory<Vente, Integer>("id"));

        histDateCol.setCellValueFactory(new DateCellFactory<Vente>(new DateCellFactory.ExtracteurDate<Vente>() {
            @Override
            public Date extraire(Vente v) {
                return v.getDateHeure();
            }
        }, DateFormatUtils.FORMAT_DATE_HEURE_IU));

        histMontantCol.setCellValueFactory(new CurrencyCellFactory<Vente>(new CurrencyCellFactory.ExtracteurValeur<Vente>() {
            @Override
            public double extraire(Vente v) {
                return v.getMontantTotal();
            }
        }));

        histOrdonnanceCol.setCellValueFactory(new BooleanCellFactory<Vente>(new BooleanCellFactory.ExtracteurBooleen<Vente>() {
            @Override
            public boolean extraire(Vente v) {
                return v.isSurOrdonnance();
            }
        }));

        historyTable.setRowFactory(new DoubleClickRowFactory<Vente>(new DoubleClickRowFactory.ActionLigne<Vente>() {
            @Override
            public void executer(Vente item) {
                afficherDetailsVente(item);
            }
        }));

        javafx.scene.control.ContextMenu histContextMenu = new javafx.scene.control.ContextMenu();
        javafx.scene.control.MenuItem detailsItem = new javafx.scene.control.MenuItem("Voir détails");
        detailsItem.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                afficherDetailsVente(historyTable.getSelectionModel().getSelectedItem());
            }
        });
        javafx.scene.control.MenuItem histRefreshItem = new javafx.scene.control.MenuItem("Actualiser");
        histRefreshItem.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                handleActualiser();
            }
        });
        histContextMenu.getItems().addAll(detailsItem, new javafx.scene.control.SeparatorMenuItem(), histRefreshItem);
        historyTable.setContextMenu(histContextMenu);

    }

    private void configurerRecherche() {
        if (searchField != null) {
            searchField.textProperty().addListener(new ChangeListener<String>() {
                @Override
                public void changed(ObservableValue<? extends String> obs, String old, String newVal) {
                    filtrerHistorique(newVal);
                }
            });
        }
    }

    private void filtrerHistorique(final String search) {
        if (filteredVentesList == null) {
            return;
        }

        filteredVentesList.setPredicate(new Predicate<Vente>() {
            @Override
            public boolean test(Vente vente) {
                if (search == null || search.isEmpty()) {
                    return true;
                }

                java.util.List<com.pharmacie.model.LigneVente> lignes =
                        lignesVenteCache != null ? lignesVenteCache.get(vente.getId()) : null;
                return VenteRechercheHelper.correspond(vente, search.toLowerCase(), lignes);
            }
        });

        if (filteredVentesList.isEmpty()) {
            if (ventesList.isEmpty()) {
                historyTable.setPlaceholder(com.pharmacie.view.components.EmptyState.aucuneDonnee("vente"));
            } else {
                historyTable.setPlaceholder(com.pharmacie.view.components.EmptyState.aucunResultat(search != null ? search : ""));
            }
        }
    }

    private void afficherDetailsVente(Vente vente) {
        if (vente == null) {
            return;
        }
        List<LigneVente> lignes = lignesVenteCache != null
            ? lignesVenteCache.get(vente.getId()) : null;
        if (lignes == null) {
            lignes = new ArrayList<LigneVente>();
        }
        VenteDetailsDialog dialog = new VenteDetailsDialog(vente, lignes);
        dialog.showAndWait();
    }

    private void chargerDonnees() {
        historyTable.setPlaceholder(com.pharmacie.view.components.EmptyState.chargement());
        executor.execute(new Runnable() {
            public void run() {
                try {
                    final List<Vente> ventes = venteService.listerVentes();

                    // Pré-charger toutes les lignes de vente en background
                    // pour éviter des requêtes DB dans le filtre de recherche
                    final Map<Integer, List<com.pharmacie.model.LigneVente>> cache =
                            new HashMap<Integer, List<com.pharmacie.model.LigneVente>>();
                    for (Vente v : ventes) {
                        try {
                            cache.put(v.getId(), venteService.listerLignesVente(v.getId()));
                        } catch (SQLException e) {
                            cache.put(v.getId(), new ArrayList<com.pharmacie.model.LigneVente>());
                        }
                    }

                    Platform.runLater(new Runnable() {
                        public void run() {
                            lignesVenteCache = cache;
                            ventesList.clear();
                            ventesList.addAll(ventes);
                            filteredVentesList = new FilteredList<Vente>(ventesList, new Predicate<Vente>() {
                                @Override
                                public boolean test(Vente v) {
                                    return true;
                                }
                            });
                            historyTable.setItems(filteredVentesList);
                            if (ventesList.isEmpty()) {
                                historyTable.setPlaceholder(com.pharmacie.view.components.EmptyState.aucuneDonnee("vente"));
                            }
                        }
                    });
                } catch (final SQLException e) {
                    Platform.runLater(new Runnable() {
                        public void run() {
                            AlerteUtils.afficherErreur("Erreur", "Impossible de charger l'historique: " + e.getMessage());
                        }
                    });
                }
            }
        });
    }

    @FXML
    private void handleAjouterAuPanier() {
        Medicament selected = medicamentCombo.getValue();
        if (selected == null) {
            AlerteUtils.afficherAvertissement("Sélection requise", "Veuillez sélectionner un médicament.");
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
                mettreAJourTotal();
                return;
            }
        }

        LigneVenteTemp ligne = new LigneVenteTemp(selected, quantite, prixUnit, sousTotal);
        cartItems.add(ligne);
        mettreAJourTotal();

        // Reset form
        medicamentCombo.setValue(null);
        quantiteSpinner.getValueFactory().setValue(1);
    }

    private void mettreAJourTotal() {
        double total = 0;
        for (LigneVenteTemp item : cartItems) {
            total = total + item.getSousTotal();
        }
        totalLabel.setText(FormatUtils.formaterTotal(total));
    }

    @FXML
    private void handleValiderVente() {
        if (cartItems.isEmpty()) {
            AlerteUtils.afficherAvertissement("Panier vide", "Ajoutez des médicaments au panier avant de valider.");
            return;
        }

        // Convert cart items to DTOs for the service (sur le thread FX)
        final List<LigneVenteDto> lignesDto = new ArrayList<LigneVenteDto>();
        for (LigneVenteTemp item : cartItems) {
            lignesDto.add(new LigneVenteDto(
                item.getMedicament(),
                item.getQuantite(),
                item.getPrixUnitaire()
            ));
        }
        final boolean surOrdonnance = ordonnanceCheck.isSelected();

        validateBtn.setDisable(true);

        // Thread A : exécute la vente en background
        final VenteResultat[] resultatHolder = new VenteResultat[1];
        final Exception[] exceptionHolder = new Exception[1];

        final Thread venteThread = new Thread(new Runnable() {
            public void run() {
                try {
                    resultatHolder[0] = venteService.creerVente(lignesDto, surOrdonnance);
                } catch (Exception e) {
                    exceptionHolder[0] = e;
                }
            }
        });
        venteThread.setDaemon(true);
        venteThread.start();

        // Thread B : attend la fin de venteThread via join(), puis met à jour l'UI
        executor.execute(new Runnable() {
            public void run() {
                try {
                    venteThread.join();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }

                Platform.runLater(new Runnable() {
                    public void run() {
                        validateBtn.setDisable(false);

                        if (exceptionHolder[0] != null) {
                            Exception ex = exceptionHolder[0];
                            if (ex instanceof OrdonnanceRequiseException) {
                                AlerteUtils.afficherAvertissement("Ordonnance requise", ex.getMessage());
                            } else if (ex instanceof StockInsuffisantException) {
                                AlerteUtils.afficherAvertissement("Stock insuffisant", ex.getMessage());
                            } else if (ex instanceof MedicamentPerimeException) {
                                AlerteUtils.afficherAvertissement("Stock indisponible", ex.getMessage());
                            } else if (ex instanceof SQLException) {
                                AlerteUtils.afficherErreur("Erreur", "Impossible d'enregistrer la vente: " + ex.getMessage());
                            } else {
                                AlerteUtils.afficherErreur("Erreur", ex.getMessage());
                            }
                            return;
                        }

                        VenteResultat resultat = resultatHolder[0];
                        AlerteUtils.afficherSucces("Vente enregistrée avec succès! (N° " + resultat.getVente().getId() + ")");

                        if (resultat.aDesAlertes()) {
                            StringBuilder alertesStock = new StringBuilder();
                            for (String nomMedicament : resultat.getAlertesStockBas()) {
                                alertesStock.append("- ").append(nomMedicament).append("\n");
                            }
                            AlerteUtils.afficherAvertissement("Alerte Stock Bas",
                                "Les médicaments suivants sont sous le seuil minimum:\n" + alertesStock.toString());
                        }

                        cartItems.clear();
                        ordonnanceCheck.setSelected(false);
                        mettreAJourTotal();
                        chargerDonnees();
                    }
                });
            }
        });
    }

    @FXML
    private void handleActualiser() {
        chargerDonnees();
    }

    @FXML
    private void handleViderPanier() {
        if (cartItems.isEmpty()) return;
        boolean confirm = AlerteUtils.confirmer("Vider le panier", "Voulez-vous vraiment vider tout le panier ?");
        if (confirm) {
            cartItems.clear();
            mettreAJourTotal();
        }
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
