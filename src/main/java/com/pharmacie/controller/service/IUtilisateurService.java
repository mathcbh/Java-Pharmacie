package com.pharmacie.controller.service;

import com.pharmacie.exception.DroitsInsuffisantsException;
import com.pharmacie.model.Utilisateur;

import java.sql.SQLException;
import java.util.List;

/**
 * Interface pour le service de gestion des utilisateurs.
 */
public interface IUtilisateurService {

    boolean creerUtilisateur(Utilisateur utilisateur) throws SQLException, DroitsInsuffisantsException;

    boolean modifierUtilisateur(Utilisateur utilisateur) throws SQLException, DroitsInsuffisantsException;

    boolean supprimerUtilisateur(Integer id) throws SQLException, DroitsInsuffisantsException;

    List<Utilisateur> listerUtilisateurs() throws SQLException;

    Utilisateur trouverUtilisateurParId(Integer id) throws SQLException;

    boolean reinitialiserMotDePasse(Integer utilisateurId, String nouveauMotDePasse)
            throws SQLException, DroitsInsuffisantsException;
}
