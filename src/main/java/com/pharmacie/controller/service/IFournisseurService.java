package com.pharmacie.controller.service;

import com.pharmacie.exception.DroitsInsuffisantsException;
import com.pharmacie.exception.EnregistrementsLiesException;
import com.pharmacie.model.Fournisseur;

import java.sql.SQLException;
import java.util.List;

/**
 * Interface pour le service de gestion des fournisseurs.
 */
public interface IFournisseurService {

    List<Fournisseur> listerFournisseurs() throws SQLException;

    Fournisseur trouverFournisseurParId(Integer id) throws SQLException;

    boolean creerFournisseur(Fournisseur fournisseur) throws SQLException, DroitsInsuffisantsException;

    boolean modifierFournisseur(Fournisseur fournisseur) throws SQLException, DroitsInsuffisantsException;

    boolean supprimerFournisseur(Integer id) throws SQLException, DroitsInsuffisantsException, EnregistrementsLiesException;
}
