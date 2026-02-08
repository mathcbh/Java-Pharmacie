package com.pharmacie.view.components;

import com.pharmacie.model.Stock;
import com.pharmacie.util.DateFormatConstants;
import javafx.scene.control.TableCell;

import java.util.Date;
import java.util.concurrent.TimeUnit;

/**
 * Cellule de tableau pour afficher la date de péremption avec coloration.
 * Expiré = rouge, proche du seuil critique = orange, sinon style par défaut.
 */
public class DatePeremptionCell extends TableCell<Stock, String> {

    @Override
    protected void updateItem(String item, boolean empty) {
        super.updateItem(item, empty);
        if (empty || item == null) {
            setText(null);
            setStyle("");
        } else {
            setText(item);
            Stock stock = getTableRow().getItem();
            if (stock != null) {
                long daysUntilExpiry = getDaysUntilExpiry(stock.getDatePeremption());
                if (daysUntilExpiry < 0) {
                    setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                } else if (daysUntilExpiry < DateFormatConstants.SEUIL_PEREMPTION_CRITIQUE_JOURS) {
                    setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold;");
                } else {
                    setStyle("");
                }
            }
        }
    }

    private long getDaysUntilExpiry(Date expiryDate) {
        long diffInMillies = expiryDate.getTime() - new Date().getTime();
        return TimeUnit.DAYS.convert(diffInMillies, TimeUnit.MILLISECONDS);
    }
}
