package com.pharmacie.controller.service;

import com.pharmacie.exception.AuthentificationException;
import com.pharmacie.model.Utilisateur;

/**
 * Interface pour le service d'authentification.
 */
public interface IAuthentificationService {

    Utilisateur connexion(String login, String motDePasse) throws AuthentificationException;

    void deconnexion();

    Utilisateur getUtilisateurCourant();

    boolean estConnecte();
}
