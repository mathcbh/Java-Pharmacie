package com.pharmacie.util;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import javafx.util.Callback;

import java.util.function.Function;

/**
 * Classe utilitaire pour configurer les TableView selon les meilleures pratiques.
 * Style macOS / Linux avec comportement professionnel.
 */
public class TableViewHelper {

    /**
     * Configure une TableView avec les paramètres optimaux pour une application professionnelle.
     * - Désactive le réordonnancement des colonnes
     * - Configure la politique de redimensionnement
     * - Applique les styles appropriés
     */
    public static <T> void configure(TableView<T> table) {
        // Style de base
        table.getStyleClass().add("data-table");

        // Politique de redimensionnement : les colonnes remplissent l'espace
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        // Placeholder par défaut
        table.setPlaceholder(new Label("Aucune donnée"));

        // Désactiver la sélection multiple par défaut (optionnel)
        table.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);

        // Focus traversable
        table.setFocusTraversable(true);
    }

    /**
     * Configure une TableView et désactive le réordonnancement des colonnes.
     */
    public static <T> void configureNoReorder(final TableView<T> table) {
        configure(table);

        // Désactiver le réordonnancement des colonnes
        table.skinProperty().addListener(new ChangeListener<Skin<?>>() {
            @Override
            public void changed(ObservableValue<? extends Skin<?>> obs, Skin<?> oldSkin, Skin<?> newSkin) {
                if (newSkin != null) {
                    for (TableColumn<T, ?> col : table.getColumns()) {
                        col.setReorderable(false);
                    }
                }
            }
        });
    }

    /**
     * Configure une TableView avec colonnes fixes (pas de redimensionnement ni réordonnancement).
     */
    public static <T> void configureFixed(final TableView<T> table) {
        configureNoReorder(table);

        // Colonnes non redimensionnables
        table.skinProperty().addListener(new ChangeListener<Skin<?>>() {
            @Override
            public void changed(ObservableValue<? extends Skin<?>> obs, Skin<?> oldSkin, Skin<?> newSkin) {
                if (newSkin != null) {
                    for (TableColumn<T, ?> col : table.getColumns()) {
                        col.setResizable(false);
                    }
                }
            }
        });
    }

    /**
     * Crée une colonne texte simple avec PropertyValueFactory.
     */
    public static <T> TableColumn<T, String> textColumn(String title, String property, double width) {
        TableColumn<T, String> col = new TableColumn<T, String>(title);
        col.setCellValueFactory(new PropertyValueFactory<T, String>(property));
        col.setPrefWidth(width);
        col.setMinWidth(width * 0.5);
        col.setSortable(true);
        return col;
    }

    /**
     * Crée une colonne texte avec fonction de transformation.
     */
    public static <T> TableColumn<T, String> textColumn(String title, double width, final Function<T, String> valueGetter) {
        TableColumn<T, String> col = new TableColumn<T, String>(title);
        col.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<T, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<T, String> cellData) {
                return new SimpleStringProperty(valueGetter.apply(cellData.getValue()));
            }
        });
        col.setPrefWidth(width);
        col.setMinWidth(width * 0.5);
        col.setSortable(true);
        return col;
    }

    /**
     * Crée une colonne numérique formatée (ex: prix).
     */
    public static <T> TableColumn<T, String> currencyColumn(String title, double width, final Function<T, Double> valueGetter) {
        TableColumn<T, String> col = new TableColumn<T, String>(title);
        col.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<T, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<T, String> cellData) {
                return new SimpleStringProperty(FormatUtils.formatMonnaie(valueGetter.apply(cellData.getValue())));
            }
        });
        col.setPrefWidth(width);
        col.setStyle("-fx-alignment: CENTER-RIGHT;");
        col.setSortable(true);
        return col;
    }

    /**
     * Crée une colonne avec statut coloré.
     */
    public static <T> TableColumn<T, String> statusColumn(String title, double width,
            final Function<T, String> valueGetter, final Function<T, StatusType> statusGetter) {

        TableColumn<T, String> col = new TableColumn<T, String>(title);
        col.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<T, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<T, String> cellData) {
                return new SimpleStringProperty(valueGetter.apply(cellData.getValue()));
            }
        });
        col.setPrefWidth(width);

        col.setCellFactory(new Callback<TableColumn<T, String>, TableCell<T, String>>() {
            @Override
            public TableCell<T, String> call(TableColumn<T, String> column) {
                return new TableCell<T, String>() {
                    @Override
                    protected void updateItem(String item, boolean empty) {
                        super.updateItem(item, empty);
                        getStyleClass().removeAll("status-ok", "status-warning", "status-danger", "status-info");

                        if (empty || item == null || getTableRow() == null || getTableRow().getItem() == null) {
                            setText(null);
                            setGraphic(null);
                        } else {
                            setText(item);
                            @SuppressWarnings("unchecked")
                            T rowItem = (T) getTableRow().getItem();
                            StatusType status = statusGetter.apply(rowItem);
                            if (status != null) {
                                getStyleClass().add(status.getStyleClass());
                            }
                        }
                    }
                };
            }
        });

        return col;
    }

    /**
     * Crée une colonne avec un bouton d'action.
     */
    public static <T> TableColumn<T, Void> actionColumn(String title, double width,
            String buttonText, final java.util.function.Consumer<T> onAction) {

        TableColumn<T, Void> col = new TableColumn<T, Void>(title);
        col.setPrefWidth(width);
        col.setSortable(false);
        col.setReorderable(false);

        col.setCellFactory(new Callback<TableColumn<T, Void>, TableCell<T, Void>>() {
            @Override
            public TableCell<T, Void> call(TableColumn<T, Void> param) {
                return new TableCell<T, Void>() {
                    private final Button btn = new Button(buttonText);

                    {
                        btn.getStyleClass().add("btn-table-action");
                        btn.setOnAction(new EventHandler<ActionEvent>() {
                            @Override
                            public void handle(ActionEvent event) {
                                T item = getTableView().getItems().get(getIndex());
                                onAction.accept(item);
                            }
                        });
                    }

                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        setGraphic(empty ? null : btn);
                    }
                };
            }
        });

        return col;
    }

    /**
     * Crée une colonne avec bouton de suppression.
     */
    public static <T> TableColumn<T, Void> deleteColumn(double width, final java.util.function.Consumer<T> onDelete) {
        TableColumn<T, Void> col = new TableColumn<T, Void>("");
        col.setPrefWidth(width);
        col.setMaxWidth(width);
        col.setMinWidth(width);
        col.setSortable(false);
        col.setReorderable(false);
        col.setResizable(false);

        col.setCellFactory(new Callback<TableColumn<T, Void>, TableCell<T, Void>>() {
            @Override
            public TableCell<T, Void> call(TableColumn<T, Void> param) {
                return new TableCell<T, Void>() {
                    private final Button btn = new Button("✕");

                    {
                        btn.getStyleClass().addAll("btn-table-action", "danger");
                        btn.setOnAction(new EventHandler<ActionEvent>() {
                            @Override
                            public void handle(ActionEvent event) {
                                T item = getTableView().getItems().get(getIndex());
                                onDelete.accept(item);
                            }
                        });
                    }

                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        setGraphic(empty ? null : btn);
                        setAlignment(Pos.CENTER);
                    }
                };
            }
        });

        return col;
    }

    /**
     * Enum pour les types de statut avec leurs classes CSS.
     */
    public enum StatusType {
        OK("status-ok"),
        WARNING("status-warning"),
        DANGER("status-danger"),
        INFO("status-info");

        private final String styleClass;

        StatusType(String styleClass) {
            this.styleClass = styleClass;
        }

        public String getStyleClass() {
            return styleClass;
        }
    }
}
