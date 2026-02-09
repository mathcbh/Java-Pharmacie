package com.pharmacie.view.components;

import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.Button;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.util.Callback;

/**
 * Cellule de tableau avec un bouton d'action (suppression).
 * Utilisée dans le panier des ventes pour retirer un article.
 *
 * @param <S> le type de la ligne du tableau
 */
public class ActionButtonCell<S> extends TableCell<S, Void> {

    private final Button deleteBtn = new Button("X");

    /**
     * Crée un Callback de cell factory pour une colonne d'action (suppression).
     *
     * @param items la liste observable à modifier lors du clic
     * @param onRemove action à exécuter après suppression (peut être null)
     * @param <S> le type de la ligne du tableau
     * @return le Callback prêt à être utilisé avec setCellFactory
     */
    public static <S> Callback<TableColumn<S, Void>, TableCell<S, Void>> fabrique(
            final ObservableList<S> items, final Runnable onRemove) {
        return new Callback<TableColumn<S, Void>, TableCell<S, Void>>() {
            @Override
            public TableCell<S, Void> call(TableColumn<S, Void> param) {
                return new ActionButtonCell<S>(items, onRemove);
            }
        };
    }

    /**
     * @param items la liste observable à modifier lors du clic
     */
    public ActionButtonCell(final ObservableList<S> items, final Runnable onRemove) {
        deleteBtn.getStyleClass().add("danger");
        deleteBtn.getStyleClass().add("btn-compact");
        deleteBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                S item = getTableView().getItems().get(getIndex());
                items.remove(item);
                if (onRemove != null) {
                    onRemove.run();
                }
            }
        });
    }

    @Override
    protected void updateItem(Void item, boolean empty) {
        super.updateItem(item, empty);
        setGraphic(empty ? null : deleteBtn);
    }
}
