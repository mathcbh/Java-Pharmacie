package com.pharmacie.model.dao;

import com.pharmacie.model.Medicament;
import com.pharmacie.model.Stock;
import com.pharmacie.model.StockResume;
import org.junit.Test;

import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Tests unitaires pour StockDao.
 */
public class StockDaoTest extends BaseDaoTest {

    private StockDao stockDao;
    private MedicamentDao medicamentDao;

    @Override
    public void setUp() throws Exception {
        super.setUp();
        stockDao = new StockDao();
        medicamentDao = new MedicamentDao();
    }

    @Test
    public void testCreate_Success() throws SQLException {
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol");
        Stock stock = creerStock(medicament, 100, 20, dateDansMois(6));

        boolean resultat = stockDao.creer(stock);

        assertTrue("Le create doit retourner true", resultat);
        assertNotNull("L'ID doit être généré", stock.getId());
    }

    @Test
    public void testCreate_PlusieursLots() throws SQLException {
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol");
        Stock lot1 = creerStock(medicament, 50, 20, dateDansMois(3));
        Stock lot2 = creerStock(medicament, 100, 20, dateDansMois(6));

        stockDao.creer(lot1);
        stockDao.creer(lot2);

        List<Stock> stocks = stockDao.listerParMedicamentId(medicament.getId());
        assertEquals("Doit avoir 2 lots", 2, stocks.size());
    }

    @Test
    public void testFindById_Existe() throws SQLException {
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol");
        Stock original = creerStock(medicament, 100, 20, dateDansMois(6));
        stockDao.creer(original);

        Stock trouve = stockDao.trouverParId(original.getId());

        assertNotNull("Le stock doit être trouvé", trouve);
        assertEquals(100, trouve.getQuantite());
        assertEquals(20, trouve.getSeuilMinimum());
        assertNotNull(trouve.getMedicament());
        assertEquals("Doliprane", trouve.getMedicament().getNomCommercial());
    }

    @Test
    public void testFindById_NExistePas() throws SQLException {
        Stock trouve = stockDao.trouverParId(999);

        assertNull("Doit retourner null si non trouvé", trouve);
    }

    @Test
    public void testFindAll_ListeVide() throws SQLException {
        List<Stock> stocks = stockDao.listerTous();

        assertNotNull(stocks);
        assertTrue("La liste doit être vide", stocks.isEmpty());
    }

    @Test
    public void testFindAll_AvecDonnees() throws SQLException {
        Medicament m1 = creerMedicamentEnBase("Doliprane", "Paracétamol");
        Medicament m2 = creerMedicamentEnBase("Ibuprofène", "Ibuprofène");
        stockDao.creer(creerStock(m1, 100, 20, dateDansMois(6)));
        stockDao.creer(creerStock(m2, 50, 10, dateDansMois(3)));

        List<Stock> stocks = stockDao.listerTous();

        assertEquals(2, stocks.size());
    }

    @Test
    public void testFindByMedicamentId() throws SQLException {
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol");
        stockDao.creer(creerStock(medicament, 100, 20, dateDansMois(6)));

        Stock trouve = stockDao.trouverParMedicamentId(medicament.getId());

        assertNotNull(trouve);
        assertEquals(100, trouve.getQuantite());
    }

    @Test
    public void testFindAllByMedicamentId_TrieParPeremption() throws SQLException {
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol");
        Stock lotLoin = creerStock(medicament, 100, 20, dateDansMois(12));
        Stock lotProche = creerStock(medicament, 50, 20, dateDansMois(3));
        stockDao.creer(lotLoin);
        stockDao.creer(lotProche);

        List<Stock> stocks = stockDao.listerParMedicamentId(medicament.getId());

        assertEquals(2, stocks.size());
        // Le lot le plus proche de la péremption doit être en premier (FIFO)
        assertTrue("Premier lot doit être celui qui périme le plus tôt",
                stocks.get(0).getDatePeremption().before(stocks.get(1).getDatePeremption()));
    }

    @Test
    public void testUpdate_Success() throws SQLException {
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol");
        Stock stock = creerStock(medicament, 100, 20, dateDansMois(6));
        stockDao.creer(stock);

        stock.setQuantite(150);
        stock.setSeuilMinimum(30);
        boolean resultat = stockDao.modifier(stock);

        assertTrue("Le update doit retourner true", resultat);

        Stock mis_a_jour = stockDao.trouverParId(stock.getId());
        assertEquals(150, mis_a_jour.getQuantite());
        assertEquals(30, mis_a_jour.getSeuilMinimum());
    }

    @Test
    public void testUpdate_IdInexistant() throws SQLException {
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol");
        Stock stock = creerStock(medicament, 100, 20, dateDansMois(6));
        stock.setId(999);

        boolean resultat = stockDao.modifier(stock);

        assertFalse("Le update doit retourner false si ID n'existe pas", resultat);
    }

    @Test
    public void testDelete_Success() throws SQLException {
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol");
        Stock stock = creerStock(medicament, 100, 20, dateDansMois(6));
        stockDao.creer(stock);
        Integer id = stock.getId();

        boolean resultat = stockDao.supprimer(id);

        assertTrue("Le delete doit retourner true", resultat);
        assertNull("Le stock ne doit plus exister", stockDao.trouverParId(id));
    }

    @Test
    public void testDelete_IdInexistant() throws SQLException {
        boolean resultat = stockDao.supprimer(999);

        assertFalse("Le delete doit retourner false si ID n'existe pas", resultat);
    }

    @Test
    public void testDecrementerQuantite() throws SQLException {
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol");
        Stock stock = creerStock(medicament, 100, 20, dateDansMois(6));
        stockDao.creer(stock);

        boolean resultat = stockDao.decrementerQuantite(medicament.getId(), 30);

        assertTrue(resultat);
        Stock mis_a_jour = stockDao.trouverParId(stock.getId());
        assertEquals(70, mis_a_jour.getQuantite());
    }

    @Test
    public void testDecrementerQuantite_StockInsuffisant() throws SQLException {
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol");
        Stock stock = creerStock(medicament, 20, 10, dateDansMois(6));
        stockDao.creer(stock);

        boolean resultat = stockDao.decrementerQuantite(medicament.getId(), 50);

        assertFalse("Ne doit pas pouvoir décrémenter plus que le stock disponible", resultat);
        Stock nonModifie = stockDao.trouverParId(stock.getId());
        assertEquals(20, nonModifie.getQuantite());
    }

    @Test
    public void testIncrementerQuantite() throws SQLException {
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol");
        Stock stock = creerStock(medicament, 50, 20, dateDansMois(6));
        stockDao.creer(stock);

        boolean resultat = stockDao.incrementerQuantite(stock.getId(), 25);

        assertTrue(resultat);
        Stock mis_a_jour = stockDao.trouverParId(stock.getId());
        assertEquals(75, mis_a_jour.getQuantite());
    }

    @Test
    public void testGetQuantiteTotaleDisponible() throws SQLException {
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol");
        stockDao.creer(creerStock(medicament, 50, 20, dateDansMois(3)));
        stockDao.creer(creerStock(medicament, 100, 20, dateDansMois(6)));

        int total = stockDao.getQuantiteTotaleDisponible(medicament.getId());

        assertEquals(150, total);
    }

    @Test
    public void testGetQuantiteTotaleDisponible_ExclutsPerimes() throws SQLException {
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol");
        stockDao.creer(creerStock(medicament, 50, 20, dateDansMois(6)));
        stockDao.creer(creerStock(medicament, 100, 20, datePassee(30))); // Périmé

        int total = stockDao.getQuantiteTotaleDisponible(medicament.getId());

        assertEquals("Ne doit compter que le stock non périmé", 50, total);
    }

    @Test
    public void testIsEnAlerte_SousLeSeuil() throws SQLException {
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol");
        stockDao.creer(creerStock(medicament, 15, 20, dateDansMois(6)));

        boolean enAlerte = stockDao.estEnAlerte(medicament.getId());

        assertTrue("Doit être en alerte car 15 < 20", enAlerte);
    }

    @Test
    public void testIsEnAlerte_AuDessusDuSeuil() throws SQLException {
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol");
        stockDao.creer(creerStock(medicament, 50, 20, dateDansMois(6)));

        boolean enAlerte = stockDao.estEnAlerte(medicament.getId());

        assertFalse("Ne doit pas être en alerte car 50 > 20", enAlerte);
    }

    @Test
    public void testDecrementerQuantiteFIFO() throws SQLException {
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol");
        Stock lotProche = creerStock(medicament, 30, 20, dateDansMois(1));
        Stock lotLoin = creerStock(medicament, 50, 20, dateDansMois(6));
        stockDao.creer(lotProche);
        stockDao.creer(lotLoin);

        boolean resultat = stockDao.decrementerQuantiteFIFO(medicament.getId(), 40);

        assertTrue(resultat);
        Stock lotProcheApres = stockDao.trouverParId(lotProche.getId());
        Stock lotLoinApres = stockDao.trouverParId(lotLoin.getId());
        assertNull("Le lot proche doit être supprimé", lotProcheApres);
        assertEquals("Le lot loin doit avoir 40 restants", 40, lotLoinApres.getQuantite());
    }

    // ==================== Tests listerResumes ====================

    @Test
    public void testListerResumes_ListeVide() throws SQLException {
        List<StockResume> resumes = stockDao.listerResumes();

        assertNotNull(resumes);
        assertTrue("La liste doit être vide", resumes.isEmpty());
    }

    @Test
    public void testListerResumes_UnMedicamentPlusieursLots() throws SQLException {
        Medicament m = creerMedicamentEnBase("Doliprane", "Paracétamol");
        stockDao.creer(creerStock(m, 50, 10, dateDansMois(3)));
        stockDao.creer(creerStock(m, 100, 20, dateDansMois(6)));

        List<StockResume> resumes = stockDao.listerResumes();

        assertEquals("Un seul résumé pour un médicament", 1, resumes.size());
        StockResume resume = resumes.get(0);
        assertEquals("Doliprane", resume.getMedicament().getNomCommercial());
        assertEquals("Quantité totale = 50 + 100", 150, resume.getQuantiteTotale());
        assertEquals("Seuil = MAX(10, 20)", 20, resume.getSeuilMinimum());
        assertEquals("2 lots au total", 2, resume.getNombreLots());
        assertEquals("2 lots valides", 2, resume.getNombreLotsValides());
    }

    @Test
    public void testListerResumes_ExclutPerimesDuTotal() throws SQLException {
        Medicament m = creerMedicamentEnBase("Doliprane", "Paracétamol");
        stockDao.creer(creerStock(m, 50, 10, dateDansMois(6)));
        stockDao.creer(creerStock(m, 100, 20, datePassee(30))); // Périmé

        List<StockResume> resumes = stockDao.listerResumes();

        assertEquals(1, resumes.size());
        StockResume resume = resumes.get(0);
        assertEquals("Quantité = 50 (lot périmé exclu)", 50, resume.getQuantiteTotale());
        assertEquals("2 lots au total", 2, resume.getNombreLots());
        assertEquals("1 seul lot valide", 1, resume.getNombreLotsValides());
    }

    @Test
    public void testListerResumes_PlusieursMedicaments() throws SQLException {
        Medicament m1 = creerMedicamentEnBase("Doliprane", "Paracétamol");
        Medicament m2 = creerMedicamentEnBase("Ibuprofène", "Ibuprofène");
        stockDao.creer(creerStock(m1, 50, 10, dateDansMois(6)));
        stockDao.creer(creerStock(m2, 30, 5, dateDansMois(3)));

        List<StockResume> resumes = stockDao.listerResumes();

        assertEquals("Un résumé par médicament", 2, resumes.size());
    }

    @Test
    public void testListerResumes_ProchainePeremptionNonPerimee() throws SQLException {
        Medicament m = creerMedicamentEnBase("Doliprane", "Paracétamol");
        Date dateLointaine = dateDansMois(12);
        Date dateProche = dateDansMois(1);
        stockDao.creer(creerStock(m, 50, 10, dateLointaine));
        stockDao.creer(creerStock(m, 30, 10, dateProche));

        List<StockResume> resumes = stockDao.listerResumes();

        assertEquals(1, resumes.size());
        assertNotNull("Prochaine péremption ne doit pas être null", resumes.get(0).getProchainePeremption());
        // La prochaine péremption doit être la date la plus proche (1 mois)
        assertTrue("Prochaine péremption doit être avant la date lointaine",
                resumes.get(0).getProchainePeremption().before(dateLointaine));
    }

    @Test
    public void testListerResumes_MedicamentSansStock() throws SQLException {
        creerMedicamentEnBase("Amoxicilline", "Amoxicilline");
        Medicament m2 = creerMedicamentEnBase("Doliprane", "Paracétamol");
        stockDao.creer(creerStock(m2, 50, 10, dateDansMois(6)));

        List<StockResume> resumes = stockDao.listerResumes();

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
        assertEquals(0, sansStock.getNombreLotsValides());
        assertNull("Pas de péremption sans lots", sansStock.getProchainePeremption());
    }

    @Test
    public void testListerResumes_TousLotsPerimes() throws SQLException {
        Medicament m = creerMedicamentEnBase("Doliprane", "Paracétamol");
        stockDao.creer(creerStock(m, 50, 10, datePassee(30)));
        stockDao.creer(creerStock(m, 30, 10, datePassee(60)));

        List<StockResume> resumes = stockDao.listerResumes();

        assertEquals(1, resumes.size());
        StockResume resume = resumes.get(0);
        assertEquals("Quantité = 0 car tous périmés", 0, resume.getQuantiteTotale());
        assertEquals("0 lots valides", 0, resume.getNombreLotsValides());
        assertEquals("2 lots au total", 2, resume.getNombreLots());
    }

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
