package com.pharmacie.controller.service;

import com.pharmacie.exception.AuthentificationException;
import com.pharmacie.model.Pharmacien;
import com.pharmacie.model.Utilisateur;
import com.pharmacie.model.dao.UtilisateurDao;
import com.pharmacie.util.SessionManager;
import org.junit.Test;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.SQLException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Tests unitaires pour AuthentificationService.
 */
public class AuthentificationServiceTest extends BaseServiceTest {

    private AuthentificationService service;
    private UtilisateurDao utilisateurDao;

    @Override
    public void setUp() throws Exception {
        super.setUp();
        service = new AuthentificationService();
        utilisateurDao = new UtilisateurDao();
    }

    // ==================== Tests connexion ====================

    @Test
    public void testConnexion_Success() throws SQLException, AuthentificationException {
        // Créer un utilisateur en base
        Pharmacien pharmacien = creerUtilisateurEnBase("admin", "admin123", "Dupont", "Jean");

        Utilisateur connecte = service.connexion("admin", "admin123");

        assertNotNull("L'utilisateur connecté ne doit pas être null", connecte);
        assertEquals("admin", connecte.getLogin());
        assertEquals("Dupont", connecte.getNom());
        assertTrue(service.estConnecte());
    }

    @Test(expected = AuthentificationException.class)
    public void testConnexion_LoginInexistant() throws AuthentificationException {
        service.connexion("inconnu", "password");
    }

    @Test(expected = AuthentificationException.class)
    public void testConnexion_MotDePasseIncorrect() throws SQLException, AuthentificationException {
        creerUtilisateurEnBase("admin", "admin123", "Dupont", "Jean");

        service.connexion("admin", "mauvais_mot_de_passe");
    }

    @Test(expected = AuthentificationException.class)
    public void testConnexion_LoginNull() throws AuthentificationException {
        service.connexion(null, "password");
    }

    @Test(expected = AuthentificationException.class)
    public void testConnexion_LoginVide() throws AuthentificationException {
        service.connexion("", "password");
    }

    @Test(expected = AuthentificationException.class)
    public void testConnexion_MotDePasseNull() throws AuthentificationException {
        service.connexion("admin", null);
    }

    @Test(expected = AuthentificationException.class)
    public void testConnexion_MotDePasseVide() throws AuthentificationException {
        service.connexion("admin", "");
    }

    // ==================== Tests déconnexion ====================

    @Test
    public void testDeconnexion() throws SQLException, AuthentificationException {
        creerUtilisateurEnBase("admin", "admin123", "Dupont", "Jean");
        service.connexion("admin", "admin123");

        assertTrue("Doit être connecté avant déconnexion", service.estConnecte());

        service.deconnexion();

        assertFalse("Ne doit plus être connecté après déconnexion", service.estConnecte());
        assertNull(service.getUtilisateurCourant());
    }

    // ==================== Tests état connexion ====================

    @Test
    public void testEstConnecte_NonConnecte() {
        assertFalse("Ne doit pas être connecté initialement", service.estConnecte());
    }

    @Test
    public void testGetUtilisateurCourant_NonConnecte() {
        assertNull("Doit retourner null si non connecté", service.getUtilisateurCourant());
    }

    @Test
    public void testGetUtilisateurCourant_Connecte() throws SQLException, AuthentificationException {
        creerUtilisateurEnBase("admin", "admin123", "Dupont", "Jean");
        service.connexion("admin", "admin123");

        Utilisateur courant = service.getUtilisateurCourant();

        assertNotNull(courant);
        assertEquals("admin", courant.getLogin());
    }

    // ==================== Méthode utilitaire ====================

    private Pharmacien creerUtilisateurEnBase(String login, String password, String nom, String prenom) throws SQLException {
        Pharmacien p = new Pharmacien();
        p.setLogin(login);
        p.setPasswordHash(BCrypt.hashpw(password, BCrypt.gensalt()));
        p.setNom(nom);
        p.setPrenom(prenom);
        utilisateurDao.create(p);
        return p;
    }
}
