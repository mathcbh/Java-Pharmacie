package com.pharmacie.model.dao;

import com.pharmacie.model.Fournisseur;
import org.junit.Test;

import java.sql.SQLException;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Tests unitaires pour FournisseurDao.
 */
public class FournisseurDaoTest extends BaseDaoTest {

    private FournisseurDao dao;

    @Override
    public void setUp() throws Exception {
        super.setUp();
        dao = new FournisseurDao();
    }

    // ==================== Tests CREATE ====================

    @Test
    public void testCreate_Success() throws SQLException {
        Fournisseur fournisseur = creerFournisseur("PharmaCorp", "01 23 45 67 89", "123 Rue de la Santé");

        boolean resultat = dao.create(fournisseur);

        assertTrue("Le create doit retourner true", resultat);
        assertNotNull("L'ID doit être généré", fournisseur.getId());
        assertTrue("L'ID doit être positif", fournisseur.getId() > 0);
    }

    @Test
    public void testCreate_PlusieursInsertions() throws SQLException {
        Fournisseur f1 = creerFournisseur("PharmaCorp", "01 23 45 67 89", "Paris");
        Fournisseur f2 = creerFournisseur("MediSupply", "02 34 56 78 90", "Lyon");

        dao.create(f1);
        dao.create(f2);

        List<Fournisseur> tous = dao.findAll();
        assertEquals("Doit avoir 2 fournisseurs", 2, tous.size());
    }

    // ==================== Tests READ ====================

    @Test
    public void testFindById_Existe() throws SQLException {
        Fournisseur original = creerFournisseur("PharmaCorp", "01 23 45 67 89", "123 Rue de la Santé");
        dao.create(original);

        Fournisseur trouve = dao.findById(original.getId());

        assertNotNull("Le fournisseur doit être trouvé", trouve);
        assertEquals("PharmaCorp", trouve.getNom());
        assertEquals("01 23 45 67 89", trouve.getContact());
        assertEquals("123 Rue de la Santé", trouve.getAdresse());
    }

    @Test
    public void testFindById_NExistePas() throws SQLException {
        Fournisseur trouve = dao.findById(999);

        assertNull("Doit retourner null si non trouvé", trouve);
    }

    @Test
    public void testFindAll_ListeVide() throws SQLException {
        List<Fournisseur> tous = dao.findAll();

        assertNotNull(tous);
        assertTrue("La liste doit être vide", tous.isEmpty());
    }

    @Test
    public void testFindAll_TrieParNom() throws SQLException {
        dao.create(creerFournisseur("Zenith Pharma", "contact1", "adresse1"));
        dao.create(creerFournisseur("Alpha Lab", "contact2", "adresse2"));
        dao.create(creerFournisseur("MediSupply", "contact3", "adresse3"));

        List<Fournisseur> tous = dao.findAll();

        assertEquals("Alpha Lab", tous.get(0).getNom());
        assertEquals("MediSupply", tous.get(1).getNom());
        assertEquals("Zenith Pharma", tous.get(2).getNom());
    }

    // ==================== Tests UPDATE ====================

    @Test
    public void testUpdate_Success() throws SQLException {
        Fournisseur fournisseur = creerFournisseur("PharmaCorp", "01 23 45 67 89", "Paris");
        dao.create(fournisseur);

        fournisseur.setNom("PharmaCorp International");
        fournisseur.setContact("09 87 65 43 21");
        boolean resultat = dao.update(fournisseur);

        assertTrue("Le update doit retourner true", resultat);

        Fournisseur mis_a_jour = dao.findById(fournisseur.getId());
        assertEquals("PharmaCorp International", mis_a_jour.getNom());
        assertEquals("09 87 65 43 21", mis_a_jour.getContact());
    }

    @Test
    public void testUpdate_IdInexistant() throws SQLException {
        Fournisseur fournisseur = creerFournisseur("Test", "Test", "Test");
        fournisseur.setId(999);

        boolean resultat = dao.update(fournisseur);

        assertFalse("Le update doit retourner false si ID n'existe pas", resultat);
    }

    // ==================== Tests DELETE ====================

    @Test
    public void testDelete_Success() throws SQLException {
        Fournisseur fournisseur = creerFournisseur("PharmaCorp", "01 23 45 67 89", "Paris");
        dao.create(fournisseur);
        Integer id = fournisseur.getId();

        boolean resultat = dao.delete(id);

        assertTrue("Le delete doit retourner true", resultat);
        assertNull("Le fournisseur ne doit plus exister", dao.findById(id));
    }

    @Test
    public void testDelete_IdInexistant() throws SQLException {
        boolean resultat = dao.delete(999);

        assertFalse("Le delete doit retourner false si ID n'existe pas", resultat);
    }

    // ==================== Tests hasRelatedRecords ====================

    @Test
    public void testHasRelatedRecords_SansLiens() throws SQLException {
        Fournisseur fournisseur = creerFournisseur("PharmaCorp", "01 23 45 67 89", "Paris");
        dao.create(fournisseur);

        String liens = dao.hasRelatedRecords(fournisseur.getId());

        assertNull("Doit retourner null si pas de liens", liens);
    }

    // ==================== Méthode utilitaire ====================

    private Fournisseur creerFournisseur(String nom, String contact, String adresse) {
        Fournisseur f = new Fournisseur();
        f.setNom(nom);
        f.setContact(contact);
        f.setAdresse(adresse);
        return f;
    }
}
