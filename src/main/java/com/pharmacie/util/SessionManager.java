package com.pharmacie.util;

import com.pharmacie.model.Utilisateur;

/**
 * Gestionnaire de session utilisateur (Singleton).
 * Stocke l'utilisateur actuellement connecté.
 */
public class SessionManager {

    private static SessionManager instance;
    private volatile Utilisateur utilisateurCourant;

    private SessionManager() {
        this.utilisateurCourant = null;
    }

    /**
     * Récupère l'instance unique du SessionManager.
     *
     * @return l'instance unique
     */
    public static synchronized SessionManager obtenirInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    /**
     * Définit l'utilisateur actuellement connecté.
     *
     * @param utilisateur l'utilisateur connecté
     */
    public void setUtilisateur(Utilisateur utilisateur) {
        this.utilisateurCourant = utilisateur;
    }

    /**
     * Récupère l'utilisateur actuellement connecté.
     *
     * @return l'utilisateur connecté, ou null si aucun
     */
    public Utilisateur getUtilisateur() {
        return utilisateurCourant;
    }

    /**
     * Déconnecte l'utilisateur courant.
     */
    public void deconnexion() {
        this.utilisateurCourant = null;
    }

    /**
     * Vérifie si un utilisateur est connecté.
     *
     * @return true si un utilisateur est connecté
     */
    public boolean estConnecte() {
        return utilisateurCourant != null;
    }

    /**
     * Réinitialise l'instance pour les tests unitaires.
     * NE PAS UTILISER EN PRODUCTION.
     */
    public static synchronized void reinitialiserPourTests() {
        if (instance != null) {
            instance.utilisateurCourant = null;
        }
    }
}
