package com.pharmacie.controller.service;

import com.pharmacie.model.Medicament;
import com.pharmacie.model.Stock;
import com.pharmacie.model.dao.MedicamentDao;
import com.pharmacie.model.dao.StockDao;
import com.pharmacie.util.DateFormatConstants;
import org.junit.Test;

import java.sql.SQLException;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Tests unitaires pour AlerteService.
 */
public class AlerteServiceTest extends BaseServiceTest {

    private AlerteService alerteService;
    private MedicamentDao medicamentDao;
    private StockDao stockDao;

    @Override
    public void setUp() throws Exception {
        super.setUp();
        alerteService = new AlerteService();
        medicamentDao = new MedicamentDao();
        stockDao = new StockDao();
    }

    // ==================== Tests calcul des alertes ====================

    @Test
    public void testCalculerAlertes_StockBas() throws SQLException {
        Medicament med = creerMedicamentEnBase("Doliprane", "Paracétamol");

        Stock stock = new Stock();
        stock.setMedicament(med);
        stock.setQuantite(5);
        stock.setSeuilMinimum(20);
        stock.setDatePeremption(dateDansMois(12));
        stockDao.create(stock);

        alerteService.calculerAlertes();

        List<Stock> alertesBas = alerteService.getAlertesStockBas();
        assertEquals("Doit détecter 1 stock bas", 1, alertesBas.size());
        assertEquals(5, alertesBas.get(0).getQuantite());
    }

    @Test
    public void testCalculerAlertes_PeremptionProche() throws SQLException {
        Medicament med = creerMedicamentEnBase("Aspirine", "Acide acétylsalicylique");

        Stock stock = new Stock();
        stock.setMedicament(med);
        stock.setQuantite(100);
        stock.setSeuilMinimum(20);
        stock.setDatePeremption(dateDansMois(1)); // Expire dans 1 mois
        stockDao.create(stock);

        alerteService.calculerAlertes();

        List<Stock> alertesPeremption = alerteService.getAlertesPeremption();
        assertEquals("Doit détecter 1 péremption proche", 1, alertesPeremption.size());
    }

    @Test
    public void testCalculerAlertes_AucuneAlerte() throws SQLException {
        Medicament med = creerMedicamentEnBase("Ibuprofène", "Ibuprofène");

        Stock stock = new Stock();
        stock.setMedicament(med);
        stock.setQuantite(100);
        stock.setSeuilMinimum(20);
        stock.setDatePeremption(dateDansMois(12)); // Expire dans 12 mois
        stockDao.create(stock);

        alerteService.calculerAlertes();

        assertTrue("Pas d'alerte stock bas", alerteService.getAlertesStockBas().isEmpty());
        // Le stock expire dans 12 mois, au-delà du seuil de 3 mois
        assertTrue("Pas d'alerte péremption", alerteService.getAlertesPeremption().isEmpty());
    }

    @Test
    public void testCalculerAlertes_BaseVide() throws SQLException {
        alerteService.calculerAlertes();

        assertTrue(alerteService.getAlertesStockBas().isEmpty());
        assertTrue(alerteService.getAlertesPeremption().isEmpty());
        assertEquals(0, alerteService.getNombreAlertes());
    }

    // ==================== Tests getNombreAlertes ====================

    @Test
    public void testGetNombreAlertes() throws SQLException {
        Medicament m1 = creerMedicamentEnBase("Doliprane", "Paracétamol");
        Medicament m2 = creerMedicamentEnBase("Aspirine", "Acide acétylsalicylique");

        // Stock bas
        Stock s1 = new Stock();
        s1.setMedicament(m1);
        s1.setQuantite(3);
        s1.setSeuilMinimum(20);
        s1.setDatePeremption(dateDansMois(12));
        stockDao.create(s1);

        // Péremption proche
        Stock s2 = new Stock();
        s2.setMedicament(m2);
        s2.setQuantite(100);
        s2.setSeuilMinimum(20);
        s2.setDatePeremption(dateDansMois(1));
        stockDao.create(s2);

        alerteService.calculerAlertes();

        assertEquals(2, alerteService.getNombreAlertes());
    }

    // ==================== Tests estStockBas ====================

    @Test
    public void testEstStockBas_Vrai() {
        Stock stock = new Stock();
        stock.setQuantite(5);
        stock.setSeuilMinimum(20);

        assertTrue(alerteService.estStockBas(stock));
    }

    @Test
    public void testEstStockBas_Faux() {
        Stock stock = new Stock();
        stock.setQuantite(50);
        stock.setSeuilMinimum(20);

        assertFalse(alerteService.estStockBas(stock));
    }

    @Test
    public void testEstStockBas_Egal() {
        Stock stock = new Stock();
        stock.setQuantite(20);
        stock.setSeuilMinimum(20);

        assertTrue("Quantité égale au seuil = alerte", alerteService.estStockBas(stock));
    }

    // ==================== Tests estPeremptionProche ====================

    @Test
    public void testEstPeremptionProche_Vrai() {
        Stock stock = new Stock();
        stock.setDatePeremption(dateDansMois(1));

        assertTrue(alerteService.estPeremptionProche(stock));
    }

    @Test
    public void testEstPeremptionProche_Faux() {
        Stock stock = new Stock();
        stock.setDatePeremption(dateDansMois(6));

        assertFalse(alerteService.estPeremptionProche(stock));
    }

    @Test
    public void testEstPeremptionProche_DejaPerime() {
        Stock stock = new Stock();
        stock.setDatePeremption(dateDansMois(-1)); // Déjà périmé

        assertTrue(alerteService.estPeremptionProche(stock));
    }

    // ==================== Tests wait/notify ====================

    @Test
    public void testSontAlertesCalculees_AvantCalcul() {
        assertFalse("Avant calcul, sontAlertesCalculees doit être false",
                alerteService.sontAlertesCalculees());
    }

    @Test
    public void testSontAlertesCalculees_ApresCalcul() throws SQLException {
        alerteService.calculerAlertes();

        assertTrue("Après calcul, sontAlertesCalculees doit être true",
                alerteService.sontAlertesCalculees());
    }

    @Test
    public void testReset() throws SQLException {
        alerteService.calculerAlertes();
        assertTrue(alerteService.sontAlertesCalculees());

        alerteService.reset();

        assertFalse("Après reset, sontAlertesCalculees doit être false",
                alerteService.sontAlertesCalculees());
    }

    @Test
    public void testAttendreCalcul_ThreadSeparee() throws SQLException, InterruptedException {
        // Lancer le calcul dans un thread séparé
        Thread threadCalcul = new Thread(alerteService);
        threadCalcul.start();

        // Attendre que le calcul soit terminé
        alerteService.attendreCalcul();

        assertTrue("Les alertes doivent être calculées après attendreCalcul",
                alerteService.sontAlertesCalculees());
        threadCalcul.join(5000);
    }

    // ==================== Tests copies défensives ====================

    @Test
    public void testGetAlertesStockBas_RetourneCopie() throws SQLException {
        Medicament med = creerMedicamentEnBase("Doliprane", "Paracétamol");
        Stock stock = new Stock();
        stock.setMedicament(med);
        stock.setQuantite(5);
        stock.setSeuilMinimum(20);
        stock.setDatePeremption(dateDansMois(12));
        stockDao.create(stock);

        alerteService.calculerAlertes();

        List<Stock> alertes1 = alerteService.getAlertesStockBas();
        List<Stock> alertes2 = alerteService.getAlertesStockBas();
        assertFalse("Doit retourner une copie défensive (différentes instances de liste)",
                alertes1 == alertes2);
    }

    @Test
    public void testGetAlertesPeremption_RetourneCopie() throws SQLException {
        Medicament med = creerMedicamentEnBase("Doliprane", "Paracétamol");
        Stock stock = new Stock();
        stock.setMedicament(med);
        stock.setQuantite(100);
        stock.setSeuilMinimum(20);
        stock.setDatePeremption(dateDansMois(1));
        stockDao.create(stock);

        alerteService.calculerAlertes();

        List<Stock> alertes1 = alerteService.getAlertesPeremption();
        List<Stock> alertes2 = alerteService.getAlertesPeremption();
        assertFalse("Doit retourner une copie défensive (différentes instances de liste)",
                alertes1 == alertes2);
    }

    // ==================== Méthodes utilitaires ====================

    private Medicament creerMedicamentEnBase(String nom, String principeActif) throws SQLException {
        Medicament m = new Medicament();
        m.setNomCommercial(nom);
        m.setPrincipeActif(principeActif);
        m.setFormeGalenique("Comprimé");
        m.setDosage("1000mg");
        m.setPrixPublic(3.50);
        m.setNecessiteOrdonnance(false);
        medicamentDao.create(m);
        return m;
    }

    private Date dateDansMois(int mois) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MONTH, mois);
        return cal.getTime();
    }
}
