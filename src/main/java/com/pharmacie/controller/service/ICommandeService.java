package com.pharmacie.controller.service;

import com.pharmacie.controller.service.dto.LigneCommandeDto;
import com.pharmacie.exception.DroitsInsuffisantsException;
import com.pharmacie.model.Commande;
import com.pharmacie.model.LigneCommande;
import com.pharmacie.model.Stock;

import java.sql.SQLException;
import java.util.List;

/**
 * Interface pour le service de gestion des commandes fournisseurs.
 */
public interface ICommandeService {

    boolean creerCommande(Commande commande) throws SQLException, DroitsInsuffisantsException;

    boolean creerLigneCommande(LigneCommande ligneCommande) throws SQLException, DroitsInsuffisantsException;

    boolean modifierLigneCommande(LigneCommande ligneCommande) throws SQLException, DroitsInsuffisantsException;

    boolean supprimerLigneCommande(Integer id) throws SQLException, DroitsInsuffisantsException;

    void receptionnerCommande(Integer commandeId, List<LigneCommandeDto> lignes)
            throws SQLException, DroitsInsuffisantsException;

    int ajouterProduitsEnAlerte(Commande commande, List<LigneCommande> lignesExistantes, List<Stock> stocksBas)
            throws SQLException, DroitsInsuffisantsException;

    List<Commande> listerCommandes() throws SQLException;

    Commande trouverCommandeParId(Integer id) throws SQLException;

    List<LigneCommande> listerLignesCommande(Integer commandeId) throws SQLException;

    boolean modifierCommande(Commande commande) throws SQLException, DroitsInsuffisantsException;

    boolean supprimerCommande(Integer id) throws SQLException, DroitsInsuffisantsException;
}
