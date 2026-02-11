package com.pharmacie.util;

import com.pharmacie.model.Utilisateur;

public class SessionUtils {

    private static SessionUtils instance;
    private volatile Utilisateur utilisateurCourant;

    private SessionUtils() {
        this.utilisateurCourant = null;
    }

    public static synchronized SessionUtils obtenirInstance() {
        if (instance == null) {
            instance = new SessionUtils();
        }
        return instance;
    }

    public void setUtilisateur(Utilisateur utilisateur) {
        this.utilisateurCourant = utilisateur;
    }

    public Utilisateur getUtilisateur() {
        return utilisateurCourant;
    }

    public void deconnexion() {
        this.utilisateurCourant = null;
    }

    public boolean estConnecte() {
        return utilisateurCourant != null;
    }

    /** Tests uniquement. NE PAS UTILISER EN PRODUCTION. */
    public static synchronized void reinitialiserPourTests() {
        if (instance != null) {
            instance.utilisateurCourant = null;
        }
    }
}
