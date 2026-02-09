package com.pharmacie.view.dialogs;

import com.pharmacie.model.LigneVente;
import com.pharmacie.model.Vente;
import com.pharmacie.util.DateFormatConstants;
import com.pharmacie.util.FormatUtils;
import com.pharmacie.util.TableViewHelper;
import com.pharmacie.view.components.CurrencyCellFactory;
import com.pharmacie.view.components.NestedPropertyCellFactory;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.text.SimpleDateFormat;
import java.util.List;

/**
 * Dialog pour afficher les détails d'une vente.
 */
public class VenteDetailsDialog extends Dialog<Void> {

    private static final String APP_CSS = "/css/dashboard.css";

    private Vente vente;

    private ObservableList<LigneVente> lignes;
    private TableView<LigneVente> table;

    public VenteDetailsDialog(Vente vente, List<LigneVente> lignesVente) {
        this.vente = vente;
        this.lignes = FXCollections.observableArrayList(lignesVente);

        setTitle("Vente N°" + vente.getId());
        setHeaderText("Détails de la vente");

        try {
            getDialogPane().getStylesheets().add(VenteDetailsDialog.class.getResource(APP_CSS).toExternalForm());
        } catch (Exception e) {
            // Ignore
        }

        getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        getDialogPane().setPrefWidth(820);
        getDialogPane().setPrefHeight(520);

        VBox content = new VBox(12);
        content.setPadding(new Insets(12));

        content.getChildren().add(construireLigneMeta());
        content.getChildren().add(construireTableau());

        VBox.setVgrow(table, Priority.ALWAYS);

        getDialogPane().setContent(content);
    }

    private VBox construireLigneMeta() {
        SimpleDateFormat sdf = new SimpleDateFormat(DateFormatConstants.FORMAT_DATE_HEURE_IU);

        Label left = new Label("Date: " + sdf.format(vente.getDateHeure()));
        left.getStyleClass().add("text-secondary");

        Label right = new Label(FormatUtils.formaterTotal(vente.getMontantTotal()));
        right.getStyleClass().add("card-title");

        Label badge = new Label(vente.isSurOrdonnance() ? "Ordonnance: Oui" : "Ordonnance: Non");
        badge.getStyleClass().add("status-badge");
        badge.getStyleClass().add(vente.isSurOrdonnance() ? "warning" : "success");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox row = new HBox(10);
        row.setPadding(new Insets(0, 0, 4, 0));
        row.getChildren().addAll(left, spacer, badge, right);

        VBox box = new VBox(8);
        box.getStyleClass().add("tile");
        box.getChildren().add(row);
        return box;
    }

    private TableView<LigneVente> construireTableau() {
        table = new TableView<LigneVente>();
        TableViewHelper.configurerSansReordonnancement(table);

        TableColumn<LigneVente, String> medCol = new TableColumn<LigneVente, String>("Médicament");
        medCol.setPrefWidth(280);
        medCol.setCellValueFactory(new NestedPropertyCellFactory<LigneVente>(new NestedPropertyCellFactory.ExtracteurChaine<LigneVente>() {
            @Override
            public String extraire(LigneVente lv) {
                return lv.getMedicament().getNomCommercial();
            }
        }));

        TableColumn<LigneVente, String> dosageCol = new TableColumn<LigneVente, String>("Dosage");
        dosageCol.setPrefWidth(140);
        dosageCol.setCellValueFactory(new NestedPropertyCellFactory<LigneVente>(new NestedPropertyCellFactory.ExtracteurChaine<LigneVente>() {
            @Override
            public String extraire(LigneVente lv) {
                return lv.getMedicament().getDosage();
            }
        }));

        TableColumn<LigneVente, Integer> qteCol = new TableColumn<LigneVente, Integer>("Qté");
        qteCol.setPrefWidth(70);
        qteCol.setCellValueFactory(new PropertyValueFactory<LigneVente, Integer>("quantite"));

        TableColumn<LigneVente, String> puCol = new TableColumn<LigneVente, String>("Prix unit.");
        puCol.setPrefWidth(120);
        puCol.setCellValueFactory(new CurrencyCellFactory<LigneVente>(new CurrencyCellFactory.ExtracteurValeur<LigneVente>() {
            @Override
            public double extraire(LigneVente lv) {
                return lv.getPrixUnitaire();
            }
        }));

        TableColumn<LigneVente, String> stCol = new TableColumn<LigneVente, String>("Sous-total");
        stCol.setPrefWidth(140);
        stCol.setCellValueFactory(new CurrencyCellFactory<LigneVente>(new CurrencyCellFactory.ExtracteurValeur<LigneVente>() {
            @Override
            public double extraire(LigneVente lv) {
                return lv.getSousTotal();
            }
        }));

        table.getColumns().add(medCol);
        table.getColumns().add(dosageCol);
        table.getColumns().add(qteCol);
        table.getColumns().add(puCol);
        table.getColumns().add(stCol);

        table.setItems(lignes);
        table.setPlaceholder(new Label("Aucune ligne trouvée"));
        return table;
    }
}
