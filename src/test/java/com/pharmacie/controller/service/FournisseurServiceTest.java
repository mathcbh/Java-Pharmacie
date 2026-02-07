package com.pharmacie.controller.service;

import com.pharmacie.exception.DroitsInsuffisantsException;
import com.pharmacie.exception.EnregistrementsLiesException;
import com.pharmacie.model.Commande;
import com.pharmacie.model.Fournisseur;
import com.pharmacie.model.StatutCommande;
import com.pharmacie.model.dao.CommandeDao;
import com.pharmacie.model.dao.FournisseurDao;
import org.junit.Test;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Tests unitaires pour FournisseurService.
 */
public class FournisseurServiceTest extends BaseServiceTest {

    private FournisseurService service;
    private FournisseurDao fournisseurDao;
    private CommandeDao commandeDao;

    @Override
    public void setUp() throws Exception {
        super.setUp();
        service = new FournisseurService();
        fournisseurDao = new FournisseurDao();
        commandeDao = new CommandeDao();
    }

    // ==================== Tests créer fournisseur ====================

    @Test
    public void testCreerFournisseur_Pharmacien() throws SQLException, DroitsInsuffisantsException {
        connecterPharmacien();
        Fournisseur fournisseur = creerFournisseur("PharmaCorp", "01 23 45 67 89", "12 rue de la Santé, Paris");

        boolean resultat = service.creerFournisseur(fournisseur);

        assertTrue("Le pharmacien doit pouvoir créer un fournisseur", resultat);
        assertNotNull(fournisseur.getId());
    }

    @Test(expected = DroitsInsuffisantsException.class)
    public void testCreerFournisseur_Preparateur() throws SQLException, DroitsInsuffisantsException {
        connecterPreparateur();
        Fournisseur fournisseur = creerFournisseur("PharmaCorp", "01 23 45 67 89", "12 rue de la Santé, Paris");

        service.creerFournisseur(fournisseur);
    }

    @Test(expected = DroitsInsuffisantsException.class)
    public void testCreerFournisseur_NonConnecte() throws SQLException, DroitsInsuffisantsException {
        Fournisseur fournisseur = creerFournisseur("PharmaCorp", "01 23 45 67 89", "12 rue de la Santé, Paris");

        service.creerFournisseur(fournisseur);
    }

    // ==================== Tests modifier fournisseur ====================

    @Test
    public void testModifierFournisseur_Pharmacien() throws SQLException, DroitsInsuffisantsException {
        connecterPharmacien();
        Fournisseur fournisseur = creerFournisseur("PharmaCorp", "01 23 45 67 89", "12 rue de la Santé, Paris");
        fournisseurDao.create(fournisseur);

        fournisseur.setNom("PharmaCorp International");
        fournisseur.setContact("contact@pharmacorp.fr");
        boolean resultat = service.modifierFournisseur(fournisseur);

        assertTrue(resultat);
        Fournisseur mis_a_jour = fournisseurDao.findById(fournisseur.getId());
        assertEquals("PharmaCorp International", mis_a_jour.getNom());
        assertEquals("contact@pharmacorp.fr", mis_a_jour.getContact());
    }

    @Test(expected = DroitsInsuffisantsException.class)
    public void testModifierFournisseur_Preparateur() throws SQLException, DroitsInsuffisantsException {
        connecterPharmacien();
        Fournisseur fournisseur = creerFournisseur("PharmaCorp", "01 23 45 67 89", "12 rue de la Santé, Paris");
        fournisseurDao.create(fournisseur);

        deconnecter();
        connecterPreparateur();
        service.modifierFournisseur(fournisseur);
    }

    // ==================== Tests supprimer fournisseur ====================

    @Test
    public void testSupprimerFournisseur_SansLiens()
            throws SQLException, DroitsInsuffisantsException, EnregistrementsLiesException {
        connecterPharmacien();
        Fournisseur fournisseur = creerFournisseur("PharmaCorp", "01 23 45 67 89", "12 rue de la Santé, Paris");
        fournisseurDao.create(fournisseur);

        boolean resultat = service.supprimerFournisseur(fournisseur.getId());

        assertTrue(resultat);
        assertNull(fournisseurDao.findById(fournisseur.getId()));
    }

    @Test(expected = EnregistrementsLiesException.class)
    public void testSupprimerFournisseur_AvecCommandes()
            throws SQLException, DroitsInsuffisantsException, EnregistrementsLiesException {
        connecterPharmacien();
        Fournisseur fournisseur = creerFournisseur("PharmaCorp", "01 23 45 67 89", "12 rue de la Santé, Paris");
        fournisseurDao.create(fournisseur);

        // Créer une commande liée
        Commande commande = new Commande();
        commande.setFournisseur(fournisseur);
        commande.setDateCommande(new Date());
        commande.setStatut(StatutCommande.EN_COURS.name());
        commandeDao.create(commande);

        service.supprimerFournisseur(fournisseur.getId());
    }

    @Test(expected = DroitsInsuffisantsException.class)
    public void testSupprimerFournisseur_Preparateur()
            throws SQLException, DroitsInsuffisantsException, EnregistrementsLiesException {
        connecterPharmacien();
        Fournisseur fournisseur = creerFournisseur("PharmaCorp", "01 23 45 67 89", "12 rue de la Santé, Paris");
        fournisseurDao.create(fournisseur);

        deconnecter();
        connecterPreparateur();
        service.supprimerFournisseur(fournisseur.getId());
    }

    // ==================== Tests lister fournisseurs ====================

    @Test
    public void testListerFournisseurs() throws SQLException {
        fournisseurDao.create(creerFournisseur("PharmaCorp", "01 23 45 67 89", "Paris"));
        fournisseurDao.create(creerFournisseur("MediSupply", "02 34 56 78 90", "Lyon"));

        List<Fournisseur> liste = service.listerFournisseurs();

        assertEquals(2, liste.size());
    }

    @Test
    public void testListerFournisseurs_ListeVide() throws SQLException {
        List<Fournisseur> liste = service.listerFournisseurs();

        assertNotNull(liste);
        assertTrue(liste.isEmpty());
    }

    // ==================== Tests trouver par ID ====================

    @Test
    public void testTrouverFournisseurParId() throws SQLException {
        Fournisseur fournisseur = creerFournisseur("PharmaCorp", "01 23 45 67 89", "12 rue de la Santé, Paris");
        fournisseurDao.create(fournisseur);

        Fournisseur trouve = service.trouverFournisseurParId(fournisseur.getId());

        assertNotNull(trouve);
        assertEquals("PharmaCorp", trouve.getNom());
        assertEquals("01 23 45 67 89", trouve.getContact());
        assertEquals("12 rue de la Santé, Paris", trouve.getAdresse());
    }

    @Test
    public void testTrouverFournisseurParId_Inexistant() throws SQLException {
        Fournisseur trouve = service.trouverFournisseurParId(999);

        assertNull(trouve);
    }

    // ==================== Méthodes utilitaires ====================

    private Fournisseur creerFournisseur(String nom, String contact, String adresse) {
        Fournisseur f = new Fournisseur();
        f.setNom(nom);
        f.setContact(contact);
        f.setAdresse(adresse);
        return f;
    }
}
