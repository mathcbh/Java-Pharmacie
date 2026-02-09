package com.pharmacie.model.dao;

import com.pharmacie.model.Vente;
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
 * Tests unitaires pour VenteDao.
 */
public class VenteDaoTest extends BaseDaoTest {

    private VenteDao dao;

    @Override
    public void setUp() throws Exception {
        super.setUp();
        dao = new VenteDao();
    }

    // ==================== Tests CREATE ====================

    @Test
    public void testCreate_Success() throws SQLException {
        Vente vente = creerVente(25.50, false);

        boolean resultat = dao.creer(vente);

        assertTrue("Le create doit retourner true", resultat);
        assertNotNull("L'ID doit être généré", vente.getId());
        assertTrue("L'ID doit être positif", vente.getId() > 0);
    }

    @Test
    public void testCreate_AvecOrdonnance() throws SQLException {
        Vente vente = creerVente(45.00, true);

        boolean resultat = dao.creer(vente);

        assertTrue(resultat);
        Vente trouve = dao.trouverParId(vente.getId());
        assertTrue("La vente doit être sur ordonnance", trouve.isSurOrdonnance());
    }

    @Test
    public void testCreate_PlusieursVentes() throws SQLException {
        dao.creer(creerVente(10.00, false));
        dao.creer(creerVente(20.00, false));
        dao.creer(creerVente(30.00, true));

        List<Vente> toutes = dao.listerTous();
        assertEquals("Doit avoir 3 ventes", 3, toutes.size());
    }

    // ==================== Tests READ ====================

    @Test
    public void testFindById_Existe() throws SQLException {
        Vente original = creerVente(25.50, false);
        dao.creer(original);

        Vente trouve = dao.trouverParId(original.getId());

        assertNotNull("La vente doit être trouvée", trouve);
        assertEquals(25.50, trouve.getMontantTotal(), 0.001);
        assertFalse(trouve.isSurOrdonnance());
        assertNotNull(trouve.getDateHeure());
    }

    @Test
    public void testFindById_NExistePas() throws SQLException {
        Vente trouve = dao.trouverParId(999);

        assertNull("Doit retourner null si non trouvé", trouve);
    }

    @Test
    public void testFindAll_ListeVide() throws SQLException {
        List<Vente> toutes = dao.listerTous();

        assertNotNull(toutes);
        assertTrue("La liste doit être vide", toutes.isEmpty());
    }

    @Test
    public void testFindAll_TrieParDateDecroissante() throws SQLException {
        // Créer des ventes avec un délai pour avoir des dates différentes
        Vente v1 = creerVente(10.00, false);
        dao.creer(v1);

        Vente v2 = creerVente(20.00, false);
        dao.creer(v2);

        Vente v3 = creerVente(30.00, false);
        dao.creer(v3);

        List<Vente> toutes = dao.listerTous();

        assertEquals(3, toutes.size());
        // La plus récente doit être en premier (ordre décroissant)
        assertTrue("Les ventes doivent être triées par date décroissante",
                toutes.get(0).getDateHeure().compareTo(toutes.get(2).getDateHeure()) >= 0);
    }

    // ==================== Tests UPDATE ====================

    @Test
    public void testUpdate_Success() throws SQLException {
        Vente vente = creerVente(25.50, false);
        dao.creer(vente);

        vente.setMontantTotal(35.00);
        vente.setSurOrdonnance(true);
        boolean resultat = dao.modifier(vente);

        assertTrue("Le update doit retourner true", resultat);

        Vente mis_a_jour = dao.trouverParId(vente.getId());
        assertEquals(35.00, mis_a_jour.getMontantTotal(), 0.001);
        assertTrue(mis_a_jour.isSurOrdonnance());
    }

    @Test
    public void testUpdate_IdInexistant() throws SQLException {
        Vente vente = creerVente(10.00, false);
        vente.setId(999);

        boolean resultat = dao.modifier(vente);

        assertFalse("Le update doit retourner false si ID n'existe pas", resultat);
    }

    // ==================== Tests DELETE ====================

    @Test
    public void testDelete_Success() throws SQLException {
        Vente vente = creerVente(25.50, false);
        dao.creer(vente);
        Integer id = vente.getId();

        boolean resultat = dao.supprimer(id);

        assertTrue("Le delete doit retourner true", resultat);
        assertNull("La vente ne doit plus exister", dao.trouverParId(id));
    }

    @Test
    public void testDelete_IdInexistant() throws SQLException {
        boolean resultat = dao.supprimer(999);

        assertFalse("Le delete doit retourner false si ID n'existe pas", resultat);
    }

    // ==================== Méthode utilitaire ====================

    private Vente creerVente(double montant, boolean surOrdonnance) {
        Vente v = new Vente();
        v.setDateHeure(new Date());
        v.setMontantTotal(montant);
        v.setSurOrdonnance(surOrdonnance);
        return v;
    }
}
