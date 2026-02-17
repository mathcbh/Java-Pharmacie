package com.pharmacie.controller.service;

import com.pharmacie.exception.DroitsInsuffisantsException;
import com.pharmacie.model.Medicament;
import com.pharmacie.model.Stock;
import com.pharmacie.model.StockResume;
import com.pharmacie.model.dao.MedicamentDao;
import com.pharmacie.model.dao.StockDao;
import org.junit.Test;

import java.sql.SQLException;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Tests unitaires pour StockService.
 */
public class StockServiceTest extends BaseServiceTest {

    private StockService service;
    private StockDao stockDao;
    private MedicamentDao medicamentDao;

    @Override
    public void setUp() throws Exception {
        super.setUp();
        service = new StockService();
        stockDao = new StockDao();
        medicamentDao = new MedicamentDao();
    }

    // ==================== Tests créer stock ====================

    @Test
    public void testCreerStock_Pharmacien() throws SQLException, DroitsInsuffisantsException {
        connecterPharmacien();
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol");
        Stock stock = creerStock(medicament, 100, 20, dateDansMois(6));

        boolean resultat = service.creerStock(stock);

        assertTrue("Le pharmacien doit pouvoir créer un stock", resultat);
        assertNotNull(stock.getId());
    }

    @Test(expected = DroitsInsuffisantsException.class)
    public void testCreerStock_Preparateur() throws SQLException, DroitsInsuffisantsException {
        connecterPreparateur();
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol");
        Stock stock = creerStock(medicament, 100, 20, dateDansMois(6));

        service.creerStock(stock);
    }

    @Test(expected = DroitsInsuffisantsException.class)
    public void testCreerStock_NonConnecte() throws SQLException, DroitsInsuffisantsException {
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol");
        Stock stock = creerStock(medicament, 100, 20, dateDansMois(6));

        service.creerStock(stock);
    }

    // ==================== Tests modifier stock ====================

    @Test
    public void testModifierStock_Pharmacien() throws SQLException, DroitsInsuffisantsException {
        connecterPharmacien();
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol");
        Stock stock = creerStock(medicament, 100, 20, dateDansMois(6));
        stockDao.creer(stock);

        stock.setQuantite(150);
        boolean resultat = service.modifierStock(stock);

        assertTrue(resultat);
        Stock mis_a_jour = stockDao.trouverParId(stock.getId());
        assertEquals(150, mis_a_jour.getQuantite());
    }

    @Test(expected = DroitsInsuffisantsException.class)
    public void testModifierStock_Preparateur() throws SQLException, DroitsInsuffisantsException {
        connecterPharmacien();
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol");
        Stock stock = creerStock(medicament, 100, 20, dateDansMois(6));
        stockDao.creer(stock);

        deconnecter();
        connecterPreparateur();
        service.modifierStock(stock);
    }

    // ==================== Tests supprimer stock ====================

    @Test
    public void testSupprimerStock_Pharmacien() throws SQLException, DroitsInsuffisantsException {
        connecterPharmacien();
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol");
        Stock stock = creerStock(medicament, 100, 20, dateDansMois(6));
        stockDao.creer(stock);

        boolean resultat = service.supprimerStock(stock.getId());

        assertTrue(resultat);
        assertNull(stockDao.trouverParId(stock.getId()));
    }

    @Test(expected = DroitsInsuffisantsException.class)
    public void testSupprimerStock_Preparateur() throws SQLException, DroitsInsuffisantsException {
        connecterPharmacien();
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol");
        Stock stock = creerStock(medicament, 100, 20, dateDansMois(6));
        stockDao.creer(stock);

        deconnecter();
        connecterPreparateur();
        service.supprimerStock(stock.getId());
    }

    // ==================== Tests lister stocks ====================

    @Test
    public void testListerStock() throws SQLException {
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol");
        stockDao.creer(creerStock(medicament, 100, 20, dateDansMois(6)));
        stockDao.creer(creerStock(medicament, 50, 20, dateDansMois(3)));

        List<Stock> liste = service.listerStock();

        assertEquals(2, liste.size());
    }

    @Test
    public void testListerStocksBas() throws SQLException {
        Medicament m1 = creerMedicamentEnBase("Doliprane", "Paracétamol");
        Medicament m2 = creerMedicamentEnBase("Ibuprofène", "Ibuprofène");

        stockDao.creer(creerStock(m1, 15, 20, dateDansMois(6))); // Bas (15 < 20)
        stockDao.creer(creerStock(m2, 50, 20, dateDansMois(6))); // OK (50 > 20)

        List<Stock> stocksBas = service.listerStocksBas();

        assertEquals(1, stocksBas.size());
        assertEquals("Doliprane", stocksBas.get(0).getMedicament().getNomCommercial());
    }

    @Test
    public void testListerStocksBas_AgregeParMedicament() throws SQLException {
        Medicament m1 = creerMedicamentEnBase("Doliprane", "Paracétamol");
        stockDao.creer(creerStock(m1, 3, 10, dateDansMois(1)));
        stockDao.creer(creerStock(m1, 100, 10, dateDansMois(6)));

        List<Stock> stocksBas = service.listerStocksBas();

        assertEquals("103 > 10 : Doliprane ne devrait pas être en alerte", 0, stocksBas.size());
    }

    @Test
    public void testListerStocksBas_ExclutPerimes() throws SQLException {
        Medicament m1 = creerMedicamentEnBase("Doliprane", "Paracétamol");
        stockDao.creer(creerStock(m1, 100, 10, datePassee(30))); // Périmé, ignoré
        stockDao.creer(creerStock(m1, 3, 10, dateDansMois(6)));   // Seul lot valide: 3 ≤ 10

        List<Stock> stocksBas = service.listerStocksBas();

        assertEquals("Seul le lot non-périmé doit apparaître", 1, stocksBas.size());
        assertEquals(3, stocksBas.get(0).getQuantite());
    }

    @Test
    public void testListerStocksPeremptionProche() throws SQLException {
        Medicament m1 = creerMedicamentEnBase("Doliprane", "Paracétamol");
        Medicament m2 = creerMedicamentEnBase("Ibuprofène", "Ibuprofène");

        stockDao.creer(creerStock(m1, 100, 20, dateDansMois(1))); // Proche (1 mois < 3 mois)
        stockDao.creer(creerStock(m2, 100, 20, dateDansMois(6))); // OK (6 mois > 3 mois)

        List<Stock> stocksProches = service.listerStocksPeremptionProche();

        assertEquals(1, stocksProches.size());
        assertEquals("Doliprane", stocksProches.get(0).getMedicament().getNomCommercial());
    }

    // ==================== Tests quantité disponible ====================

    @Test
    public void testGetQuantiteTotaleDisponible() throws SQLException {
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol");
        stockDao.creer(creerStock(medicament, 50, 20, dateDansMois(3)));
        stockDao.creer(creerStock(medicament, 100, 20, dateDansMois(6)));

        int total = service.getQuantiteTotaleDisponible(medicament.getId());

        assertEquals(150, total);
    }

    @Test
    public void testGetQuantiteTotaleDisponible_ExclutsPerimes() throws SQLException {
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol");
        stockDao.creer(creerStock(medicament, 50, 20, dateDansMois(6)));
        stockDao.creer(creerStock(medicament, 100, 20, datePassee(30))); // Périmé

        int total = service.getQuantiteTotaleDisponible(medicament.getId());

        assertEquals("Ne doit compter que le stock non périmé", 50, total);
    }

    // ==================== Tests décrémenter/incrémenter ====================

    @Test
    public void testDecrementerStock() throws SQLException {
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol");
        Stock stock = creerStock(medicament, 100, 20, dateDansMois(6));
        stockDao.creer(stock);

        service.decrementerStock(stock.getId(), 30);

        Stock mis_a_jour = stockDao.trouverParId(stock.getId());
        assertEquals(70, mis_a_jour.getQuantite());
    }

    @Test
    public void testIncrementerStock() throws SQLException {
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol");
        Stock stock = creerStock(medicament, 100, 20, dateDansMois(6));
        stockDao.creer(stock);

        service.incrementerStock(stock.getId(), 50);

        Stock mis_a_jour = stockDao.trouverParId(stock.getId());
        assertEquals(150, mis_a_jour.getQuantite());
    }

    @Test
    public void testDecrementerStockFIFO() throws SQLException {
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol");
        Stock lotProche = creerStock(medicament, 30, 20, dateDansMois(1));
        Stock lotLoin = creerStock(medicament, 50, 20, dateDansMois(6));
        stockDao.creer(lotProche);
        stockDao.creer(lotLoin);

        boolean resultat = service.decrementerStockFIFO(medicament.getId(), 40);

        assertTrue(resultat);
        Stock lotProcheApres = stockDao.trouverParId(lotProche.getId());
        Stock lotLoinApres = stockDao.trouverParId(lotLoin.getId());
        assertNull("Le lot proche doit être supprimé", lotProcheApres);
        assertEquals(40, lotLoinApres.getQuantite());
    }

    // ==================== Tests alerte ====================

    @Test
    public void testIsEnAlerte_SousLeSeuil() throws SQLException {
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol");
        stockDao.creer(creerStock(medicament, 15, 20, dateDansMois(6)));

        boolean enAlerte = service.estEnAlerte(medicament.getId());

        assertTrue("Doit être en alerte car 15 < 20", enAlerte);
    }

    @Test
    public void testIsEnAlerte_AuDessusDuSeuil() throws SQLException {
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol");
        stockDao.creer(creerStock(medicament, 50, 20, dateDansMois(6)));

        boolean enAlerte = service.estEnAlerte(medicament.getId());

        assertFalse("Ne doit pas être en alerte car 50 > 20", enAlerte);
    }

    // ==================== Tests listerResumesStock ====================

    @Test
    public void testListerResumesStock_LotsRattaches() throws SQLException {
        Medicament m1 = creerMedicamentEnBase("Doliprane", "Paracétamol");
        stockDao.creer(creerStock(m1, 50, 10, dateDansMois(3)));
        stockDao.creer(creerStock(m1, 100, 20, dateDansMois(6)));

        List<StockResume> resumes = service.listerResumesStock();

        assertEquals(1, resumes.size());
        StockResume resume = resumes.get(0);
        assertEquals("Doliprane", resume.getMedicament().getNomCommercial());
        assertEquals(150, resume.getQuantiteTotale());
        assertEquals("2 lots doivent être rattachés", 2, resume.getLots().size());
    }

    @Test
    public void testListerResumesStock_PlusieursMedicaments() throws SQLException {
        Medicament m1 = creerMedicamentEnBase("Doliprane", "Paracétamol");
        Medicament m2 = creerMedicamentEnBase("Ibuprofène", "Ibuprofène");
        stockDao.creer(creerStock(m1, 50, 10, dateDansMois(6)));
        stockDao.creer(creerStock(m1, 30, 10, dateDansMois(3)));
        stockDao.creer(creerStock(m2, 80, 15, dateDansMois(6)));

        List<StockResume> resumes = service.listerResumesStock();

        assertEquals(2, resumes.size());
        // Vérifier que chaque résumé a ses lots
        for (StockResume resume : resumes) {
            if ("Doliprane".equals(resume.getMedicament().getNomCommercial())) {
                assertEquals(2, resume.getLots().size());
            } else {
                assertEquals(1, resume.getLots().size());
            }
        }
    }

    @Test
    public void testListerResumesStock_MedicamentSansStock() throws SQLException {
        creerMedicamentEnBase("Amoxicilline", "Amoxicilline");
        Medicament m2 = creerMedicamentEnBase("Doliprane", "Paracétamol");
        stockDao.creer(creerStock(m2, 50, 10, dateDansMois(6)));

        List<StockResume> resumes = service.listerResumesStock();

        assertEquals("Doit inclure les 2 médicaments", 2, resumes.size());
        StockResume sansStock = null;
        for (StockResume r : resumes) {
            if ("Amoxicilline".equals(r.getMedicament().getNomCommercial())) {
                sansStock = r;
            }
        }
        assertNotNull("Amoxicilline doit apparaître", sansStock);
        assertEquals(0, sansStock.getQuantiteTotale());
        assertEquals(0, sansStock.getNombreLots());
        assertTrue("Lots doivent être vides", sansStock.getLots().isEmpty());
    }

    @Test
    public void testListerResumesStock_ListeVide() throws SQLException {
        List<StockResume> resumes = service.listerResumesStock();

        assertNotNull(resumes);
        assertTrue(resumes.isEmpty());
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
        medicamentDao.creer(m);
        return m;
    }

    private Stock creerStock(Medicament medicament, int quantite, int seuil, Date datePeremption) {
        Stock s = new Stock();
        s.setMedicament(medicament);
        s.setQuantite(quantite);
        s.setSeuilMinimum(seuil);
        s.setDatePeremption(datePeremption);
        return s;
    }

    private Date dateDansMois(int mois) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MONTH, mois);
        return cal.getTime();
    }

    private Date datePassee(int jours) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -jours);
        return cal.getTime();
    }
}
