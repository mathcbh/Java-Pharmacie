package com.pharmacie.controller;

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
import com.pharmacie.util.AlerteUtils;
import com.pharmacie.util.DateFormatUtils;
import com.pharmacie.util.ExecutorFactory;
import com.pharmacie.util.IconeUtils;
import com.pharmacie.util.SecuriteUtils;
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
    private FournisseurService fournisseurService;
    private CommandeService commandeService;
    private MedicamentService medicamentService;
    private com.pharmacie.view.components.StatusBar statusBar;

    private final ExecutorService executor = ExecutorFactory.creerExecutor(1);

    @FXML
    public void initialize() {
        this.fournisseurService = new FournisseurService();
        this.commandeService = new CommandeService();
        this.medicamentService = new MedicamentService();
        this.commandesList = FXCollections.observableArrayList();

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
        if (newBtn != null) {
            newBtn.setGraphic(IconeUtils.ajouter());
        }
        if (receiveBtn != null) {
            receiveBtn.setGraphic(IconeUtils.valider());
        }
        if (cancelBtn != null) {
            cancelBtn.setGraphic(IconeUtils.fermer());
        }
        if (refreshBtn != null) {
            refreshBtn.setGraphic(IconeUtils.rafraichir());
        }
    }

    private void configurerPermissions() {
        PermissionHelper.masquerSiNonAutorise(SecuriteUtils.estPharmacien(), newBtn, receiveBtn, cancelBtn);
    }

    private void configurerComboFiltre() {
        filterCombo.getItems().addAll("Toutes", "En cours", "Reçues", "Annulées");
        filterCombo.setValue("Toutes");
        filterCombo.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                appliquerFiltres();
            }
        });
    }

    private void configurerTable() {
        TableViewHelper.configurerSansReordonnancement(tableView);

        idCol.setCellValueFactory(new PropertyValueFactory<Commande, Integer>("id"));

        fournisseurCol.setCellValueFactory(new NestedPropertyCellFactory<Commande>(new NestedPropertyCellFactory.ExtracteurChaine<Commande>() {
            @Override
            public String extraire(Commande c) {
                return c.getFournisseur().getNom();
            }
        }));

        dateCommandeCol.setCellValueFactory(new DateCellFactory<Commande>(new DateCellFactory.ExtracteurDate<Commande>() {
            @Override
            public Date extraire(Commande c) {
                return c.getDateCommande();
            }
        }, DateFormatUtils.FORMAT_DATE_HEURE_IU));

        dateReceptionCol.setCellValueFactory(new DateCellFactory<Commande>(new DateCellFactory.ExtracteurDate<Commande>() {
            @Override
            public Date extraire(Commande c) {
                return c.getDateReception();
            }
        }, DateFormatUtils.FORMAT_DATE_HEURE_IU, "-"));

        statutCol.setCellValueFactory(new PropertyValueFactory<Commande, String>("statut"));
        statutCol.setCellFactory(StatutCommandeCell.fabrique());

        contactCol.setCellValueFactory(new NestedPropertyCellFactory<Commande>(new NestedPropertyCellFactory.ExtracteurChaine<Commande>() {
            @Override
            public String extraire(Commande c) {
                return c.getFournisseur().getContact();
            }
        }));

        tableView.setRowFactory(new DoubleClickRowFactory<Commande>(new DoubleClickRowFactory.ActionLigne<Commande>() {
            @Override
            public void executer(Commande item) {
                afficherDetailsCommande(item);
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
                handleExporterPDF();
            }
        });
        if (!com.pharmacie.util.SecuriteUtils.estPharmacien()) {
            exportItem.setVisible(false);
        }
        contextMenu.getItems().addAll(lignesItem, receiveItem, cancelItem, new javafx.scene.control.SeparatorMenuItem(), exportItem, refreshItem);
        if (!com.pharmacie.util.SecuriteUtils.estPharmacien()) {
            receiveItem.setVisible(false);
            cancelItem.setVisible(false);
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
                                tableView.setPlaceholder(com.pharmacie.view.components.EmptyState.aucuneDonnee("commande"));
                            }
                            if (statusBar != null) {
                                statusBar.mettreAJourCompteur(commandesList.size(), commandesList.size());
                            }
                            appliquerFiltres();
                        }
                    });
                } catch (final SQLException e) {
                    Platform.runLater(new Runnable() {
                        public void run() {
                            AlerteUtils.afficherErreur("Erreur de chargement", "Impossible de charger les commandes: " + e.getMessage());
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
            statusBar.mettreAJourCompteur(filteredList.size(), commandesList.size());
        }

        if (filteredList.isEmpty()) {
            if (commandesList.isEmpty()) {
                tableView.setPlaceholder(com.pharmacie.view.components.EmptyState.aucuneDonnee("commande"));
            } else {
                String terme = (search != null && !search.isEmpty()) ? search : filter;
                tableView.setPlaceholder(com.pharmacie.view.components.EmptyState.aucunResultat(terme != null ? terme : ""));
            }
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
                                                    chargerDonnees();
                                                    AlerteUtils.afficherSucces("Commande créée avec succès! (N° " + commande.getId() + ")");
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
                                                    AlerteUtils.afficherErreur("Erreur", "Impossible de créer la commande: " + e.getMessage());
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
                            AlerteUtils.afficherErreur("Erreur", "Impossible de charger les fournisseurs: " + e.getMessage());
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
            AlerteUtils.afficherAvertissement("Sélection requise", "Veuillez sélectionner une commande.");
            return;
        }
        afficherDetailsCommande(selected);
    }

    @FXML
    private void handleReceptionner() {
        final Commande selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlerteUtils.afficherAvertissement("Sélection requise", "Veuillez sélectionner une commande à réceptionner.");
            return;
        }

        if (!StatutCommande.EN_COURS.name().equals(selected.getStatut())) {
            AlerteUtils.afficherAvertissement("Action impossible", "Seules les commandes en cours peuvent être réceptionnées.");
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
                                AlerteUtils.afficherAvertissement("Commande vide", "Cette commande n'a pas de lignes. Ajoutez des lignes avant de réceptionner.");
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
                                                    chargerDonnees();
                                                    AlerteUtils.afficherSucces("Commande réceptionnée et stock mis à jour!");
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
                                                    AlerteUtils.afficherErreur("Erreur", "Erreur lors de la réception: " + e.getMessage());
                                                }
                                            });
                                        } catch (final IllegalArgumentException e) {
                                            Platform.runLater(new Runnable() {
                                                public void run() {
                                                    setToolbarDisabled(false);
                                                    AlerteUtils.afficherAvertissement("Erreur de validation", e.getMessage());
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
                            AlerteUtils.afficherErreur("Erreur", "Impossible de charger les lignes: " + e.getMessage());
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
            AlerteUtils.afficherAvertissement("Sélection requise", "Veuillez sélectionner une commande à annuler.");
            return;
        }

        if (!StatutCommande.EN_COURS.name().equals(selected.getStatut())) {
            AlerteUtils.afficherAvertissement("Action impossible", "Seules les commandes en cours peuvent être annulées.");
            return;
        }
        boolean confirm = AlerteUtils.confirmer(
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
                                chargerDonnees();
                                AlerteUtils.afficherSucces("Commande annulée.");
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
                                AlerteUtils.afficherErreur("Erreur", "Impossible d'annuler la commande: " + e.getMessage());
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
        fc.setTitle("Exporter les commandes en PDF");
        fc.setInitialFileName("commandes.pdf");
        fc.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("PDF", "*.pdf"));
        java.io.File fichier = fc.showSaveDialog(tableView.getScene().getWindow());
        if (fichier == null) return;

        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat(DateFormatUtils.FORMAT_DATE_HEURE_IU);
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
            com.pharmacie.util.PdfUtils.exporterTable("Commandes", colonnes, lignes, fichier, commandesList.size());
            AlerteUtils.afficherSucces("Export PDF g\u00e9n\u00e9r\u00e9 : " + fichier.getName());
        } catch (Exception ex) {
            AlerteUtils.afficherErreur("Erreur d'export", ex.getMessage());
        }
    }

    private void afficherDetailsCommande(final Commande commande) {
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
                                        AlerteUtils.afficherErreur("Erreur", "Impossible de charger les lignes: " + e.getMessage());
                                        return new java.util.ArrayList<LigneCommande>();
                                    }
                                }
                                public boolean creerLigne(LigneCommande ligne) {
                                    try {
                                        return commandeService.creerLigneCommande(ligne);
                                    } catch (DroitsInsuffisantsException e) {
                                        AlerteUtils.afficherAvertissement("Droits insuffisants", e.getMessage());
                                        return false;
                                    } catch (SQLException e) {
                                        AlerteUtils.afficherErreur("Erreur", "Impossible d'ajouter la ligne: " + e.getMessage());
                                        return false;
                                    }
                                }
                                public boolean modifierLigne(LigneCommande ligne) {
                                    try {
                                        return commandeService.modifierLigneCommande(ligne);
                                    } catch (DroitsInsuffisantsException e) {
                                        AlerteUtils.afficherAvertissement("Droits insuffisants", e.getMessage());
                                        return false;
                                    } catch (SQLException e) {
                                        AlerteUtils.afficherErreur("Erreur", "Impossible de modifier la ligne: " + e.getMessage());
                                        return false;
                                    }
                                }
                                public boolean supprimerLigne(int ligneId) {
                                    try {
                                        return commandeService.supprimerLigneCommande(ligneId);
                                    } catch (DroitsInsuffisantsException e) {
                                        AlerteUtils.afficherAvertissement("Droits insuffisants", e.getMessage());
                                        return false;
                                    } catch (SQLException e) {
                                        AlerteUtils.afficherErreur("Erreur", "Impossible de supprimer la ligne: " + e.getMessage());
                                        return false;
                                    }
                                }
                                public int ajouterProduitsEnAlerte(List<LigneCommande> lignesExistantes) {
                                    try {
                                        StockService stockService = new StockService();
                                        List<Stock> stocksBas = stockService.listerStocksBas();
                                        return commandeService.ajouterProduitsEnAlerte(commande, lignesExistantes, stocksBas);
                                    } catch (DroitsInsuffisantsException e) {
                                        AlerteUtils.afficherAvertissement("Droits insuffisants", e.getMessage());
                                        return -1;
                                    } catch (SQLException e) {
                                        AlerteUtils.afficherErreur("Erreur", "Impossible d'ajouter les produits en alerte: " + e.getMessage());
                                        return -1;
                                    }
                                }
                            };

                            LignesCommandeDialog dialog = new LignesCommandeDialog(commande, medicaments, editable, actions);
                            dialog.showAndWait();
                            chargerDonnees();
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
}
