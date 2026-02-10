package com.pharmacie.controller.service;

import com.pharmacie.exception.AuthentificationException;
import com.pharmacie.model.Utilisateur;
import com.pharmacie.model.dao.UtilisateurDao;
import com.pharmacie.util.SessionManager;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.SQLException;

/**
 * Service d'authentification (login/logout, changement de mot de passe).
 */
public class AuthentificationService {

    private UtilisateurDao utilisateurDao;
    private SessionManager sessionManager;

    public AuthentificationService() {
        this.utilisateurDao = new UtilisateurDao();
        this.sessionManager = SessionManager.obtenirInstance();
    }

    /**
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
            Utilisateur utilisateur = utilisateurDao.trouverParLogin(login);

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

    public void deconnexion() {
        sessionManager.deconnexion();
    }

    public Utilisateur getUtilisateurCourant() {
        return sessionManager.getUtilisateur();
    }

    public boolean estConnecte() {
        return sessionManager.estConnecte();
    }

    /**
     * Vérifie l'ancien mot de passe avant d'appliquer le nouveau.
     * @throws AuthentificationException si l'ancien mot de passe est incorrect
     */
    public void changerMotDePasse(int userId, String ancienMdp, String nouveauMdp)
            throws AuthentificationException {
        try {
            Utilisateur user = utilisateurDao.trouverParId(userId);
            if (user == null) {
                throw new AuthentificationException("Utilisateur introuvable");
            }
            if (!BCrypt.checkpw(ancienMdp, user.getPasswordHash())) {
                throw new AuthentificationException("Ancien mot de passe incorrect");
            }
            String newHash = BCrypt.hashpw(nouveauMdp, BCrypt.gensalt());
            utilisateurDao.modifierMotDePasse(userId, newHash);
        } catch (SQLException e) {
            throw new AuthentificationException("Erreur lors du changement de mot de passe", e);
        }
    }
}
