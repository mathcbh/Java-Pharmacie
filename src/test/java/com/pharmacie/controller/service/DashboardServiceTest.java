package com.pharmacie.controller.service;

import com.pharmacie.model.Medicament;
import com.pharmacie.model.Stock;
import com.pharmacie.model.Vente;
import com.pharmacie.model.LigneVente;
import com.pharmacie.model.dao.MedicamentDao;
import com.pharmacie.model.dao.StockDao;
import com.pharmacie.model.dao.VenteDao;
import com.pharmacie.model.dao.LigneVenteDao;
import org.junit.Test;

import java.sql.SQLException;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Tests unitaires pour DashboardService.
 */
public class DashboardServiceTest extends BaseServiceTest {

    private DashboardService service;
    private MedicamentDao medicamentDao;
    private StockDao stockDao;
    private VenteDao venteDao;
    private LigneVenteDao ligneVenteDao;

    @Override
    public void setUp() throws Exception {
        super.setUp();
        service = new DashboardService();
        medicamentDao = new MedicamentDao();
        stockDao = new StockDao();
        venteDao = new VenteDao();
        ligneVenteDao = new LigneVenteDao();
    }

    // ==================== Tests compterMedicaments ====================

    @Test
    public void testCompterMedicaments_BaseVide() throws SQLException {
        int count = service.compterMedicaments();

        assertEquals(0, count);
    }

    @Test
    public void testCompterMedicaments_AvecDonnees() throws SQLException {
        creerMedicamentEnBase("Doliprane", "Paracétamol", 3.50);
        creerMedicamentEnBase("Aspirine", "Acide acétylsalicylique", 2.80);
        creerMedicamentEnBase("Ibuprofène", "Ibuprofène", 4.20);

        int count = service.compterMedicaments();

        assertEquals(3, count);
    }

    // ==================== Tests chiffreAffairesDuJour ====================

    @Test
    public void testChiffreAffairesDuJour_SansVentes() throws SQLException {
        double ca = service.chiffreAffairesDuJour();

        assertEquals(0.0, ca, 0.001);
    }

    @Test
    public void testChiffreAffairesDuJour_AvecVentes() throws SQLException {
        Medicament m1 = creerMedicamentEnBase("Doliprane", "Paracétamol", 3.50);
        Medicament m2 = creerMedicamentEnBase("Aspirine", "Acide acétylsalicylique", 2.80);

        // Créer deux ventes avec la date du jour
        creerVenteEnBase(7.00, false, m1, 2, 3.50);
        creerVenteEnBase(5.60, false, m2, 2, 2.80);

        double ca = service.chiffreAffairesDuJour();

        assertEquals("Le CA du jour doit être la somme des deux ventes", 12.60, ca, 0.001);
    }

    // ==================== Tests chiffreAffairesDerniersJours ====================

    @Test
    public void testChiffreAffairesDerniersJours_SansVentes() throws SQLException {
        List<DashboardService.DayValue> resultat = service.chiffreAffairesDerniersJours(7);

        assertNotNull(resultat);
        assertEquals("Doit retourner 7 entrées (une par jour)", 7, resultat.size());

        for (DashboardService.DayValue dv : resultat) {
            assertNotNull(dv.getLabel());
            assertEquals(0.0, dv.getValue(), 0.001);
        }
    }

    @Test
    public void testChiffreAffairesDerniersJours_AvecVentes() throws SQLException {
        Medicament m1 = creerMedicamentEnBase("Doliprane", "Paracétamol", 3.50);

        // Créer une vente aujourd'hui
        creerVenteEnBase(7.00, false, m1, 2, 3.50);

        List<DashboardService.DayValue> resultat = service.chiffreAffairesDerniersJours(7);

        assertNotNull(resultat);
        assertEquals(7, resultat.size());
        // Le dernier jour (aujourd'hui) doit avoir 7.00 de CA
        DashboardService.DayValue aujourdhui = resultat.get(resultat.size() - 1);
        assertEquals("Le CA du jour doit être 7.00", 7.0, aujourdhui.getValue(), 0.001);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testChiffreAffairesDerniersJours_NbJoursNegatif() throws SQLException {
        service.chiffreAffairesDerniersJours(-1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testChiffreAffairesDerniersJours_NbJoursZero() throws SQLException {
        service.chiffreAffairesDerniersJours(0);
    }

    // ==================== Tests topMedicamentsVendus ====================

    @Test
    public void testTopMedicamentsVendus_SansVentes() throws SQLException {
        List<DashboardService.NameValue> top = service.topMedicamentsVendus(5);

        assertNotNull(top);
        assertTrue(top.isEmpty());
    }

    @Test
    public void testTopMedicamentsVendus_AvecVentes() throws SQLException {
        Medicament m1 = creerMedicamentEnBase("Doliprane", "Paracétamol", 3.50);
        Medicament m2 = creerMedicamentEnBase("Aspirine", "Acide acétylsalicylique", 2.80);

        // Doliprane vendu 5 unités, Aspirine vendu 2 unités
        creerVenteEnBase(17.50, false, m1, 5, 3.50);
        creerVenteEnBase(5.60, false, m2, 2, 2.80);

        List<DashboardService.NameValue> top = service.topMedicamentsVendus(5);

        assertNotNull(top);
        assertEquals("Deux médicaments vendus", 2, top.size());
        assertEquals("Doliprane doit être premier (5 unités)", "Doliprane", top.get(0).getName());
        assertEquals(5.0, top.get(0).getValue(), 0.001);
        assertEquals("Aspirine", top.get(1).getName());
        assertEquals(2.0, top.get(1).getValue(), 0.001);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testTopMedicamentsVendus_LimitNegatif() throws SQLException {
        service.topMedicamentsVendus(-1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testTopMedicamentsVendus_LimitZero() throws SQLException {
        service.topMedicamentsVendus(0);
    }

    // ==================== Tests stockParFormeGalenique ====================

    @Test
    public void testStockParFormeGalenique_SansStock() throws SQLException {
        List<DashboardService.NameValue> resultat = service.stockParFormeGalenique();

        assertNotNull(resultat);
        assertTrue(resultat.isEmpty());
    }

    @Test
    public void testStockParFormeGalenique_AvecDonnees() throws SQLException {
        Medicament m1 = creerMedicamentEnBase("Doliprane", "Paracétamol", 3.50);
        Medicament m2 = creerMedicamentEnBase("Aspirine", "Acide acétylsalicylique", 2.80);

        creerStockEnBase(m1, 50);
        creerStockEnBase(m2, 30);

        List<DashboardService.NameValue> resultat = service.stockParFormeGalenique();

        assertNotNull(resultat);
        assertEquals("Tous les médicaments sont 'Comprimé', donc 1 groupe",
                1, resultat.size());
        assertEquals("Comprimé", resultat.get(0).getName());
        assertEquals(80.0, resultat.get(0).getValue(), 0.001);
    }

    // ==================== Tests topStockMedicaments ====================

    @Test
    public void testTopStockMedicaments_SansStock() throws SQLException {
        List<DashboardService.NameValue> top = service.topStockMedicaments(5);

        assertNotNull(top);
        assertTrue(top.isEmpty());
    }

    @Test
    public void testTopStockMedicaments_AvecDonnees() throws SQLException {
        Medicament m1 = creerMedicamentEnBase("Doliprane", "Paracétamol", 3.50);
        Medicament m2 = creerMedicamentEnBase("Aspirine", "Acide acétylsalicylique", 2.80);

        creerStockEnBase(m1, 100);
        creerStockEnBase(m2, 30);

        List<DashboardService.NameValue> top = service.topStockMedicaments(5);

        assertNotNull(top);
        assertEquals(2, top.size());
        // Le premier doit être celui avec le plus de stock
        assertEquals("Doliprane 1000mg", top.get(0).getName());
        assertEquals(100.0, top.get(0).getValue(), 0.001);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testTopStockMedicaments_LimitNegatif() throws SQLException {
        service.topStockMedicaments(-1);
    }

    // ==================== Tests DayValue et NameValue ====================

    @Test
    public void testDayValue() {
        DashboardService.DayValue dv = new DashboardService.DayValue("07/02", 150.50);

        assertEquals("07/02", dv.getLabel());
        assertEquals(150.50, dv.getValue(), 0.001);
    }

    @Test
    public void testNameValue() {
        DashboardService.NameValue nv = new DashboardService.NameValue("Doliprane", 42.0);

        assertEquals("Doliprane", nv.getName());
        assertEquals(42.0, nv.getValue(), 0.001);
    }

    // ==================== Méthodes utilitaires ====================

    private Medicament creerMedicamentEnBase(String nom, String principeActif, double prix) throws SQLException {
        Medicament m = new Medicament();
        m.setNomCommercial(nom);
        m.setPrincipeActif(principeActif);
        m.setFormeGalenique("Comprimé");
        m.setDosage("1000mg");
        m.setPrixPublic(prix);
        m.setNecessiteOrdonnance(false);
        medicamentDao.create(m);
        return m;
    }

    private Vente creerVenteEnBase(double montantTotal, boolean surOrdonnance,
            Medicament medicament, int quantite, double prixUnitaire) throws SQLException {
        Vente vente = new Vente(null, new Date(), montantTotal, surOrdonnance);
        venteDao.create(vente);

        LigneVente ligne = new LigneVente(null, vente, medicament, quantite, prixUnitaire, quantite * prixUnitaire);
        ligneVenteDao.create(ligne);

        return vente;
    }

    private Stock creerStockEnBase(Medicament medicament, int quantite) throws SQLException {
        Stock stock = new Stock();
        stock.setMedicament(medicament);
        stock.setQuantite(quantite);
        stock.setSeuilMinimum(10);
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MONTH, 12);
        stock.setDatePeremption(cal.getTime());
        stockDao.create(stock);
        return stock;
    }
}
