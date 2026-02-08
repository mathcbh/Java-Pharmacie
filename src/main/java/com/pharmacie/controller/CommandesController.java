package com.pharmacie.controller;

import com.pharmacie.controller.service.CommandeService;
import com.pharmacie.controller.service.FournisseurService;
import com.pharmacie.controller.service.MedicamentService;
import com.pharmacie.controller.service.StockService;
import com.pharmacie.model.Fournisseur;
import com.pharmacie.model.Medicament;
import com.pharmacie.model.Stock;
import com.pharmacie.view.dialogs.CommandeDialog;
import com.pharmacie.view.dialogs.LignesCommandeDialog;
import com.pharmacie.view.dialogs.ReceptionDialog;
import com.pharmacie.exception.DroitsInsuffisantsException;
import com.pharmacie.model.Commande;
import com.pharmacie.model.LigneCommande;
import com.pharmacie.model.StatutCommande;
import com.pharmacie.util.AlertUtils;
import com.pharmacie.util.DateFormatConstants;
import com.pharmacie.util.ExecutorFactory;
import com.pharmacie.util.Icons;
import com.pharmacie.util.SecurityUtils;
import com.pharmacie.util.TableViewHelper;
import com.pharmacie.view.components.StatutCommandeCell;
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
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.application.Platform;
import javafx.util.Callback;

import com.pharmacie.controller.service.dto.LigneCommandeDto;

import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.function.Predicate;

/**
 * Contrôleur pour la gestion des commandes fournisseurs.
 */
public class CommandesController {

    @FXML private TextField searchField;
    @FXML private ComboBox<String> filterCombo;
    @FXML private Button newBtn;
    @FXML private Button lignesBtn;
    @FXML private Button receiveBtn;
    @FXML private Button cancelBtn;
    @FXML private Button refreshBtn;
    @FXML private TableView<Commande> tableView;
    @FXML private TableColumn<Commande, Integer> idCol;
    @FXML private TableColumn<Commande, String> fournisseurCol;
    @FXML private TableColumn<Commande, String> dateCommandeCol;
    @FXML private TableColumn<Commande, String> dateReceptionCol;
    @FXML private TableColumn<Commande, String> statutCol;
    @FXML private TableColumn<Commande, String> contactCol;

    private ObservableList<Commande> commandesList;
    private FilteredList<Commande> filteredList;
    private FournisseurService fournisseurService;
    private CommandeService commandeService;
    private MedicamentService medicamentService;

    private final ExecutorService executor = ExecutorFactory.creerExecutor(1);

    @FXML
    public void initialize() {
        this.fournisseurService = new FournisseurService();
        this.commandeService = new CommandeService();
        this.medicamentService = new MedicamentService();
        this.commandesList = FXCollections.observableArrayList();

        setupIcons();
        setupFilterCombo();
        setupTable();
        setupSearch();
        setupPermissions();
        loadData();
    }

    private void setupIcons() {
        if (newBtn != null) {
            newBtn.setGraphic(Icons.add());
        }
        if (receiveBtn != null) {
            receiveBtn.setGraphic(Icons.check());
        }
        if (cancelBtn != null) {
            cancelBtn.setGraphic(Icons.close());
        }
        if (refreshBtn != null) {
            refreshBtn.setGraphic(Icons.refresh());
        }
    }

    private void setupPermissions() {
        if (!SecurityUtils.isPharmacien()) {
            newBtn.setVisible(false);
            newBtn.setManaged(false);
            receiveBtn.setVisible(false);
            receiveBtn.setManaged(false);
            cancelBtn.setVisible(false);
            cancelBtn.setManaged(false);
        }
    }

    private void setupFilterCombo() {
        filterCombo.getItems().addAll("Toutes", "En cours", "Reçues", "Annulées");
        filterCombo.setValue("Toutes");
        filterCombo.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                applyFilters();
            }
        });
    }

    private void setupTable() {
        TableViewHelper.configureNoReorder(tableView);

        idCol.setCellValueFactory(new PropertyValueFactory<Commande, Integer>("id"));

        fournisseurCol.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<Commande, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<Commande, String> cellData) {
                return new SimpleStringProperty(cellData.getValue().getFournisseur().getNom());
            }
        });

        dateCommandeCol.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<Commande, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<Commande, String> cellData) {
                SimpleDateFormat sdf = new SimpleDateFormat(DateFormatConstants.UI_DATE_HEURE);
                return new SimpleStringProperty(sdf.format(cellData.getValue().getDateCommande()));
            }
        });

        dateReceptionCol.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<Commande, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<Commande, String> cellData) {
                Date dateReception = cellData.getValue().getDateReception();
                if (dateReception == null) {
                    return new SimpleStringProperty("-");
                }
                SimpleDateFormat sdf = new SimpleDateFormat(DateFormatConstants.UI_DATE_HEURE);
                return new SimpleStringProperty(sdf.format(dateReception));
            }
        });

        statutCol.setCellValueFactory(new PropertyValueFactory<Commande, String>("statut"));
        statutCol.setCellFactory(new Callback<TableColumn<Commande, String>, javafx.scene.control.TableCell<Commande, String>>() {
            @Override
            public javafx.scene.control.TableCell<Commande, String> call(TableColumn<Commande, String> col) {
                return new StatutCommandeCell<Commande>();
            }
        });

        contactCol.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<Commande, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<Commande, String> cellData) {
                return new SimpleStringProperty(cellData.getValue().getFournisseur().getContact());
            }
        });

        // Double-click to view details
        tableView.setRowFactory(new Callback<TableView<Commande>, TableRow<Commande>>() {
            @Override
            public TableRow<Commande> call(TableView<Commande> tv) {
                TableRow<Commande> row = new TableRow<Commande>();
                row.setOnMouseClicked(new EventHandler<MouseEvent>() {
                    @Override
                    public void handle(MouseEvent event) {
                        if (event.getClickCount() == 2 && !row.isEmpty()) {
                            showCommandeDetails(row.getItem());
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
                applyFilters();
            }
        });
    }

    private void loadData() {
        executor.execute(new Runnable() {
            public void run() {
                try {
                    final List<Commande> commandes = commandeService.listerCommandes();
                    Platform.runLater(new Runnable() {
                        public void run() {
                            commandesList.clear();
                            commandesList.addAll(commandes);
                            filteredList = new FilteredList<Commande>(commandesList, new Predicate<Commande>() {
                                @Override
                                public boolean test(Commande p) {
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
                            AlertUtils.showError("Erreur de chargement", "Impossible de charger les commandes: " + e.getMessage());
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

        String search = searchField.getText();
        String filter = filterCombo.getValue();

        filteredList.setPredicate(new Predicate<Commande>() {
            @Override
            public boolean test(Commande commande) {
                // Search filter
                boolean matchesSearch = true;
                if (search != null && !search.isEmpty()) {
                    String lowerSearch = search.toLowerCase();
                    matchesSearch = commande.getFournisseur().getNom().toLowerCase().contains(lowerSearch);
                }

                // Status filter
                boolean matchesFilter = true;
                if (filter != null && !"Toutes".equals(filter)) {
                    if ("En cours".equals(filter)) {
                        matchesFilter = StatutCommande.EN_COURS.name().equals(commande.getStatut());
                    } else if ("Reçues".equals(filter)) {
                        matchesFilter = StatutCommande.RECUE.name().equals(commande.getStatut());
                    } else if ("Annulées".equals(filter)) {
                        matchesFilter = StatutCommande.ANNULEE.name().equals(commande.getStatut());
                    }
                }

                return matchesSearch && matchesFilter;
            }
        });
    }

    @FXML
    private void handleNouvelle() {
        newBtn.setDisable(true);

        // Phase 1 : charger les fournisseurs en background
        executor.execute(new Runnable() {
            public void run() {
                try {
                    final List<Fournisseur> fournisseurs = fournisseurService.listerFournisseurs();

                    // Phase 2 : afficher le dialog sur le thread FX
                    Platform.runLater(new Runnable() {
                        public void run() {
                            newBtn.setDisable(false);
                            CommandeDialog dialog = new CommandeDialog(fournisseurs);
                            Optional<Commande> result = dialog.showAndWait();

                            if (result.isPresent()) {
                                final Commande commande = result.get();
                                newBtn.setDisable(true);

                                // Phase 3 : créer la commande en background
                                executor.execute(new Runnable() {
                                    public void run() {
                                        try {
                                            commandeService.creerCommande(commande);
                                            Platform.runLater(new Runnable() {
                                                public void run() {
                                                    newBtn.setDisable(false);
                                                    loadData();
                                                    AlertUtils.showSuccess("Commande créée avec succès! (N° " + commande.getId() + ")");
                                                }
                                            });
                                        } catch (final DroitsInsuffisantsException e) {
                                            Platform.runLater(new Runnable() {
                                                public void run() {
                                                    newBtn.setDisable(false);
                                                    AlertUtils.showWarning("Droits insuffisants", e.getMessage());
                                                }
                                            });
                                        } catch (final SQLException e) {
                                            Platform.runLater(new Runnable() {
                                                public void run() {
                                                    newBtn.setDisable(false);
                                                    AlertUtils.showError("Erreur", "Impossible de créer la commande: " + e.getMessage());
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
                            newBtn.setDisable(false);
                            AlertUtils.showError("Erreur", "Impossible de charger les fournisseurs: " + e.getMessage());
                        }
                    });
                }
            }
        });
    }

    @FXML
    private void handleLignes() {
        Commande selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtils.showWarning("Sélection requise", "Veuillez sélectionner une commande.");
            return;
        }
        showCommandeDetails(selected);
    }

    @FXML
    private void handleReceptionner() {
        final Commande selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtils.showWarning("Sélection requise", "Veuillez sélectionner une commande à réceptionner.");
            return;
        }

        if (!StatutCommande.EN_COURS.name().equals(selected.getStatut())) {
            AlertUtils.showWarning("Action impossible", "Seules les commandes en cours peuvent être réceptionnées.");
            return;
        }

        receiveBtn.setDisable(true);

        // Phase 1 : charger les lignes en background
        executor.execute(new Runnable() {
            public void run() {
                try {
                    final List<LigneCommande> lignes = commandeService.listerLignesCommande(selected.getId());
                    if (lignes.isEmpty()) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                receiveBtn.setDisable(false);
                                AlertUtils.showWarning("Commande vide", "Cette commande n'a pas de lignes. Ajoutez des lignes avant de réceptionner.");
                            }
                        });
                        return;
                    }

                    // Phase 2 : afficher le dialog sur le thread FX
                    Platform.runLater(new Runnable() {
                        public void run() {
                            ReceptionDialog dialog = new ReceptionDialog(selected, lignes);
                            Optional<List<LigneCommandeDto>> result = dialog.showAndWait();

                            if (result.isPresent() && result.get() != null) {
                                final List<LigneCommandeDto> lignesDto = result.get();

                                // Phase 3 : réceptionner en background
                                executor.execute(new Runnable() {
                                    public void run() {
                                        try {
                                            commandeService.receptionnerCommande(selected.getId(), lignesDto);
                                            Platform.runLater(new Runnable() {
                                                public void run() {
                                                    receiveBtn.setDisable(false);
                                                    loadData();
                                                    AlertUtils.showSuccess("Commande réceptionnée et stock mis à jour!");
                                                }
                                            });
                                        } catch (final DroitsInsuffisantsException e) {
                                            Platform.runLater(new Runnable() {
                                                public void run() {
                                                    receiveBtn.setDisable(false);
                                                    AlertUtils.showWarning("Droits insuffisants", e.getMessage());
                                                }
                                            });
                                        } catch (final SQLException e) {
                                            Platform.runLater(new Runnable() {
                                                public void run() {
                                                    receiveBtn.setDisable(false);
                                                    AlertUtils.showError("Erreur", "Erreur lors de la réception: " + e.getMessage());
                                                }
                                            });
                                        } catch (final IllegalArgumentException e) {
                                            Platform.runLater(new Runnable() {
                                                public void run() {
                                                    receiveBtn.setDisable(false);
                                                    AlertUtils.showWarning("Erreur de validation", e.getMessage());
                                                }
                                            });
                                        }
                                    }
                                });
                            } else {
                                receiveBtn.setDisable(false);
                            }
                        }
                    });
                } catch (final SQLException e) {
                    Platform.runLater(new Runnable() {
                        public void run() {
                            receiveBtn.setDisable(false);
                            AlertUtils.showError("Erreur", "Impossible de charger les lignes: " + e.getMessage());
                        }
                    });
                }
            }
        });
    }

    @FXML
    private void handleAnnuler() {
        final Commande selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtils.showWarning("Sélection requise", "Veuillez sélectionner une commande à annuler.");
            return;
        }

        if (!StatutCommande.EN_COURS.name().equals(selected.getStatut())) {
            AlertUtils.showWarning("Action impossible", "Seules les commandes en cours peuvent être annulées.");
            return;
        }
        boolean confirm = AlertUtils.showConfirm(
                "Annuler la commande N°" + selected.getId() + "?",
                "Cette action est irréversible."
        );
        if (confirm) {
            selected.setStatut(StatutCommande.ANNULEE.name());
            cancelBtn.setDisable(true);
            executor.execute(new Runnable() {
                public void run() {
                    try {
                        commandeService.modifierCommande(selected);
                        Platform.runLater(new Runnable() {
                            public void run() {
                                cancelBtn.setDisable(false);
                                loadData();
                                AlertUtils.showSuccess("Commande annulée.");
                            }
                        });
                    } catch (final DroitsInsuffisantsException e) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                cancelBtn.setDisable(false);
                                AlertUtils.showWarning("Droits insuffisants", e.getMessage());
                            }
                        });
                    } catch (final SQLException e) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                cancelBtn.setDisable(false);
                                AlertUtils.showError("Erreur", "Impossible d'annuler la commande: " + e.getMessage());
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

    private void showCommandeDetails(final Commande commande) {
        // Phase 1 : charger les médicaments en background
        executor.execute(new Runnable() {
            public void run() {
                try {
                    final List<Medicament> medicaments = medicamentService.listerMedicaments();

                    // Phase 2 : afficher le dialog sur le thread FX
                    Platform.runLater(new Runnable() {
                        public void run() {
                            boolean editable = StatutCommande.EN_COURS.name().equals(commande.getStatut());

                            LignesCommandeActions actions = new LignesCommandeActions() {
                                public List<LigneCommande> chargerLignes() {
                                    try {
                                        return commandeService.listerLignesCommande(commande.getId());
                                    } catch (SQLException e) {
                                        AlertUtils.showError("Erreur", "Impossible de charger les lignes: " + e.getMessage());
                                        return new java.util.ArrayList<LigneCommande>();
                                    }
                                }
                                public boolean creerLigne(LigneCommande ligne) {
                                    try {
                                        return commandeService.creerLigneCommande(ligne);
                                    } catch (DroitsInsuffisantsException e) {
                                        AlertUtils.showWarning("Droits insuffisants", e.getMessage());
                                        return false;
                                    } catch (SQLException e) {
                                        AlertUtils.showError("Erreur", "Impossible d'ajouter la ligne: " + e.getMessage());
                                        return false;
                                    }
                                }
                                public boolean modifierLigne(LigneCommande ligne) {
                                    try {
                                        return commandeService.modifierLigneCommande(ligne);
                                    } catch (DroitsInsuffisantsException e) {
                                        AlertUtils.showWarning("Droits insuffisants", e.getMessage());
                                        return false;
                                    } catch (SQLException e) {
                                        AlertUtils.showError("Erreur", "Impossible de modifier la ligne: " + e.getMessage());
                                        return false;
                                    }
                                }
                                public boolean supprimerLigne(int ligneId) {
                                    try {
                                        return commandeService.supprimerLigneCommande(ligneId);
                                    } catch (DroitsInsuffisantsException e) {
                                        AlertUtils.showWarning("Droits insuffisants", e.getMessage());
                                        return false;
                                    } catch (SQLException e) {
                                        AlertUtils.showError("Erreur", "Impossible de supprimer la ligne: " + e.getMessage());
                                        return false;
                                    }
                                }
                                public int ajouterProduitsEnAlerte(List<LigneCommande> lignesExistantes) {
                                    try {
                                        StockService stockService = new StockService();
                                        List<Stock> stocksBas = stockService.listerStocksBas();
                                        return commandeService.ajouterProduitsEnAlerte(commande, lignesExistantes, stocksBas);
                                    } catch (DroitsInsuffisantsException e) {
                                        AlertUtils.showWarning("Droits insuffisants", e.getMessage());
                                        return -1;
                                    } catch (SQLException e) {
                                        AlertUtils.showError("Erreur", "Impossible d'ajouter les produits en alerte: " + e.getMessage());
                                        return -1;
                                    }
                                }
                            };

                            LignesCommandeDialog dialog = new LignesCommandeDialog(commande, medicaments, editable, actions);
                            dialog.showAndWait();
                            loadData();
                        }
                    });
                } catch (final SQLException e) {
                    Platform.runLater(new Runnable() {
                        public void run() {
                            AlertUtils.showError("Erreur", "Impossible de charger les médicaments: " + e.getMessage());
                        }
                    });
                }
            }
        });
    }
}
