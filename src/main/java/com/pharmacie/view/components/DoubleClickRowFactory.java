package com.pharmacie.view.components;

import javafx.event.EventHandler;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.input.MouseEvent;
import javafx.util.Callback;

/**
 * Row factory réutilisable qui détecte le double-clic sur une ligne non vide.
 * Extrait la gestion d'événements de double-clic de la couche contrôleur vers la couche vue.
 *
 * @param <S> le type de la ligne du tableau
 */
public class DoubleClickRowFactory<S> implements Callback<TableView<S>, TableRow<S>> {

    private final RowAction<S> action;

    /**
     * Interface fonctionnelle pour l'action à exécuter au double-clic.
     *
     * @param <S> le type de l'élément de la ligne
     */
    public interface RowAction<S> {
        void execute(S item);
    }

    /**
     * @param action l'action à exécuter quand l'utilisateur double-clique sur une ligne
     */
    public DoubleClickRowFactory(RowAction<S> action) {
        this.action = action;
    }

    @Override
    public TableRow<S> call(TableView<S> tv) {
        final TableRow<S> row = new TableRow<S>();
        row.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    action.execute(row.getItem());
                }
            }
        });
        return row;
    }
}
