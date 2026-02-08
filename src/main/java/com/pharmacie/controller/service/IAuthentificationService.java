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

    /**
     * Change le mot de passe d'un utilisateur.
     *
     * @param userId l'identifiant de l'utilisateur
     * @param ancienMdp l'ancien mot de passe en clair
     * @param nouveauMdp le nouveau mot de passe en clair
     * @throws AuthentificationException si l'ancien mot de passe est incorrect ou erreur technique
     */
    void changerMotDePasse(int userId, String ancienMdp, String nouveauMdp) throws AuthentificationException;
}
