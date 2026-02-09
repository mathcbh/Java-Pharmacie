package com.pharmacie.controller.service;

import com.pharmacie.exception.DroitsInsuffisantsException;
import com.pharmacie.model.Pharmacien;
import com.pharmacie.model.Preparateur;
import com.pharmacie.model.Utilisateur;
import com.pharmacie.model.dao.UtilisateurDao;
import org.junit.Test;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.SQLException;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Tests unitaires pour UtilisateurService.
 */
public class UtilisateurServiceTest extends BaseServiceTest {

    private UtilisateurService service;
    private UtilisateurDao utilisateurDao;

    @Override
    public void setUp() throws Exception {
        super.setUp();
        service = new UtilisateurService();
        utilisateurDao = new UtilisateurDao();
    }

    // ==================== Tests créer utilisateur ====================

    @Test
    public void testCreerUtilisateur_Pharmacien() throws SQLException, DroitsInsuffisantsException {
        connecterPharmacien();
        Preparateur preparateur = creerPreparateur("martin", "Martin", "Marie");

        boolean resultat = service.creerUtilisateur(preparateur);

        assertTrue("Le pharmacien doit pouvoir créer un utilisateur", resultat);
        assertNotNull(preparateur.getId());
    }

    @Test(expected = DroitsInsuffisantsException.class)
    public void testCreerUtilisateur_Preparateur() throws SQLException, DroitsInsuffisantsException {
        connecterPreparateur();
        Preparateur autre = creerPreparateur("autre", "Autre", "Personne");

        service.creerUtilisateur(autre);
    }

    @Test(expected = DroitsInsuffisantsException.class)
    public void testCreerUtilisateur_NonConnecte() throws SQLException, DroitsInsuffisantsException {
        Preparateur preparateur = creerPreparateur("martin", "Martin", "Marie");

        service.creerUtilisateur(preparateur);
    }

    // ==================== Tests modifier utilisateur ====================

    @Test
    public void testModifierUtilisateur_Pharmacien() throws SQLException, DroitsInsuffisantsException {
        connecterPharmacien();
        Preparateur preparateur = creerPreparateur("martin", "Martin", "Marie");
        utilisateurDao.creer(preparateur);

        preparateur.setNom("Dupont");
        preparateur.setPrenom("Sophie");
        boolean resultat = service.modifierUtilisateur(preparateur);

        assertTrue(resultat);
        Utilisateur mis_a_jour = utilisateurDao.trouverParId(preparateur.getId());
        assertEquals("Dupont", mis_a_jour.getNom());
        assertEquals("Sophie", mis_a_jour.getPrenom());
    }

    @Test(expected = DroitsInsuffisantsException.class)
    public void testModifierUtilisateur_Preparateur() throws SQLException, DroitsInsuffisantsException {
        connecterPharmacien();
        Preparateur preparateur = creerPreparateur("martin", "Martin", "Marie");
        utilisateurDao.creer(preparateur);

        deconnecter();
        connecterPreparateur();
        service.modifierUtilisateur(preparateur);
    }

    // ==================== Tests supprimer utilisateur ====================

    @Test
    public void testSupprimerUtilisateur_AutreUtilisateur() throws SQLException, DroitsInsuffisantsException {
        Pharmacien pharmacien = connecterPharmacien();
        // Persister le pharmacien pour qu'il prenne l'ID 1 en base
        utilisateurDao.creer(pharmacien);
        Preparateur preparateur = creerPreparateur("martin", "Martin", "Marie");
        utilisateurDao.creer(preparateur);

        boolean resultat = service.supprimerUtilisateur(preparateur.getId());

        assertTrue(resultat);
        assertNull(utilisateurDao.trouverParId(preparateur.getId()));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSupprimerUtilisateur_SonPropreCompte() throws SQLException, DroitsInsuffisantsException {
        Pharmacien pharmacien = connecterPharmacien();
        // Persister le pharmacien en base pour que l'ID soit cohérent
        utilisateurDao.creer(pharmacien);

        service.supprimerUtilisateur(pharmacien.getId());
    }

    @Test(expected = DroitsInsuffisantsException.class)
    public void testSupprimerUtilisateur_Preparateur() throws SQLException, DroitsInsuffisantsException {
        connecterPharmacien();
        Preparateur preparateur = creerPreparateur("martin", "Martin", "Marie");
        utilisateurDao.creer(preparateur);

        deconnecter();
        connecterPreparateur();
        service.supprimerUtilisateur(preparateur.getId());
    }

    // ==================== Tests réinitialiser mot de passe ====================

    @Test
    public void testReinitialiserMotDePasse_Pharmacien() throws SQLException, DroitsInsuffisantsException {
        connecterPharmacien();
        Preparateur preparateur = creerPreparateur("martin", "Martin", "Marie");
        utilisateurDao.creer(preparateur);

        boolean resultat = service.reinitialiserMotDePasse(preparateur.getId(), "nouveauMdp123");

        assertTrue(resultat);
        Utilisateur mis_a_jour = utilisateurDao.trouverParId(preparateur.getId());
        assertTrue("Le nouveau mot de passe doit être vérifié par BCrypt",
                BCrypt.checkpw("nouveauMdp123", mis_a_jour.getPasswordHash()));
    }

    @Test(expected = DroitsInsuffisantsException.class)
    public void testReinitialiserMotDePasse_Preparateur() throws SQLException, DroitsInsuffisantsException {
        connecterPharmacien();
        Preparateur preparateur = creerPreparateur("martin", "Martin", "Marie");
        utilisateurDao.creer(preparateur);

        deconnecter();
        connecterPreparateur();
        service.reinitialiserMotDePasse(preparateur.getId(), "nouveauMdp123");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testReinitialiserMotDePasse_UtilisateurInexistant() throws SQLException, DroitsInsuffisantsException {
        connecterPharmacien();

        service.reinitialiserMotDePasse(999, "nouveauMdp123");
    }

    // ==================== Tests lister utilisateurs ====================

    @Test
    public void testListerUtilisateurs() throws SQLException {
        utilisateurDao.creer(creerPreparateur("martin", "Martin", "Marie"));
        utilisateurDao.creer(creerPreparateur("dupont", "Dupont", "Jean"));

        List<Utilisateur> liste = service.listerUtilisateurs();

        assertEquals(2, liste.size());
    }

    @Test
    public void testListerUtilisateurs_ListeVide() throws SQLException {
        List<Utilisateur> liste = service.listerUtilisateurs();

        assertNotNull(liste);
        assertTrue(liste.isEmpty());
    }

    // ==================== Tests trouver par ID ====================

    @Test
    public void testTrouverUtilisateurParId() throws SQLException {
        Preparateur preparateur = creerPreparateur("martin", "Martin", "Marie");
        utilisateurDao.creer(preparateur);

        Utilisateur trouve = service.trouverUtilisateurParId(preparateur.getId());

        assertNotNull(trouve);
        assertEquals("martin", trouve.getLogin());
        assertEquals("Martin", trouve.getNom());
    }

    @Test
    public void testTrouverUtilisateurParId_Inexistant() throws SQLException {
        Utilisateur trouve = service.trouverUtilisateurParId(999);

        assertNull(trouve);
    }

    // ==================== Méthodes utilitaires ====================

    private Preparateur creerPreparateur(String login, String nom, String prenom) {
        Preparateur p = new Preparateur();
        p.setLogin(login);
        p.setPasswordHash(BCrypt.hashpw("motdepasse", BCrypt.gensalt()));
        p.setNom(nom);
        p.setPrenom(prenom);
        return p;
    }
}
