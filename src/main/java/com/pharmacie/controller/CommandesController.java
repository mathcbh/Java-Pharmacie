package com.pharmacie.controller;

import com.pharmacie.controller.service.CommandeService;
import com.pharmacie.controller.service.FournisseurService;
import com.pharmacie.controller.service.MedicamentService;
import com.pharmacie.exception.DroitsInsuffisantsException;
import com.pharmacie.model.Commande;
import com.pharmacie.model.LigneCommande;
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
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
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
import java.util.Date;
import java.util.List;
import java.util.Optional;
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
        if (!Role.PHARMACIEN.name().equals(SessionManager.getInstance().getUtilisateur().getRole())) {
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
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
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
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
                return new SimpleStringProperty(sdf.format(dateReception));
            }
        });

        statutCol.setCellValueFactory(new PropertyValueFactory<Commande, String>("statut"));
        statutCol.setCellFactory(new Callback<TableColumn<Commande, String>, TableCell<Commande, String>>() {
            @Override
            public TableCell<Commande, String> call(TableColumn<Commande, String> col) {
                return new TableCell<Commande, String>() {
                    @Override
                    protected void updateItem(String item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || item == null) {
                            setText(null);
                            setStyle("");
                        } else {
                            setText(item);
                            if ("EN_COURS".equals(item)) {
                                setStyle("-fx-text-fill: #3498db; -fx-font-weight: bold;");
                            } else if ("RECUE".equals(item)) {
                                setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                            } else if ("ANNULEE".equals(item)) {
                                setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                            }
                        }
                    }
                };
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
        try {
            List<Commande> commandes = commandeService.listerCommandes();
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

        } catch (SQLException e) {
            AlertUtils.showError("Erreur de chargement", "Impossible de charger les commandes: " + e.getMessage());
        }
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
                        matchesFilter = "EN_COURS".equals(commande.getStatut());
                    } else if ("Reçues".equals(filter)) {
                        matchesFilter = "RECUE".equals(commande.getStatut());
                    } else if ("Annulées".equals(filter)) {
                        matchesFilter = "ANNULEE".equals(commande.getStatut());
                    }
                }

                return matchesSearch && matchesFilter;
            }
        });
    }

    @FXML
    private void handleNouvelle() {
        CommandeDialog dialog = new CommandeDialog(fournisseurService);
        Optional<Commande> result = dialog.showAndWait();

        if (result.isPresent()) {
            try {
                if (commandeService.creerCommande(result.get())) {
                    loadData();
                    AlertUtils.showSuccess("Commande créée avec succès! (N° " + result.get().getId() + ")");
                }
            } catch (DroitsInsuffisantsException e) {
                AlertUtils.showWarning("Droits insuffisants", e.getMessage());
            } catch (SQLException e) {
                AlertUtils.showError("Erreur", "Impossible de créer la commande: " + e.getMessage());
            }
        }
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
        Commande selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtils.showWarning("Sélection requise", "Veuillez sélectionner une commande à réceptionner.");
            return;
        }

        if (!"EN_COURS".equals(selected.getStatut())) {
            AlertUtils.showWarning("Action impossible", "Seules les commandes en cours peuvent être réceptionnées.");
            return;
        }

        // Check if order has lines
        List<LigneCommande> lignes;
        try {
            lignes = commandeService.listerLignesCommande(selected.getId());
            if (lignes.isEmpty()) {
                AlertUtils.showWarning("Commande vide", "Cette commande n'a pas de lignes. Ajoutez des lignes avant de réceptionner.");
                return;
            }
        } catch (SQLException e) {
            AlertUtils.showError("Erreur", "Impossible de charger les lignes: " + e.getMessage());
            return;
        }

        // Show reception dialog
        ReceptionDialog dialog = new ReceptionDialog(commandeService, selected, lignes);
        Optional<Boolean> result = dialog.showAndWait();

        if (result.isPresent() && result.get()) {
            loadData();
            AlertUtils.showSuccess("Commande réceptionnée et stock mis à jour!");
        }
    }

    @FXML
    private void handleAnnuler() {
        Commande selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtils.showWarning("Sélection requise", "Veuillez sélectionner une commande à annuler.");
            return;
        }

        if (!"EN_COURS".equals(selected.getStatut())) {
            AlertUtils.showWarning("Action impossible", "Seules les commandes en cours peuvent être annulées.");
            return;
        }
        boolean confirm = AlertUtils.showConfirm(
                "Annuler la commande N°" + selected.getId() + "?",
                "Cette action est irréversible."
        );
        if (confirm) {
            try {
                selected.setStatut("ANNULEE");
                if (commandeService.modifierCommande(selected)) {
                    loadData();
                    AlertUtils.showSuccess("Commande annulée.");
                }
            } catch (DroitsInsuffisantsException e) {
                AlertUtils.showWarning("Droits insuffisants", e.getMessage());
            } catch (SQLException e) {
                AlertUtils.showError("Erreur", "Impossible d'annuler la commande: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleActualiser() {
        loadData();
    }

    private void showCommandeDetails(Commande commande) {
        LignesCommandeDialog dialog = new LignesCommandeDialog(commandeService, medicamentService, commande);
        dialog.showAndWait();
        loadData();
    }
}
