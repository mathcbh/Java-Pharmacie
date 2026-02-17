package com.pharmacie.controller;

import com.pharmacie.controller.service.MedicamentService;
import com.pharmacie.controller.service.StockService;
import com.pharmacie.view.components.AlertBanner;
import com.pharmacie.view.components.PermissionHelper;
import com.pharmacie.view.dialogs.StockDialog;
import com.pharmacie.exception.DroitsInsuffisantsException;
import com.pharmacie.model.LigneStock;
import com.pharmacie.model.Medicament;
import com.pharmacie.model.Stock;
import com.pharmacie.model.StatutStock;
import com.pharmacie.model.StockResume;
import com.pharmacie.util.AlerteUtils;
import com.pharmacie.util.DateFormatUtils;
import com.pharmacie.util.DateFormatUtils.StatutPeremption;
import com.pharmacie.util.SecuriteUtils;
import com.pharmacie.util.ExecutorFactory;
import com.pharmacie.view.components.BoutonFactory;
import com.pharmacie.util.TableViewHelper;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeTableCell;
import javafx.scene.control.TreeTableColumn;
import javafx.scene.control.TreeTableRow;
import javafx.scene.control.TreeTableView;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import javafx.application.Platform;
import javafx.util.Callback;

import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;

/**
 * Contrôleur pour la gestion du stock avec vue arborescente.
 * Niveau parent : résumé agrégé par médicament (StockResume).
 * Niveau enfant : lots individuels (Stock).
 */
public class StockController {

    @FXML private VBox alertContainer;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> filterCombo;
    @FXML private Button addBtn;
    @FXML private Button editBtn;
    @FXML private Button deleteBtn;

    @FXML private TreeTableView<LigneStock> treeTableView;
    @FXML private TreeTableColumn<LigneStock, String> medicamentCol;
    @FXML private TreeTableColumn<LigneStock, String> dosageCol;
    @FXML private TreeTableColumn<LigneStock, String> formeCol;
    @FXML private TreeTableColumn<LigneStock, Number> quantiteCol;
    @FXML private TreeTableColumn<LigneStock, Number> seuilCol;
    @FXML private TreeTableColumn<LigneStock, String> statutCol;
    @FXML private TreeTableColumn<LigneStock, Number> lotsCol;
    @FXML private TreeTableColumn<LigneStock, String> peremptionCol;
    @FXML private TreeTableColumn<LigneStock, String> joursCol;

    private ObservableList<StockResume> masterList;
    private StockService stockService;
    private MedicamentService medicamentService;
    private com.pharmacie.view.components.StatusBar statusBar;

    private final ExecutorService executor = ExecutorFactory.creerExecutor(1);

    @FXML
    public void initialize() {
        this.stockService = new StockService();
        this.medicamentService = new MedicamentService();
        this.masterList = FXCollections.observableArrayList();

        configurerIcones();
        configurerComboFiltre();
        configurerTable();
        configurerRecherche();
        configurerPermissions();
        configurerExport();
        com.pharmacie.view.components.SearchField.encapsuler(searchField);

        statusBar = com.pharmacie.view.components.StatusBar.installerSous(treeTableView);

        chargerDonnees();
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

    private void configurerTable() {
        TableViewHelper.configurerSansReordonnancement(treeTableView);

        // Colonne médicament (tree column)
        medicamentCol.setCellValueFactory(new Callback<TreeTableColumn.CellDataFeatures<LigneStock, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TreeTableColumn.CellDataFeatures<LigneStock, String> p) {
                return new SimpleStringProperty(p.getValue().getValue().getNomMedicament());
            }
        });

        dosageCol.setCellValueFactory(new Callback<TreeTableColumn.CellDataFeatures<LigneStock, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TreeTableColumn.CellDataFeatures<LigneStock, String> p) {
                return new SimpleStringProperty(p.getValue().getValue().getDosage());
            }
        });

        formeCol.setCellValueFactory(new Callback<TreeTableColumn.CellDataFeatures<LigneStock, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TreeTableColumn.CellDataFeatures<LigneStock, String> p) {
                return new SimpleStringProperty(p.getValue().getValue().getForme());
            }
        });

        quantiteCol.setCellValueFactory(new Callback<TreeTableColumn.CellDataFeatures<LigneStock, Number>, ObservableValue<Number>>() {
            @Override
            public ObservableValue<Number> call(TreeTableColumn.CellDataFeatures<LigneStock, Number> p) {
                return new SimpleIntegerProperty(p.getValue().getValue().getQuantite());
            }
        });

        seuilCol.setCellValueFactory(new Callback<TreeTableColumn.CellDataFeatures<LigneStock, Number>, ObservableValue<Number>>() {
            @Override
            public ObservableValue<Number> call(TreeTableColumn.CellDataFeatures<LigneStock, Number> p) {
                return new SimpleIntegerProperty(p.getValue().getValue().getSeuilMinimum());
            }
        });

        // Statut avec coloration
        statutCol.setCellValueFactory(new Callback<TreeTableColumn.CellDataFeatures<LigneStock, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TreeTableColumn.CellDataFeatures<LigneStock, String> p) {
                return new SimpleStringProperty(p.getValue().getValue().evaluerStatutStock().name());
            }
        });
        statutCol.setCellFactory(new Callback<TreeTableColumn<LigneStock, String>, TreeTableCell<LigneStock, String>>() {
            @Override
            public TreeTableCell<LigneStock, String> call(TreeTableColumn<LigneStock, String> col) {
                return new TreeTableCell<LigneStock, String>() {
                    @Override
                    protected void updateItem(String item, boolean empty) {
                        super.updateItem(item, empty);
                        getStyleClass().removeAll("statut-rupture", "statut-bas", "statut-ok");
                        if (empty || item == null) {
                            setText(null);
                        } else {
                            setText(item);
                            if (StatutStock.RUPTURE.name().equals(item)) {
                                getStyleClass().add("statut-rupture");
                            } else if (StatutStock.BAS.name().equals(item)) {
                                getStyleClass().add("statut-bas");
                            } else {
                                getStyleClass().add("statut-ok");
                            }
                        }
                    }
                };
            }
        });

        // Lots (vide pour enfants)
        lotsCol.setCellValueFactory(new Callback<TreeTableColumn.CellDataFeatures<LigneStock, Number>, ObservableValue<Number>>() {
            @Override
            public ObservableValue<Number> call(TreeTableColumn.CellDataFeatures<LigneStock, Number> p) {
                LigneStock ligne = p.getValue().getValue();
                if (ligne.estResume()) {
                    return new SimpleIntegerProperty(ligne.getNombreLots());
                }
                return new SimpleIntegerProperty(0);
            }
        });
        lotsCol.setCellFactory(new Callback<TreeTableColumn<LigneStock, Number>, TreeTableCell<LigneStock, Number>>() {
            @Override
            public TreeTableCell<LigneStock, Number> call(TreeTableColumn<LigneStock, Number> col) {
                return new TreeTableCell<LigneStock, Number>() {
                    @Override
                    protected void updateItem(Number item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || item == null) {
                            setText(null);
                        } else {
                            TreeItem<LigneStock> treeItem = getTreeTableRow().getTreeItem();
                            if (treeItem != null && treeItem.getValue() != null && treeItem.getValue().estLot()) {
                                setText("");
                            } else {
                                setText(String.valueOf(item.intValue()));
                            }
                        }
                    }
                };
            }
        });

        // Péremption avec coloration
        peremptionCol.setCellValueFactory(new Callback<TreeTableColumn.CellDataFeatures<LigneStock, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TreeTableColumn.CellDataFeatures<LigneStock, String> p) {
                Date date = p.getValue().getValue().getDatePeremption();
                if (date == null) {
                    return new SimpleStringProperty("-");
                }
                SimpleDateFormat sdf = new SimpleDateFormat(DateFormatUtils.FORMAT_DATE_IU);
                return new SimpleStringProperty(sdf.format(date));
            }
        });
        peremptionCol.setCellFactory(new Callback<TreeTableColumn<LigneStock, String>, TreeTableCell<LigneStock, String>>() {
            @Override
            public TreeTableCell<LigneStock, String> call(TreeTableColumn<LigneStock, String> col) {
                return new TreeTableCell<LigneStock, String>() {
                    @Override
                    protected void updateItem(String item, boolean empty) {
                        super.updateItem(item, empty);
                        getStyleClass().removeAll("peremption-expiree", "peremption-critique");
                        if (empty || item == null) {
                            setText(null);
                        } else {
                            setText(item);
                            TreeItem<LigneStock> treeItem = getTreeTableRow().getTreeItem();
                            if (treeItem != null && treeItem.getValue() != null) {
                                Date date = treeItem.getValue().getDatePeremption();
                                if (date != null) {
                                    StatutPeremption statut = DateFormatUtils.evaluerPeremption(date);
                                    switch (statut) {
                                        case PERIME:
                                            getStyleClass().add("peremption-expiree");
                                            break;
                                        case CRITIQUE:
                                            getStyleClass().add("peremption-critique");
                                            break;
                                        default:
                                            break;
                                    }
                                }
                            }
                        }
                    }
                };
            }
        });

        // Jours restants
        joursCol.setCellValueFactory(new Callback<TreeTableColumn.CellDataFeatures<LigneStock, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TreeTableColumn.CellDataFeatures<LigneStock, String> p) {
                Date date = p.getValue().getValue().getDatePeremption();
                if (date == null) {
                    return new SimpleStringProperty("-");
                }
                long jours = DateFormatUtils.joursAvantDate(date);
                if (jours < 0) {
                    return new SimpleStringProperty("EXPIRE (" + Math.abs(jours) + "j)");
                }
                return new SimpleStringProperty(jours + " jours");
            }
        });

        // Row factory : coloration péremption + double-clic
        treeTableView.setRowFactory(new Callback<TreeTableView<LigneStock>, TreeTableRow<LigneStock>>() {
            @Override
            public TreeTableRow<LigneStock> call(TreeTableView<LigneStock> tv) {
                final TreeTableRow<LigneStock> row = new TreeTableRow<LigneStock>() {
                    @Override
                    protected void updateItem(LigneStock item, boolean empty) {
                        super.updateItem(item, empty);
                        getStyleClass().removeAll("row-peremption-expiree", "row-peremption-critique", "tree-row-parent", "tree-row-child");
                        if (!empty && item != null) {
                            // Style parent/enfant
                            if (item.estResume()) {
                                getStyleClass().add("tree-row-parent");
                            } else {
                                getStyleClass().add("tree-row-child");
                            }
                            // Coloration péremption
                            Date date = item.getDatePeremption();
                            if (date != null) {
                                StatutPeremption statut = DateFormatUtils.evaluerPeremption(date);
                                switch (statut) {
                                    case PERIME:
                                        getStyleClass().add("row-peremption-expiree");
                                        break;
                                    case CRITIQUE:
                                        getStyleClass().add("row-peremption-critique");
                                        break;
                                    default:
                                        break;
                                }
                            }
                        }
                    }
                };
                return row;
            }
        });
        configurerDoubleClicEnfant();

        // Menu contextuel
        treeTableView.setContextMenu(com.pharmacie.view.components.MenuContextuelFactory.crud(
            new Runnable() { public void run() { handleModifier(); } },
            new Runnable() { public void run() { handleSupprimer(); } },
            new Runnable() { public void run() { handleExporterPDF(); } },
            new Runnable() { public void run() { handleActualiser(); } }
        ));
    }

    /**
     * Double-clic sur un enfant (lot) → replie le parent et le sélectionne.
     * Pour les parents, le comportement par défaut de TreeTableRowBehavior
     * gère déjà le toggle expand/collapse (clickCount % 2 == 0).
     */
    private void configurerDoubleClicEnfant() {
        treeTableView.addEventFilter(MouseEvent.MOUSE_CLICKED, new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                if (event.getButton() != MouseButton.PRIMARY || event.getClickCount() != 2) {
                    return;
                }

                TreeTableRow<?> ligneCliquee = trouverLigneDepuis(event.getTarget());
                if (ligneCliquee == null || ligneCliquee.isEmpty()) {
                    return;
                }

                @SuppressWarnings("unchecked")
                TreeTableRow<LigneStock> ligneStock = (TreeTableRow<LigneStock>) ligneCliquee;
                TreeItem<LigneStock> treeItem = ligneStock.getTreeItem();
                if (treeItem == null || treeItem.getValue() == null || treeItem.getValue().estResume()) {
                    return;
                }

                // Enfant : replier le parent et le sélectionner
                TreeItem<LigneStock> parentItem = treeItem.getParent();
                if (parentItem != null && parentItem != treeTableView.getRoot()) {
                    parentItem.setExpanded(false);
                    treeTableView.getSelectionModel().select(parentItem);
                }
                event.consume();
            }
        });
    }

    private TreeTableRow<?> trouverLigneDepuis(Object cible) {
        if (!(cible instanceof Node)) {
            return null;
        }
        Node noeud = (Node) cible;
        while (noeud != null && !(noeud instanceof TreeTableRow)) {
            noeud = noeud.getParent();
        }
        return noeud instanceof TreeTableRow ? (TreeTableRow<?>) noeud : null;
    }

    private void construireArbre(List<StockResume> resumes, String recherche, String filtre) {
        TreeItem<LigneStock> racine = new TreeItem<LigneStock>();

        int nbParentsAffiches = 0;

        for (StockResume resume : resumes) {
            if (!matchFiltre(resume, recherche, filtre)) {
                continue;
            }

            TreeItem<LigneStock> parentItem = new TreeItem<LigneStock>(new LigneStock(resume));
            parentItem.setExpanded(true);

            for (Stock lot : resume.getLots()) {
                parentItem.getChildren().add(new TreeItem<LigneStock>(new LigneStock(lot)));
            }

            racine.getChildren().add(parentItem);
            nbParentsAffiches++;
        }

        treeTableView.setRoot(racine);
        treeTableView.setShowRoot(false);

        if (statusBar != null) {
            statusBar.mettreAJourCompteur(nbParentsAffiches, masterList.size());
        }

        if (nbParentsAffiches == 0) {
            if (masterList.isEmpty()) {
                treeTableView.setPlaceholder(com.pharmacie.view.components.EmptyState.aucuneDonnee("lot de stock"));
            } else {
                String terme = (recherche != null && !recherche.isEmpty()) ? recherche : filtre;
                treeTableView.setPlaceholder(com.pharmacie.view.components.EmptyState.aucunResultat(terme != null ? terme : ""));
            }
        }
    }

    private boolean matchFiltre(StockResume resume, String recherche, String filtre) {
        // Filtre recherche
        boolean matchesSearch = true;
        if (recherche != null && !recherche.isEmpty()) {
            String lowerSearch = recherche.toLowerCase();
            matchesSearch = resume.getMedicament().getNomCommercial().toLowerCase().contains(lowerSearch)
                || resume.getMedicament().getDosage().toLowerCase().contains(lowerSearch)
                || resume.getMedicament().getFormeGalenique().toLowerCase().contains(lowerSearch);
        }

        // Filtre type
        boolean matchesFilter = true;
        if (filtre != null) {
            if ("Stock bas".equals(filtre)) {
                matchesFilter = resume.estEnAlerte();
            } else if (filtre.startsWith("Péremption proche")) {
                Date prochaine = resume.getProchainePeremption();
                matchesFilter = prochaine != null
                    && DateFormatUtils.joursAvantDate(prochaine) < DateFormatUtils.SEUIL_PEREMPTION_CRITIQUE_JOURS;
            } else if ("Stock critique".equals(filtre)) {
                matchesFilter = resume.getQuantiteTotale() == 0;
            }
        }

        return matchesSearch && matchesFilter;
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
        final TreeItem<LigneStock> selectionActuelle = treeTableView.getSelectionModel().getSelectedItem();
        final Integer medicamentSelectionneId;
        if (selectionActuelle != null && selectionActuelle.getValue() != null) {
            LigneStock ligne = selectionActuelle.getValue();
            if (ligne.estResume()) {
                medicamentSelectionneId = ligne.getResume().getMedicament().getId();
            } else {
                medicamentSelectionneId = ligne.getLot().getMedicament().getId();
            }
        } else {
            medicamentSelectionneId = null;
        }

        treeTableView.setPlaceholder(com.pharmacie.view.components.EmptyState.chargement());
        executor.execute(new Runnable() {
            public void run() {
                try {
                    final List<StockResume> resumes = stockService.listerResumesStock();
                    Platform.runLater(new Runnable() {
                        public void run() {
                            masterList.clear();
                            masterList.addAll(resumes);
                            appliquerFiltres();
                            mettreAJourAlerteBanner();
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

    private void mettreAJourAlerteBanner() {
        alertContainer.getChildren().clear();

        int nbPerimes = 0;
        int nbCritiques = 0;
        for (StockResume resume : masterList) {
            if (resume.getProchainePeremption() != null) {
                StatutPeremption statut = DateFormatUtils.evaluerPeremption(resume.getProchainePeremption());
                if (statut == StatutPeremption.PERIME) {
                    nbPerimes++;
                } else if (statut == StatutPeremption.CRITIQUE) {
                    nbCritiques++;
                }
            }
        }

        if (nbPerimes > 0) {
            String msg = nbPerimes + " médicament" + (nbPerimes > 1 ? "s" : "")
                    + " avec des lots périmés — action requise";
            alertContainer.getChildren().add(new AlertBanner(msg, AlertBanner.AlertType.DANGER, false));
        }
        if (nbCritiques > 0) {
            String msg = nbCritiques + " médicament" + (nbCritiques > 1 ? "s" : "")
                    + " en péremption proche (< " + DateFormatUtils.SEUIL_PEREMPTION_CRITIQUE_JOURS + " jours)";
            alertContainer.getChildren().add(new AlertBanner(msg, AlertBanner.AlertType.WARNING, false));
        }
    }

    private void restaurerSelection(Integer medicamentId) {
        if (medicamentId == null || treeTableView.getRoot() == null) {
            return;
        }
        for (TreeItem<LigneStock> parent : treeTableView.getRoot().getChildren()) {
            if (parent.getValue() != null && parent.getValue().estResume()
                    && parent.getValue().getResume().getMedicament().getId().equals(medicamentId)) {
                treeTableView.getSelectionModel().select(parent);
                return;
            }
        }
    }

    private void appliquerFiltres() {
        String search = searchField.getText();
        String filter = filterCombo.getValue();
        construireArbre(masterList, search, filter);
    }

    private void setToolbarDisabled(boolean disabled) {
        addBtn.setDisable(disabled);
        editBtn.setDisable(disabled);
        deleteBtn.setDisable(disabled);
    }

    /**
     * Retrouve le médicament associé à la sélection courante.
     * Si un parent est sélectionné, retourne son médicament.
     * Si un enfant est sélectionné, remonte au parent.
     */
    private Medicament getMedicamentSelection() {
        TreeItem<LigneStock> selection = treeTableView.getSelectionModel().getSelectedItem();
        if (selection == null || selection.getValue() == null) {
            return null;
        }
        LigneStock ligne = selection.getValue();
        if (ligne.estResume()) {
            return ligne.getResume().getMedicament();
        }
        // Enfant → remonter au parent
        TreeItem<LigneStock> parentItem = selection.getParent();
        if (parentItem != null && parentItem.getValue() != null && parentItem.getValue().estResume()) {
            return parentItem.getValue().getResume().getMedicament();
        }
        return ligne.getLot().getMedicament();
    }

    @FXML
    private void handleAjouter() {
        setToolbarDisabled(true);

        final Medicament medicamentPreselection = getMedicamentSelection();

        executor.execute(new Runnable() {
            public void run() {
                try {
                    final List<Medicament> medicaments = medicamentService.listerMedicaments();

                    Platform.runLater(new Runnable() {
                        public void run() {
                            setToolbarDisabled(false);
                            StockDialog dialog = new StockDialog(medicaments, null);

                            if (medicamentPreselection != null) {
                                dialog.preselectionnerMedicament(medicamentPreselection.getId());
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
        TreeItem<LigneStock> selection = treeTableView.getSelectionModel().getSelectedItem();
        if (selection == null || selection.getValue() == null) {
            AlerteUtils.afficherAvertissement("Sélection requise", "Veuillez sélectionner un lot à modifier.");
            return;
        }
        if (selection.getValue().estResume()) {
            AlerteUtils.afficherAvertissement("Sélection requise", "Veuillez sélectionner un lot (ligne enfant), pas un médicament.");
            return;
        }

        final Stock selected = selection.getValue().getLot();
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
        TreeItem<LigneStock> selection = treeTableView.getSelectionModel().getSelectedItem();
        if (selection == null || selection.getValue() == null) {
            AlerteUtils.afficherAvertissement("Sélection requise", "Veuillez sélectionner un lot à supprimer.");
            return;
        }
        if (selection.getValue().estResume()) {
            AlerteUtils.afficherAvertissement("Sélection requise", "Veuillez sélectionner un lot (ligne enfant), pas un médicament.");
            return;
        }

        Stock selected = selection.getValue().getLot();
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
        java.io.File fichier = fc.showSaveDialog(treeTableView.getScene().getWindow());
        if (fichier == null) return;

        SimpleDateFormat sdf = new SimpleDateFormat(DateFormatUtils.FORMAT_DATE_IU);
        java.util.List<String> colonnes = java.util.Arrays.asList("Médicament", "Dosage", "Forme", "Qté totale", "Seuil Min.", "Statut", "Lots", "Proch. péremption", "Jours restants");
        java.util.List<String[]> lignes = new java.util.ArrayList<String[]>();

        // Itérer sur les parents de l'arbre
        if (treeTableView.getRoot() != null) {
            for (TreeItem<LigneStock> parentItem : treeTableView.getRoot().getChildren()) {
                LigneStock ligne = parentItem.getValue();
                if (ligne == null || !ligne.estResume()) continue;
                StockResume r = ligne.getResume();
                String joursRestants = "-";
                if (r.getProchainePeremption() != null) {
                    long jours = DateFormatUtils.joursAvantDate(r.getProchainePeremption());
                    joursRestants = jours < 0 ? "EXPIRE (" + Math.abs(jours) + "j)" : jours + " jours";
                }
                lignes.add(new String[]{
                    r.getMedicament().getNomCommercial(),
                    r.getMedicament().getDosage(),
                    r.getMedicament().getFormeGalenique(),
                    String.valueOf(r.getQuantiteTotale()),
                    String.valueOf(r.getSeuilMinimum()),
                    r.evaluerStatutStock().name(),
                    String.valueOf(r.getNombreLots()),
                    r.getProchainePeremption() != null ? sdf.format(r.getProchainePeremption()) : "-",
                    joursRestants
                });
            }
        }

        try {
            com.pharmacie.util.PdfUtils.exporterTable("Stock", colonnes, lignes, fichier, masterList.size());
            AlerteUtils.afficherSucces("Export PDF généré : " + fichier.getName());
        } catch (Exception ex) {
            AlerteUtils.afficherErreur("Erreur d'export", ex.getMessage());
        }
    }
}
