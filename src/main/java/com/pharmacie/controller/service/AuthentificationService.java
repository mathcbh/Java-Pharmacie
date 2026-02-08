package com.pharmacie.controller.service;

import com.pharmacie.exception.AuthentificationException;
import com.pharmacie.model.Utilisateur;
import com.pharmacie.model.dao.UtilisateurDao;
import com.pharmacie.util.SessionManager;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.SQLException;

/**
 * Service de gestion de l'authentification.
 */
public class AuthentificationService implements IAuthentificationService {

    private UtilisateurDao utilisateurDao;
    private SessionManager sessionManager;

    public AuthentificationService() {
        this.utilisateurDao = new UtilisateurDao();
        this.sessionManager = SessionManager.getInstance();
    }

    /**
     * Authentifie un utilisateur avec login et mot de passe.
     *
     * @param login le login de l'utilisateur
     * @param motDePasse le mot de passe en clair
     * @return l'utilisateur authentifié
     * @throws AuthentificationException si le login ou le mot de passe est incorrect
     */
    public Utilisateur connexion(String login, String motDePasse) throws AuthentificationException {
        if (login == null || login.isEmpty()) {
            throw new AuthentificationException("Le login est requis");
        }

        if (motDePasse == null || motDePasse.isEmpty()) {
            throw new AuthentificationException("Le mot de passe est requis");
        }

        try {
            Utilisateur utilisateur = utilisateurDao.findByLogin(login);

            if (utilisateur == null) {
                throw new AuthentificationException("Login ou mot de passe incorrect");
            }

            if (!BCrypt.checkpw(motDePasse, utilisateur.getPasswordHash())) {
                throw new AuthentificationException("Login ou mot de passe incorrect");
            }

            sessionManager.setUtilisateur(utilisateur);
            return utilisateur;

        } catch (SQLException e) {
            throw new AuthentificationException("Erreur lors de l'authentification", e);
        }
    }

    /**
     * Déconnecte l'utilisateur courant.
     */
    public void deconnexion() {
        sessionManager.deconnexion();
    }

    /**
     * Récupère l'utilisateur actuellement connecté.
     *
     * @return l'utilisateur connecté, ou null si aucun
     */
    public Utilisateur getUtilisateurCourant() {
        return sessionManager.getUtilisateur();
    }

    /**
     * Vérifie si un utilisateur est connecté.
     *
     * @return true si un utilisateur est connecté
     */
    public boolean estConnecte() {
        return sessionManager.estConnecte();
    }

    /**
     * Change le mot de passe d'un utilisateur après vérification de l'ancien.
     *
     * @param userId l'identifiant de l'utilisateur
     * @param ancienMdp l'ancien mot de passe en clair
     * @param nouveauMdp le nouveau mot de passe en clair
     * @throws AuthentificationException si l'ancien mot de passe est incorrect ou erreur technique
     */
    public void changerMotDePasse(int userId, String ancienMdp, String nouveauMdp)
            throws AuthentificationException {
        try {
            Utilisateur user = utilisateurDao.findById(userId);
            if (user == null) {
                throw new AuthentificationException("Utilisateur introuvable");
            }
            if (!BCrypt.checkpw(ancienMdp, user.getPasswordHash())) {
                throw new AuthentificationException("Ancien mot de passe incorrect");
            }
            String newHash = BCrypt.hashpw(nouveauMdp, BCrypt.gensalt());
            utilisateurDao.updatePassword(userId, newHash);
        } catch (SQLException e) {
            throw new AuthentificationException("Erreur lors du changement de mot de passe", e);
        }
    }
}
