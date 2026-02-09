package com.pharmacie.controller.service;

import com.pharmacie.model.Pharmacien;
import com.pharmacie.model.Preparateur;
import com.pharmacie.model.dao.BaseDaoTest;
import com.pharmacie.util.SessionManager;
import org.mindrot.jbcrypt.BCrypt;

/**
 * Classe de base pour les tests de services.
 * Étend BaseDaoTest pour la configuration de la base de données
 * et ajoute la gestion du SessionManager.
 */
public abstract class BaseServiceTest extends BaseDaoTest {

    @Override
    public void setUp() throws Exception {
        super.setUp();
        // Réinitialiser la session avant chaque test
        SessionManager.reinitialiserPourTests();
    }

    @Override
    public void tearDown() throws Exception {
        // Nettoyer la session après chaque test
        SessionManager.reinitialiserPourTests();
        super.tearDown();
    }

    /**
     * Connecte un pharmacien pour les tests nécessitant des droits admin.
     */
    protected Pharmacien connecterPharmacien() {
        Pharmacien pharmacien = new Pharmacien();
        pharmacien.setId(1);
        pharmacien.setLogin("admin");
        pharmacien.setPasswordHash(BCrypt.hashpw("admin123", BCrypt.gensalt()));
        pharmacien.setNom("Dupont");
        pharmacien.setPrenom("Jean");
        SessionManager.obtenirInstance().setUtilisateur(pharmacien);
        return pharmacien;
    }

    /**
     * Connecte un préparateur pour les tests avec droits limités.
     */
    protected Preparateur connecterPreparateur() {
        Preparateur preparateur = new Preparateur();
        preparateur.setId(2);
        preparateur.setLogin("prep");
        preparateur.setPasswordHash(BCrypt.hashpw("prep123", BCrypt.gensalt()));
        preparateur.setNom("Martin");
        preparateur.setPrenom("Marie");
        SessionManager.obtenirInstance().setUtilisateur(preparateur);
        return preparateur;
    }

    /**
     * Déconnecte l'utilisateur courant.
     */
    protected void deconnecter() {
        SessionManager.obtenirInstance().deconnexion();
    }
}
