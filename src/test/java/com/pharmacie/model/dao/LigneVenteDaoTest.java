package com.pharmacie.model.dao;

import com.pharmacie.model.LigneVente;
import com.pharmacie.model.Medicament;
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
 * Tests unitaires pour LigneVenteDao.
 */
public class LigneVenteDaoTest extends BaseDaoTest {

    private LigneVenteDao ligneVenteDao;
    private VenteDao venteDao;
    private MedicamentDao medicamentDao;

    @Override
    public void setUp() throws Exception {
        super.setUp();
        ligneVenteDao = new LigneVenteDao();
        venteDao = new VenteDao();
        medicamentDao = new MedicamentDao();
    }

    // ==================== Tests CREATE ====================

    @Test
    public void testCreate_Success() throws SQLException {
        Vente vente = creerVenteEnBase(25.50, false);
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol", 3.50);
        LigneVente ligne = creerLigneVente(vente, medicament, 2, 3.50, 7.00);

        boolean resultat = ligneVenteDao.creer(ligne);

        assertTrue("Le create doit retourner true", resultat);
        assertNotNull("L'ID doit être généré", ligne.getId());
    }

    @Test
    public void testCreate_PlusieursLignes() throws SQLException {
        Vente vente = creerVenteEnBase(25.50, false);
        Medicament m1 = creerMedicamentEnBase("Doliprane", "Paracétamol", 3.50);
        Medicament m2 = creerMedicamentEnBase("Ibuprofène", "Ibuprofène", 4.20);

        ligneVenteDao.creer(creerLigneVente(vente, m1, 2, 3.50, 7.00));
        ligneVenteDao.creer(creerLigneVente(vente, m2, 1, 4.20, 4.20));

        List<LigneVente> lignes = ligneVenteDao.trouverParVenteId(vente.getId());
        assertEquals("Doit avoir 2 lignes", 2, lignes.size());
    }

    // ==================== Tests READ ====================

    @Test
    public void testFindById_Existe() throws SQLException {
        Vente vente = creerVenteEnBase(25.50, false);
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol", 3.50);
        LigneVente original = creerLigneVente(vente, medicament, 2, 3.50, 7.00);
        ligneVenteDao.creer(original);

        LigneVente trouve = ligneVenteDao.trouverParId(original.getId());

        assertNotNull("La ligne de vente doit être trouvée", trouve);
        assertEquals(2, trouve.getQuantite());
        assertEquals(3.50, trouve.getPrixUnitaire(), 0.001);
        assertEquals(7.00, trouve.getSousTotal(), 0.001);
        assertNotNull(trouve.getMedicament());
        assertEquals("Doliprane", trouve.getMedicament().getNomCommercial());
    }

    @Test
    public void testFindById_NExistePas() throws SQLException {
        LigneVente trouve = ligneVenteDao.trouverParId(999);

        assertNull("Doit retourner null si non trouvé", trouve);
    }

    @Test
    public void testFindByVenteId() throws SQLException {
        Vente vente = creerVenteEnBase(11.20, false);
        Medicament m1 = creerMedicamentEnBase("Doliprane", "Paracétamol", 3.50);
        Medicament m2 = creerMedicamentEnBase("Aspirine", "Acide acétylsalicylique", 2.80);

        ligneVenteDao.creer(creerLigneVente(vente, m1, 2, 3.50, 7.00));
        ligneVenteDao.creer(creerLigneVente(vente, m2, 1, 4.20, 4.20));

        List<LigneVente> lignes = ligneVenteDao.trouverParVenteId(vente.getId());

        assertEquals(2, lignes.size());
    }

    @Test
    public void testFindAll_ListeVide() throws SQLException {
        List<LigneVente> toutes = ligneVenteDao.listerTous();

        assertNotNull(toutes);
        assertTrue("La liste doit être vide", toutes.isEmpty());
    }

    // ==================== Tests UPDATE ====================

    @Test
    public void testUpdate_Success() throws SQLException {
        Vente vente = creerVenteEnBase(25.50, false);
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol", 3.50);
        LigneVente ligne = creerLigneVente(vente, medicament, 2, 3.50, 7.00);
        ligneVenteDao.creer(ligne);

        ligne.setQuantite(5);
        ligne.setSousTotal(17.50);
        boolean resultat = ligneVenteDao.modifier(ligne);

        assertTrue("Le update doit retourner true", resultat);

        LigneVente mis_a_jour = ligneVenteDao.trouverParId(ligne.getId());
        assertEquals(5, mis_a_jour.getQuantite());
        assertEquals(17.50, mis_a_jour.getSousTotal(), 0.001);
    }

    @Test
    public void testUpdate_IdInexistant() throws SQLException {
        Vente vente = creerVenteEnBase(25.50, false);
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol", 3.50);
        LigneVente ligne = creerLigneVente(vente, medicament, 2, 3.50, 7.00);
        ligne.setId(999);

        boolean resultat = ligneVenteDao.modifier(ligne);

        assertFalse("Le update doit retourner false si ID n'existe pas", resultat);
    }

    // ==================== Tests DELETE ====================

    @Test
    public void testDelete_Success() throws SQLException {
        Vente vente = creerVenteEnBase(25.50, false);
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol", 3.50);
        LigneVente ligne = creerLigneVente(vente, medicament, 2, 3.50, 7.00);
        ligneVenteDao.creer(ligne);
        Integer id = ligne.getId();

        boolean resultat = ligneVenteDao.supprimer(id);

        assertTrue("Le delete doit retourner true", resultat);
        assertNull("La ligne ne doit plus exister", ligneVenteDao.trouverParId(id));
    }

    @Test
    public void testDelete_IdInexistant() throws SQLException {
        boolean resultat = ligneVenteDao.supprimer(999);

        assertFalse("Le delete doit retourner false si ID n'existe pas", resultat);
    }

    // ==================== Méthodes utilitaires ====================

    private Vente creerVenteEnBase(double montant, boolean surOrdonnance) throws SQLException {
        Vente v = new Vente();
        v.setDateHeure(new Date());
        v.setMontantTotal(montant);
        v.setSurOrdonnance(surOrdonnance);
        venteDao.creer(v);
        return v;
    }

    private Medicament creerMedicamentEnBase(String nom, String principeActif, double prix) throws SQLException {
        Medicament m = new Medicament();
        m.setNomCommercial(nom);
        m.setPrincipeActif(principeActif);
        m.setFormeGalenique("Comprimé");
        m.setDosage("1000mg");
        m.setPrixPublic(prix);
        m.setNecessiteOrdonnance(false);
        medicamentDao.creer(m);
        return m;
    }

    private LigneVente creerLigneVente(Vente vente, Medicament medicament, int quantite, double prixUnitaire, double sousTotal) {
        LigneVente lv = new LigneVente();
        lv.setVente(vente);
        lv.setMedicament(medicament);
        lv.setQuantite(quantite);
        lv.setPrixUnitaire(prixUnitaire);
        lv.setSousTotal(sousTotal);
        return lv;
    }
}
