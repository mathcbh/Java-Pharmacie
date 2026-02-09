package com.pharmacie.model.dao;

import com.pharmacie.model.Medicament;
import org.junit.Test;

import java.sql.SQLException;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Tests unitaires pour MedicamentDao.
 */
public class MedicamentDaoTest extends BaseDaoTest {

    private MedicamentDao dao;

    @Override
    public void setUp() throws Exception {
        super.setUp();
        dao = new MedicamentDao();
    }

    // ==================== Tests CREATE ====================

    @Test
    public void testCreate_Success() throws SQLException {
        Medicament medicament = creerMedicamentTest("Doliprane", "Paracétamol", "Comprimé", "1000mg", 3.50, false);

        boolean resultat = dao.creer(medicament);

        assertTrue("Le create doit retourner true", resultat);
        assertNotNull("L'ID doit être généré", medicament.getId());
        assertTrue("L'ID doit être positif", medicament.getId() > 0);
    }

    @Test
    public void testCreate_AvecOrdonnance() throws SQLException {
        Medicament medicament = creerMedicamentTest("Amoxicilline", "Amoxicilline", "Gélule", "500mg", 8.50, true);

        boolean resultat = dao.creer(medicament);

        assertTrue(resultat);
        Medicament trouve = dao.trouverParId(medicament.getId());
        assertTrue("Le médicament doit nécessiter une ordonnance", trouve.isNecessiteOrdonnance());
    }

    @Test
    public void testCreate_PlusieursInsertions() throws SQLException {
        Medicament m1 = creerMedicamentTest("Doliprane", "Paracétamol", "Comprimé", "1000mg", 3.50, false);
        Medicament m2 = creerMedicamentTest("Ibuprofène", "Ibuprofène", "Comprimé", "400mg", 4.20, false);
        Medicament m3 = creerMedicamentTest("Aspirine", "Acide acétylsalicylique", "Comprimé", "500mg", 2.80, false);

        dao.creer(m1);
        dao.creer(m2);
        dao.creer(m3);

        List<Medicament> tous = dao.listerTous();
        assertEquals("Doit avoir 3 médicaments", 3, tous.size());
    }

    // ==================== Tests READ ====================

    @Test
    public void testFindById_Existe() throws SQLException {
        Medicament original = creerMedicamentTest("Doliprane", "Paracétamol", "Comprimé", "1000mg", 3.50, false);
        dao.creer(original);

        Medicament trouve = dao.trouverParId(original.getId());

        assertNotNull("Le médicament doit être trouvé", trouve);
        assertEquals("Doliprane", trouve.getNomCommercial());
        assertEquals("Paracétamol", trouve.getPrincipeActif());
        assertEquals("Comprimé", trouve.getFormeGalenique());
        assertEquals("1000mg", trouve.getDosage());
        assertEquals(3.50, trouve.getPrixPublic(), 0.001);
        assertFalse(trouve.isNecessiteOrdonnance());
    }

    @Test
    public void testFindById_NExistePas() throws SQLException {
        Medicament trouve = dao.trouverParId(999);

        assertNull("Doit retourner null si non trouvé", trouve);
    }

    @Test
    public void testFindAll_ListeVide() throws SQLException {
        List<Medicament> tous = dao.listerTous();

        assertNotNull(tous);
        assertTrue("La liste doit être vide", tous.isEmpty());
    }

    @Test
    public void testFindAll_AvecDonnees() throws SQLException {
        dao.creer(creerMedicamentTest("Doliprane", "Paracétamol", "Comprimé", "1000mg", 3.50, false));
        dao.creer(creerMedicamentTest("Ibuprofène", "Ibuprofène", "Comprimé", "400mg", 4.20, false));

        List<Medicament> tous = dao.listerTous();

        assertEquals(2, tous.size());
    }

    @Test
    public void testFindAll_TrieParNom() throws SQLException {
        dao.creer(creerMedicamentTest("Zoloft", "Sertraline", "Comprimé", "50mg", 12.00, true));
        dao.creer(creerMedicamentTest("Aspirine", "Acide acétylsalicylique", "Comprimé", "500mg", 2.80, false));
        dao.creer(creerMedicamentTest("Doliprane", "Paracétamol", "Comprimé", "1000mg", 3.50, false));

        List<Medicament> tous = dao.listerTous();

        assertEquals("Aspirine", tous.get(0).getNomCommercial());
        assertEquals("Doliprane", tous.get(1).getNomCommercial());
        assertEquals("Zoloft", tous.get(2).getNomCommercial());
    }

    // ==================== Tests UPDATE ====================

    @Test
    public void testUpdate_Success() throws SQLException {
        Medicament medicament = creerMedicamentTest("Doliprane", "Paracétamol", "Comprimé", "1000mg", 3.50, false);
        dao.creer(medicament);

        medicament.setNomCommercial("Doliprane Forte");
        medicament.setPrixPublic(4.50);
        boolean resultat = dao.modifier(medicament);

        assertTrue("Le update doit retourner true", resultat);

        Medicament mis_a_jour = dao.trouverParId(medicament.getId());
        assertEquals("Doliprane Forte", mis_a_jour.getNomCommercial());
        assertEquals(4.50, mis_a_jour.getPrixPublic(), 0.001);
    }

    @Test
    public void testUpdate_ChangerOrdonnance() throws SQLException {
        Medicament medicament = creerMedicamentTest("TestMed", "TestActif", "Comprimé", "100mg", 5.00, false);
        dao.creer(medicament);

        medicament.setNecessiteOrdonnance(true);
        dao.modifier(medicament);

        Medicament mis_a_jour = dao.trouverParId(medicament.getId());
        assertTrue("Doit maintenant nécessiter une ordonnance", mis_a_jour.isNecessiteOrdonnance());
    }

    @Test
    public void testUpdate_IdInexistant() throws SQLException {
        Medicament medicament = creerMedicamentTest("Test", "Test", "Test", "Test", 1.0, false);
        medicament.setId(999);

        boolean resultat = dao.modifier(medicament);

        assertFalse("Le update doit retourner false si ID n'existe pas", resultat);
    }

    // ==================== Tests DELETE ====================

    @Test
    public void testDelete_Success() throws SQLException {
        Medicament medicament = creerMedicamentTest("Doliprane", "Paracétamol", "Comprimé", "1000mg", 3.50, false);
        dao.creer(medicament);
        Integer id = medicament.getId();

        boolean resultat = dao.supprimer(id);

        assertTrue("Le delete doit retourner true", resultat);
        assertNull("Le médicament ne doit plus exister", dao.trouverParId(id));
    }

    @Test
    public void testDelete_IdInexistant() throws SQLException {
        boolean resultat = dao.supprimer(999);

        assertFalse("Le delete doit retourner false si ID n'existe pas", resultat);
    }

    @Test
    public void testDelete_VerifierAutresMedicaments() throws SQLException {
        Medicament m1 = creerMedicamentTest("Doliprane", "Paracétamol", "Comprimé", "1000mg", 3.50, false);
        Medicament m2 = creerMedicamentTest("Ibuprofène", "Ibuprofène", "Comprimé", "400mg", 4.20, false);
        dao.creer(m1);
        dao.creer(m2);

        dao.supprimer(m1.getId());

        List<Medicament> restants = dao.listerTous();
        assertEquals("Il doit rester 1 médicament", 1, restants.size());
        assertEquals("Ibuprofène", restants.get(0).getNomCommercial());
    }

    // ==================== Tests hasRelatedRecords ====================

    @Test
    public void testHasRelatedRecords_SansLiens() throws SQLException {
        Medicament medicament = creerMedicamentTest("Doliprane", "Paracétamol", "Comprimé", "1000mg", 3.50, false);
        dao.creer(medicament);

        String liens = dao.aEnregistrementsLies(medicament.getId());

        assertNull("Doit retourner null si pas de liens", liens);
    }

    // ==================== Méthode utilitaire ====================

    private Medicament creerMedicamentTest(String nom, String principeActif, String forme,
                                           String dosage, double prix, boolean ordonnance) {
        Medicament m = new Medicament();
        m.setNomCommercial(nom);
        m.setPrincipeActif(principeActif);
        m.setFormeGalenique(forme);
        m.setDosage(dosage);
        m.setPrixPublic(prix);
        m.setNecessiteOrdonnance(ordonnance);
        return m;
    }
}
