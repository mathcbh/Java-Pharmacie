package com.pharmacie.controller;

import com.pharmacie.controller.service.ICommandeService;
import com.pharmacie.controller.service.IFournisseurService;
import com.pharmacie.controller.service.IMedicamentService;
import com.pharmacie.controller.service.CommandeService;
import com.pharmacie.controller.service.FournisseurService;
import com.pharmacie.controller.service.MedicamentService;
import com.pharmacie.controller.service.StockService;
import com.pharmacie.model.Fournisseur;
import com.pharmacie.model.Medicament;
import com.pharmacie.model.Stock;
import com.pharmacie.view.components.DateCellFactory;
import com.pharmacie.view.components.DoubleClickRowFactory;
import com.pharmacie.view.components.NestedPropertyCellFactory;
import com.pharmacie.view.components.PermissionHelper;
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

import com.pharmacie.controller.service.dto.LigneCommandeDto;

import java.sql.SQLException;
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
    private IFournisseurService fournisseurService;
    private ICommandeService commandeService;
    private IMedicamentService medicamentService;
    private com.pharmacie.view.components.StatusBar statusBar;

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
        setupExport();
        com.pharmacie.view.components.SearchField.wrap(searchField);

        statusBar = new com.pharmacie.view.components.StatusBar();
        if (tableView.getParent() instanceof javafx.scene.layout.VBox) {
            ((javafx.scene.layout.VBox) tableView.getParent()).getChildren().add(statusBar);
        }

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
        PermissionHelper.masquerSiNonAutorise(SecurityUtils.isPharmacien(), newBtn, receiveBtn, cancelBtn);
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

        fournisseurCol.setCellValueFactory(new NestedPropertyCellFactory<Commande>(new NestedPropertyCellFactory.StringExtractor<Commande>() {
            @Override
            public String extract(Commande c) {
                return c.getFournisseur().getNom();
            }
        }));

        dateCommandeCol.setCellValueFactory(new DateCellFactory<Commande>(new DateCellFactory.DateExtractor<Commande>() {
            @Override
            public Date extract(Commande c) {
                return c.getDateCommande();
            }
        }, DateFormatConstants.UI_DATE_HEURE));

        dateReceptionCol.setCellValueFactory(new DateCellFactory<Commande>(new DateCellFactory.DateExtractor<Commande>() {
            @Override
            public Date extract(Commande c) {
                return c.getDateReception();
            }
        }, DateFormatConstants.UI_DATE_HEURE, "-"));

        statutCol.setCellValueFactory(new PropertyValueFactory<Commande, String>("statut"));
        statutCol.setCellFactory(StatutCommandeCell.factory());

        contactCol.setCellValueFactory(new NestedPropertyCellFactory<Commande>(new NestedPropertyCellFactory.StringExtractor<Commande>() {
            @Override
            public String extract(Commande c) {
                return c.getFournisseur().getContact();
            }
        }));

        tableView.setRowFactory(new DoubleClickRowFactory<Commande>(new DoubleClickRowFactory.RowAction<Commande>() {
            @Override
            public void execute(Commande item) {
                showCommandeDetails(item);
            }
        }));

        final javafx.scene.control.ContextMenu contextMenu = new javafx.scene.control.ContextMenu();
        javafx.scene.control.MenuItem lignesItem = new javafx.scene.control.MenuItem("Voir Lignes");
        lignesItem.setOnAction(new javafx.event.EventHandler<javafx.event.ActionEvent>() {
            @Override
            public void handle(javafx.event.ActionEvent e) { handleLignes(); }
        });
        javafx.scene.control.MenuItem receiveItem = new javafx.scene.control.MenuItem("Réceptionner");
        receiveItem.setOnAction(new javafx.event.EventHandler<javafx.event.ActionEvent>() {
            @Override
            public void handle(javafx.event.ActionEvent e) { handleReceptionner(); }
        });
        javafx.scene.control.MenuItem cancelItem = new javafx.scene.control.MenuItem("Annuler");
        cancelItem.setOnAction(new javafx.event.EventHandler<javafx.event.ActionEvent>() {
            @Override
            public void handle(javafx.event.ActionEvent e) { handleAnnuler(); }
        });
        javafx.scene.control.MenuItem refreshItem = new javafx.scene.control.MenuItem("Actualiser");
        refreshItem.setOnAction(new javafx.event.EventHandler<javafx.event.ActionEvent>() {
            @Override
            public void handle(javafx.event.ActionEvent e) { handleActualiser(); }
        });
        javafx.scene.control.MenuItem exportItem = new javafx.scene.control.MenuItem("Exporter PDF");
        exportItem.setOnAction(new javafx.event.EventHandler<javafx.event.ActionEvent>() {
            @Override
            public void handle(javafx.event.ActionEvent e) {
                handleExportPDF();
            }
        });
        if (!com.pharmacie.util.SecurityUtils.isPharmacien()) {
            exportItem.setVisible(false);
        }
        contextMenu.getItems().addAll(lignesItem, receiveItem, cancelItem, new javafx.scene.control.SeparatorMenuItem(), exportItem, refreshItem);
        if (!com.pharmacie.util.SecurityUtils.isPharmacien()) {
            receiveItem.setVisible(false);
            cancelItem.setVisible(false);
        }
        tableView.setContextMenu(contextMenu);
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
        tableView.setPlaceholder(com.pharmacie.view.components.EmptyState.loading());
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
                            if (commandesList.isEmpty()) {
                                tableView.setPlaceholder(com.pharmacie.view.components.EmptyState.noData("commande"));
                            }
                            if (statusBar != null) {
                                statusBar.updateCount(commandesList.size(), commandesList.size());
                            }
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

        if (statusBar != null && filteredList != null) {
            statusBar.updateCount(filteredList.size(), commandesList.size());
        }
    }

    private void setToolbarDisabled(boolean disabled) {
        newBtn.setDisable(disabled);
        lignesBtn.setDisable(disabled);
        cancelBtn.setDisable(disabled);
        receiveBtn.setDisable(disabled);
        refreshBtn.setDisable(disabled);
    }

    @FXML
    private void handleNouvelle() {
        setToolbarDisabled(true);

        // Phase 1 : charger les fournisseurs en background
        executor.execute(new Runnable() {
            public void run() {
                try {
                    final List<Fournisseur> fournisseurs = fournisseurService.listerFournisseurs();

                    // Phase 2 : afficher le dialog sur le thread FX
                    Platform.runLater(new Runnable() {
                        public void run() {
                            setToolbarDisabled(false);
                            CommandeDialog dialog = new CommandeDialog(fournisseurs);
                            Optional<Commande> result = dialog.showAndWait();

                            if (result.isPresent()) {
                                final Commande commande = result.get();
                                setToolbarDisabled(true);

                                // Phase 3 : créer la commande en background
                                executor.execute(new Runnable() {
                                    public void run() {
                                        try {
                                            commandeService.creerCommande(commande);
                                            Platform.runLater(new Runnable() {
                                                public void run() {
                                                    setToolbarDisabled(false);
                                                    loadData();
                                                    AlertUtils.showSuccess("Commande créée avec succès! (N° " + commande.getId() + ")");
                                                }
                                            });
                                        } catch (final DroitsInsuffisantsException e) {
                                            Platform.runLater(new Runnable() {
                                                public void run() {
                                                    setToolbarDisabled(false);
                                                    AlertUtils.showWarning("Droits insuffisants", e.getMessage());
                                                }
                                            });
                                        } catch (final SQLException e) {
                                            Platform.runLater(new Runnable() {
                                                public void run() {
                                                    setToolbarDisabled(false);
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
                            setToolbarDisabled(false);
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

        setToolbarDisabled(true);

        // Phase 1 : charger les lignes en background
        executor.execute(new Runnable() {
            public void run() {
                try {
                    final List<LigneCommande> lignes = commandeService.listerLignesCommande(selected.getId());
                    if (lignes.isEmpty()) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                setToolbarDisabled(false);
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
                                                    setToolbarDisabled(false);
                                                    loadData();
                                                    AlertUtils.showSuccess("Commande réceptionnée et stock mis à jour!");
                                                }
                                            });
                                        } catch (final DroitsInsuffisantsException e) {
                                            Platform.runLater(new Runnable() {
                                                public void run() {
                                                    setToolbarDisabled(false);
                                                    AlertUtils.showWarning("Droits insuffisants", e.getMessage());
                                                }
                                            });
                                        } catch (final SQLException e) {
                                            Platform.runLater(new Runnable() {
                                                public void run() {
                                                    setToolbarDisabled(false);
                                                    AlertUtils.showError("Erreur", "Erreur lors de la réception: " + e.getMessage());
                                                }
                                            });
                                        } catch (final IllegalArgumentException e) {
                                            Platform.runLater(new Runnable() {
                                                public void run() {
                                                    setToolbarDisabled(false);
                                                    AlertUtils.showWarning("Erreur de validation", e.getMessage());
                                                }
                                            });
                                        }
                                    }
                                });
                            } else {
                                setToolbarDisabled(false);
                            }
                        }
                    });
                } catch (final SQLException e) {
                    Platform.runLater(new Runnable() {
                        public void run() {
                            setToolbarDisabled(false);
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
            setToolbarDisabled(true);
            executor.execute(new Runnable() {
                public void run() {
                    try {
                        commandeService.modifierCommande(selected);
                        Platform.runLater(new Runnable() {
                            public void run() {
                                setToolbarDisabled(false);
                                loadData();
                                AlertUtils.showSuccess("Commande annulée.");
                            }
                        });
                    } catch (final DroitsInsuffisantsException e) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                setToolbarDisabled(false);
                                AlertUtils.showWarning("Droits insuffisants", e.getMessage());
                            }
                        });
                    } catch (final SQLException e) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                setToolbarDisabled(false);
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

    /**
     * Configure le bouton d'export PDF dans la barre d'outils (Pharmacien uniquement).
     */
    private void setupExport() {
        if (!com.pharmacie.util.SecurityUtils.isPharmacien()) return;

        Button exportBtn = new Button("Exporter PDF");
        exportBtn.setGraphic(Icons.download());
        exportBtn.getStyleClass().add("btn-compact");
        exportBtn.setOnAction(new javafx.event.EventHandler<javafx.event.ActionEvent>() {
            @Override
            public void handle(javafx.event.ActionEvent e) {
                handleExportPDF();
            }
        });

        // Ajouter a la barre d'outils (le HBox parent du champ de recherche)
        if (searchField.getParent() instanceof javafx.scene.layout.HBox) {
            javafx.scene.layout.HBox toolbar = (javafx.scene.layout.HBox) searchField.getParent();
            toolbar.getChildren().add(exportBtn);
        }
    }

    /**
     * Exporte les commandes visibles en PDF.
     */
    private void handleExportPDF() {
        javafx.stage.FileChooser fc = new javafx.stage.FileChooser();
        fc.setTitle("Exporter les commandes en PDF");
        fc.setInitialFileName("commandes.pdf");
        fc.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("PDF", "*.pdf"));
        java.io.File fichier = fc.showSaveDialog(tableView.getScene().getWindow());
        if (fichier == null) return;

        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat(DateFormatConstants.UI_DATE_HEURE);
        java.util.List<String> colonnes = java.util.Arrays.asList("ID", "Fournisseur", "Date", "Statut");
        java.util.List<String[]> lignes = new java.util.ArrayList<String[]>();
        for (Commande c : tableView.getItems()) {
            lignes.add(new String[]{
                String.valueOf(c.getId()),
                c.getFournisseur().getNom(),
                c.getDateCommande() != null ? sdf.format(c.getDateCommande()) : "",
                c.getStatut()
            });
        }
        try {
            com.pharmacie.util.PdfExporter.exporterTable("Commandes", colonnes, lignes, fichier, commandesList.size());
            AlertUtils.showSuccess("Export PDF g\u00e9n\u00e9r\u00e9 : " + fichier.getName());
        } catch (Exception ex) {
            AlertUtils.showError("Erreur d'export", ex.getMessage());
        }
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
