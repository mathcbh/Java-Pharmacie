package com.pharmacie.view.components;

import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.Button;
import javafx.scene.control.TableCell;

/**
 * Cellule de tableau avec un bouton d'action (suppression).
 * Utilisée dans le panier des ventes pour retirer un article.
 *
 * @param <S> le type de la ligne du tableau
 */
public class ActionButtonCell<S> extends TableCell<S, Void> {

    private final Button deleteBtn = new Button("X");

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
