package com.pharmacie.model.dao;

import com.pharmacie.model.Pharmacien;
import com.pharmacie.model.Preparateur;
import com.pharmacie.model.Utilisateur;
import org.junit.Test;

import java.sql.SQLException;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Tests unitaires pour UtilisateurDao.
 */
public class UtilisateurDaoTest extends BaseDaoTest {

    private UtilisateurDao dao;

    @Override
    public void setUp() throws Exception {
        super.setUp();
        dao = new UtilisateurDao();
    }

    // ==================== Tests CREATE ====================

    @Test
    public void testCreate_Pharmacien() throws SQLException {
        Pharmacien pharmacien = creerPharmacien("admin", "hash123", "Dupont", "Jean");

        boolean resultat = dao.create(pharmacien);

        assertTrue("Le create doit retourner true", resultat);
        assertNotNull("L'ID doit être généré", pharmacien.getId());
    }

    @Test
    public void testCreate_Preparateur() throws SQLException {
        Preparateur preparateur = creerPreparateur("prep1", "hash456", "Martin", "Marie");

        boolean resultat = dao.create(preparateur);

        assertTrue("Le create doit retourner true", resultat);
        assertNotNull("L'ID doit être généré", preparateur.getId());
    }

    @Test
    public void testCreate_LoginUnique() throws SQLException {
        Pharmacien p1 = creerPharmacien("admin", "hash1", "Dupont", "Jean");
        dao.create(p1);

        Pharmacien p2 = creerPharmacien("admin", "hash2", "Autre", "Nom");

        try {
            dao.create(p2);
            assertTrue("Doit lever une exception pour login dupliqué", false);
        } catch (SQLException e) {
            // Exception attendue
            assertTrue(true);
        }
    }

    // ==================== Tests READ ====================

    @Test
    public void testFindById_Pharmacien() throws SQLException {
        Pharmacien original = creerPharmacien("admin", "hash123", "Dupont", "Jean");
        dao.create(original);

        Utilisateur trouve = dao.findById(original.getId());

        assertNotNull("L'utilisateur doit être trouvé", trouve);
        assertTrue("Doit être un Pharmacien", trouve instanceof Pharmacien);
        assertEquals("admin", trouve.getLogin());
        assertEquals("Dupont", trouve.getNom());
        assertEquals("PHARMACIEN", trouve.getRole());
    }

    @Test
    public void testFindById_Preparateur() throws SQLException {
        Preparateur original = creerPreparateur("prep1", "hash456", "Martin", "Marie");
        dao.create(original);

        Utilisateur trouve = dao.findById(original.getId());

        assertNotNull("L'utilisateur doit être trouvé", trouve);
        assertTrue("Doit être un Preparateur", trouve instanceof Preparateur);
        assertEquals("PREPARATEUR", trouve.getRole());
    }

    @Test
    public void testFindById_NExistePas() throws SQLException {
        Utilisateur trouve = dao.findById(999);

        assertNull("Doit retourner null si non trouvé", trouve);
    }

    @Test
    public void testFindByLogin_Existe() throws SQLException {
        Pharmacien original = creerPharmacien("admin", "hash123", "Dupont", "Jean");
        dao.create(original);

        Utilisateur trouve = dao.findByLogin("admin");

        assertNotNull("L'utilisateur doit être trouvé par login", trouve);
        assertEquals("Dupont", trouve.getNom());
    }

    @Test
    public void testFindByLogin_NExistePas() throws SQLException {
        Utilisateur trouve = dao.findByLogin("inconnu");

        assertNull("Doit retourner null si login non trouvé", trouve);
    }

    @Test
    public void testFindAll_ListeVide() throws SQLException {
        List<Utilisateur> tous = dao.findAll();

        assertNotNull(tous);
        assertTrue("La liste doit être vide", tous.isEmpty());
    }

    @Test
    public void testFindAll_TrieParNomPrenom() throws SQLException {
        dao.create(creerPharmacien("login1", "hash1", "Zorro", "Antonio"));
        dao.create(creerPreparateur("login2", "hash2", "Alpha", "Beta"));
        dao.create(creerPharmacien("login3", "hash3", "Alpha", "Adam"));

        List<Utilisateur> tous = dao.findAll();

        assertEquals(3, tous.size());
        assertEquals("Alpha", tous.get(0).getNom());
        assertEquals("Adam", tous.get(0).getPrenom());
        assertEquals("Alpha", tous.get(1).getNom());
        assertEquals("Beta", tous.get(1).getPrenom());
    }

    // ==================== Tests UPDATE ====================

    @Test
    public void testUpdate_Success() throws SQLException {
        Pharmacien pharmacien = creerPharmacien("admin", "hash123", "Dupont", "Jean");
        dao.create(pharmacien);

        pharmacien.setNom("Durand");
        pharmacien.setPasswordHash("newhash");
        boolean resultat = dao.update(pharmacien);

        assertTrue("Le update doit retourner true", resultat);

        Utilisateur mis_a_jour = dao.findById(pharmacien.getId());
        assertEquals("Durand", mis_a_jour.getNom());
        assertEquals("newhash", mis_a_jour.getPasswordHash());
    }

    @Test
    public void testUpdate_IdInexistant() throws SQLException {
        Pharmacien pharmacien = creerPharmacien("test", "test", "Test", "Test");
        pharmacien.setId(999);

        boolean resultat = dao.update(pharmacien);

        assertFalse("Le update doit retourner false si ID n'existe pas", resultat);
    }

    // ==================== Tests DELETE ====================

    @Test
    public void testDelete_Success() throws SQLException {
        Pharmacien pharmacien = creerPharmacien("admin", "hash123", "Dupont", "Jean");
        dao.create(pharmacien);
        Integer id = pharmacien.getId();

        boolean resultat = dao.delete(id);

        assertTrue("Le delete doit retourner true", resultat);
        assertNull("L'utilisateur ne doit plus exister", dao.findById(id));
    }

    @Test
    public void testDelete_IdInexistant() throws SQLException {
        boolean resultat = dao.delete(999);

        assertFalse("Le delete doit retourner false si ID n'existe pas", resultat);
    }

    // ==================== Méthodes utilitaires ====================

    private Pharmacien creerPharmacien(String login, String hash, String nom, String prenom) {
        Pharmacien p = new Pharmacien();
        p.setLogin(login);
        p.setPasswordHash(hash);
        p.setNom(nom);
        p.setPrenom(prenom);
        return p;
    }

    private Preparateur creerPreparateur(String login, String hash, String nom, String prenom) {
        Preparateur p = new Preparateur();
        p.setLogin(login);
        p.setPasswordHash(hash);
        p.setNom(nom);
        p.setPrenom(prenom);
        return p;
    }
}
