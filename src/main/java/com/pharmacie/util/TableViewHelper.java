package com.pharmacie.util;

import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.TreeTableColumn;
import javafx.scene.control.TreeTableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.HBox;
import javafx.beans.property.SimpleStringProperty;
import javafx.util.Callback;

import java.util.function.Function;

public class TableViewHelper {

    private static final int LIGNES_PAR_DEFILEMENT = 1;
    private static final double FACTEUR_LISSAGE = 0.025;

    // ==================== Surcharges TreeTableView ====================

    public static <T> void configurer(TreeTableView<T> table) {
        table.getStyleClass().add("data-table");
        table.setColumnResizePolicy(TreeTableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("Aucune donnée"));
        table.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        table.setFocusTraversable(true);
        activerDefilementFluide(table);
    }

    public static <T> void configurerSansReordonnancement(final TreeTableView<T> table) {
        configurer(table);
        table.setSortPolicy(new Callback<TreeTableView<T>, Boolean>() {
            @Override
            public Boolean call(TreeTableView<T> param) {
                return false;
            }
        });
        table.skinProperty().addListener(new ChangeListener<Skin<?>>() {
            @Override
            public void changed(ObservableValue<? extends Skin<?>> obs, Skin<?> oldSkin, Skin<?> newSkin) {
                if (newSkin != null) {
                    for (TreeTableColumn<T, ?> col : table.getColumns()) {
                        col.setReorderable(false);
                        col.setSortable(false);
                    }
                }
            }
        });
    }

    private static <T> void activerDefilementFluide(TreeTableView<T> table) {
        table.skinProperty().addListener(new ChangeListener<Skin<?>>() {
            @Override
            public void changed(ObservableValue<? extends Skin<?>> obs, Skin<?> oldSkin, Skin<?> newSkin) {
                if (newSkin == null) return;
                obs.removeListener(this);

                Platform.runLater(new Runnable() {
                    @Override
                    public void run() {
                        ScrollBar barre = trouverBarreDefilementVerticale(table);
                        if (barre == null) return;
                        installerDefilementFluide(table, barre);
                    }
                });
            }
        });
    }

    private static <T> void installerDefilementFluide(TreeTableView<T> table, ScrollBar barre) {
        final double[] cible = { barre.getValue() };
        final boolean[] actif = { false };

        final AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long maintenant) {
                double actuel = barre.getValue();
                double diff = cible[0] - actuel;

                if (Math.abs(diff) < 0.0001) {
                    barre.setValue(cible[0]);
                    actif[0] = false;
                    stop();
                    return;
                }

                barre.setValue(actuel + diff * FACTEUR_LISSAGE);
            }
        };

        table.addEventFilter(ScrollEvent.SCROLL, new EventHandler<ScrollEvent>() {
            @Override
            public void handle(ScrollEvent event) {
                event.consume();

                int nbItems = table.getExpandedItemCount();
                if (nbItems == 0) return;

                double increment = (event.getDeltaY() / 40.0) * LIGNES_PAR_DEFILEMENT / nbItems;
                cible[0] = Math.max(0, Math.min(1, cible[0] - increment));

                if (!actif[0]) {
                    actif[0] = true;
                    timer.start();
                }
            }
        });

        barre.valueProperty().addListener(new ChangeListener<Number>() {
            @Override
            public void changed(ObservableValue<? extends Number> obs, Number oldVal, Number newVal) {
                if (!actif[0]) {
                    cible[0] = newVal.doubleValue();
                }
            }
        });
    }

    private static ScrollBar trouverBarreDefilementVerticale(TreeTableView<?> table) {
        for (Node node : table.lookupAll(".scroll-bar")) {
            if (node instanceof ScrollBar) {
                ScrollBar sb = (ScrollBar) node;
                if (sb.getOrientation() == Orientation.VERTICAL) {
                    return sb;
                }
            }
        }
        return null;
    }

    // ==================== TableView ====================

    public static <T> void configurer(TableView<T> table) {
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

        // Défilement fluide
        activerDefilementFluide(table);
    }

    public static <T> void configurerSansReordonnancement(final TableView<T> table) {
        configurer(table);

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

    public static <T> void configurerFixe(final TableView<T> table) {
        configurerSansReordonnancement(table);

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

    private static <T> void activerDefilementFluide(TableView<T> table) {
        table.skinProperty().addListener(new ChangeListener<Skin<?>>() {
            @Override
            public void changed(ObservableValue<? extends Skin<?>> obs, Skin<?> oldSkin, Skin<?> newSkin) {
                if (newSkin == null) return;
                obs.removeListener(this);

                Platform.runLater(new Runnable() {
                    @Override
                    public void run() {
                        ScrollBar barre = trouverBarreDefilementVerticale(table);
                        if (barre == null) return;
                        installerDefilementFluide(table, barre);
                    }
                });
            }
        });
    }

    private static <T> void installerDefilementFluide(TableView<T> table, ScrollBar barre) {
        final double[] cible = { barre.getValue() };
        final boolean[] actif = { false };

        final AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long maintenant) {
                double actuel = barre.getValue();
                double diff = cible[0] - actuel;

                if (Math.abs(diff) < 0.0001) {
                    barre.setValue(cible[0]);
                    actif[0] = false;
                    stop();
                    return;
                }

                barre.setValue(actuel + diff * FACTEUR_LISSAGE);
            }
        };

        table.addEventFilter(ScrollEvent.SCROLL, new EventHandler<ScrollEvent>() {
            @Override
            public void handle(ScrollEvent event) {
                event.consume();

                int nbItems = table.getItems().size();
                if (nbItems == 0) return;

                double increment = (event.getDeltaY() / 40.0) * LIGNES_PAR_DEFILEMENT / nbItems;
                cible[0] = Math.max(0, Math.min(1, cible[0] - increment));

                if (!actif[0]) {
                    actif[0] = true;
                    timer.start();
                }
            }
        });

        // Synchroniser la cible quand le scroll change par d'autres moyens (clavier, clic)
        barre.valueProperty().addListener(new ChangeListener<Number>() {
            @Override
            public void changed(ObservableValue<? extends Number> obs, Number oldVal, Number newVal) {
                if (!actif[0]) {
                    cible[0] = newVal.doubleValue();
                }
            }
        });
    }

    private static ScrollBar trouverBarreDefilementVerticale(TableView<?> table) {
        for (Node node : table.lookupAll(".scroll-bar")) {
            if (node instanceof ScrollBar) {
                ScrollBar sb = (ScrollBar) node;
                if (sb.getOrientation() == Orientation.VERTICAL) {
                    return sb;
                }
            }
        }
        return null;
    }

    public static <T> TableColumn<T, String> colonneTexte(String title, String property, double width) {
        TableColumn<T, String> col = new TableColumn<T, String>(title);
        col.setCellValueFactory(new PropertyValueFactory<T, String>(property));
        col.setPrefWidth(width);
        col.setMinWidth(width * 0.5);
        col.setSortable(true);
        return col;
    }

    public static <T> TableColumn<T, String> colonneTexte(String title, double width, final Function<T, String> valueGetter) {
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

    public static <T> TableColumn<T, String> colonneMonnaie(String title, double width, final Function<T, Double> valueGetter) {
        TableColumn<T, String> col = new TableColumn<T, String>(title);
        col.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<T, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<T, String> cellData) {
                return new SimpleStringProperty(FormatUtils.formaterMonnaie(valueGetter.apply(cellData.getValue())));
            }
        });
        col.setPrefWidth(width);
        col.setStyle("-fx-alignment: CENTER-RIGHT;");
        col.setSortable(true);
        return col;
    }

    public static <T> TableColumn<T, String> colonneStatut(String title, double width,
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

    public static <T> TableColumn<T, Void> colonneAction(String title, double width,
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

    public static <T> TableColumn<T, Void> colonneSuppression(double width, final java.util.function.Consumer<T> onDelete) {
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
