package com.pharmacie.model.dao;

import com.pharmacie.model.Commande;
import com.pharmacie.model.Fournisseur;
import com.pharmacie.model.StatutCommande;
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
 * Tests unitaires pour CommandeDao.
 */
public class CommandeDaoTest extends BaseDaoTest {

    private CommandeDao commandeDao;
    private FournisseurDao fournisseurDao;

    @Override
    public void setUp() throws Exception {
        super.setUp();
        commandeDao = new CommandeDao();
        fournisseurDao = new FournisseurDao();
    }

    // ==================== Tests CREATE ====================

    @Test
    public void testCreate_Success() throws SQLException {
        Fournisseur fournisseur = creerFournisseurEnBase("PharmaCorp", "contact", "adresse");
        Commande commande = creerCommande(fournisseur, StatutCommande.EN_COURS.name());

        boolean resultat = commandeDao.creer(commande);

        assertTrue("Le create doit retourner true", resultat);
        assertNotNull("L'ID doit être généré", commande.getId());
    }

    @Test
    public void testCreate_AvecDateReception() throws SQLException {
        Fournisseur fournisseur = creerFournisseurEnBase("PharmaCorp", "contact", "adresse");
        Commande commande = creerCommande(fournisseur, StatutCommande.RECUE.name());
        commande.setDateReception(new Date());

        boolean resultat = commandeDao.creer(commande);

        assertTrue(resultat);
        Commande trouve = commandeDao.trouverParId(commande.getId());
        assertNotNull("La date de réception doit être enregistrée", trouve.getDateReception());
    }

    // ==================== Tests READ ====================

    @Test
    public void testFindById_Existe() throws SQLException {
        Fournisseur fournisseur = creerFournisseurEnBase("PharmaCorp", "01 23 45 67 89", "Paris");
        Commande original = creerCommande(fournisseur, StatutCommande.EN_COURS.name());
        commandeDao.creer(original);

        Commande trouve = commandeDao.trouverParId(original.getId());

        assertNotNull("La commande doit être trouvée", trouve);
        assertEquals(StatutCommande.EN_COURS.name(), trouve.getStatut());
        assertNotNull(trouve.getFournisseur());
        assertEquals("PharmaCorp", trouve.getFournisseur().getNom());
    }

    @Test
    public void testFindById_NExistePas() throws SQLException {
        Commande trouve = commandeDao.trouverParId(999);

        assertNull("Doit retourner null si non trouvé", trouve);
    }

    @Test
    public void testFindAll_ListeVide() throws SQLException {
        List<Commande> toutes = commandeDao.listerTous();

        assertNotNull(toutes);
        assertTrue("La liste doit être vide", toutes.isEmpty());
    }

    @Test
    public void testFindAll_AvecDonnees() throws SQLException {
        Fournisseur f1 = creerFournisseurEnBase("Fournisseur1", "contact1", "adresse1");
        Fournisseur f2 = creerFournisseurEnBase("Fournisseur2", "contact2", "adresse2");
        commandeDao.creer(creerCommande(f1, StatutCommande.EN_COURS.name()));
        commandeDao.creer(creerCommande(f2, StatutCommande.RECUE.name()));

        List<Commande> toutes = commandeDao.listerTous();

        assertEquals(2, toutes.size());
    }

    // ==================== Tests UPDATE ====================

    @Test
    public void testUpdate_ChangerStatut() throws SQLException {
        Fournisseur fournisseur = creerFournisseurEnBase("PharmaCorp", "contact", "adresse");
        Commande commande = creerCommande(fournisseur, StatutCommande.EN_COURS.name());
        commandeDao.creer(commande);

        commande.setStatut(StatutCommande.RECUE.name());
        commande.setDateReception(new Date());
        boolean resultat = commandeDao.modifier(commande);

        assertTrue("Le update doit retourner true", resultat);

        Commande mis_a_jour = commandeDao.trouverParId(commande.getId());
        assertEquals(StatutCommande.RECUE.name(), mis_a_jour.getStatut());
        assertNotNull(mis_a_jour.getDateReception());
    }

    @Test
    public void testUpdate_Annuler() throws SQLException {
        Fournisseur fournisseur = creerFournisseurEnBase("PharmaCorp", "contact", "adresse");
        Commande commande = creerCommande(fournisseur, StatutCommande.EN_COURS.name());
        commandeDao.creer(commande);

        commande.setStatut(StatutCommande.ANNULEE.name());
        boolean resultat = commandeDao.modifier(commande);

        assertTrue(resultat);

        Commande mis_a_jour = commandeDao.trouverParId(commande.getId());
        assertEquals(StatutCommande.ANNULEE.name(), mis_a_jour.getStatut());
    }

    @Test
    public void testUpdate_IdInexistant() throws SQLException {
        Fournisseur fournisseur = creerFournisseurEnBase("PharmaCorp", "contact", "adresse");
        Commande commande = creerCommande(fournisseur, StatutCommande.EN_COURS.name());
        commande.setId(999);

        boolean resultat = commandeDao.modifier(commande);

        assertFalse("Le update doit retourner false si ID n'existe pas", resultat);
    }

    // ==================== Tests DELETE ====================

    @Test
    public void testDelete_Success() throws SQLException {
        Fournisseur fournisseur = creerFournisseurEnBase("PharmaCorp", "contact", "adresse");
        Commande commande = creerCommande(fournisseur, StatutCommande.EN_COURS.name());
        commandeDao.creer(commande);
        Integer id = commande.getId();

        boolean resultat = commandeDao.supprimer(id);

        assertTrue("Le delete doit retourner true", resultat);
        assertNull("La commande ne doit plus exister", commandeDao.trouverParId(id));
    }

    @Test
    public void testDelete_IdInexistant() throws SQLException {
        boolean resultat = commandeDao.supprimer(999);

        assertFalse("Le delete doit retourner false si ID n'existe pas", resultat);
    }

    // ==================== Méthodes utilitaires ====================

    private Fournisseur creerFournisseurEnBase(String nom, String contact, String adresse) throws SQLException {
        Fournisseur f = new Fournisseur();
        f.setNom(nom);
        f.setContact(contact);
        f.setAdresse(adresse);
        fournisseurDao.creer(f);
        return f;
    }

    private Commande creerCommande(Fournisseur fournisseur, String statut) {
        Commande c = new Commande();
        c.setFournisseur(fournisseur);
        c.setDateCommande(new Date());
        c.setStatut(statut);
        return c;
    }
}
