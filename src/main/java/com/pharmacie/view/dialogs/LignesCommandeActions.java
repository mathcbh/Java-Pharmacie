package com.pharmacie.view.dialogs;

import com.pharmacie.exception.DroitsInsuffisantsException;
import com.pharmacie.model.LigneCommande;
import com.pharmacie.model.Stock;

import java.sql.SQLException;
import java.util.List;

/**
 * Interface callback pour découpler le dialog des lignes de commande des services.
 * Le contrôleur implémente cette interface via une classe anonyme.
 */
public interface LignesCommandeActions {
    List<LigneCommande> chargerLignes() throws SQLException;
    boolean creerLigne(LigneCommande ligne) throws DroitsInsuffisantsException, SQLException;
    boolean modifierLigne(LigneCommande ligne) throws DroitsInsuffisantsException, SQLException;
    boolean supprimerLigne(int ligneId) throws DroitsInsuffisantsException, SQLException;
    List<Stock> listerStocksBas() throws SQLException;
    int ajouterProduitsEnAlerte(List<LigneCommande> lignesExistantes) throws DroitsInsuffisantsException, SQLException;
}
