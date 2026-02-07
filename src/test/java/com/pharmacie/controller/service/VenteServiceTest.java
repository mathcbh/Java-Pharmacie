package com.pharmacie.controller.service;

import com.pharmacie.controller.service.dto.LigneVenteDto;
import com.pharmacie.controller.service.dto.VenteResultat;
import com.pharmacie.exception.AuthentificationException;
import com.pharmacie.exception.MedicamentPerimeException;
import com.pharmacie.exception.OrdonnanceRequiseException;
import com.pharmacie.exception.StockInsuffisantException;
import com.pharmacie.model.LigneVente;
import com.pharmacie.model.Medicament;
import com.pharmacie.model.Stock;
import com.pharmacie.model.Vente;
import com.pharmacie.model.dao.MedicamentDao;
import com.pharmacie.model.dao.StockDao;
import org.junit.Test;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Tests unitaires pour VenteService.
 */
public class VenteServiceTest extends BaseServiceTest {

    private VenteService service;
    private MedicamentDao medicamentDao;
    private StockDao stockDao;

    @Override
    public void setUp() throws Exception {
        super.setUp();
        connecterPharmacien();
        service = new VenteService();
        medicamentDao = new MedicamentDao();
        stockDao = new StockDao();
    }

    // ==================== Tests validation panier ====================

    @Test
    public void testValiderPanier_Success() throws SQLException, StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException {
        Medicament medicament = creerMedicamentAvecStock("Doliprane", "Paracétamol", 3.50, false, 100);

        List<LigneVenteDto> lignes = new ArrayList<LigneVenteDto>();
        lignes.add(new LigneVenteDto(medicament, 5, 3.50));

        service.validerPanier(lignes, false);
        // Pas d'exception = succès
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValiderPanier_PanierVide() throws SQLException, StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException {
        service.validerPanier(new ArrayList<LigneVenteDto>(), false);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValiderPanier_PanierNull() throws SQLException, StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException {
        service.validerPanier(null, false);
    }

    @Test(expected = StockInsuffisantException.class)
    public void testValiderPanier_StockInsuffisant() throws SQLException, StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException {
        Medicament medicament = creerMedicamentAvecStock("Doliprane", "Paracétamol", 3.50, false, 10);

        List<LigneVenteDto> lignes = new ArrayList<LigneVenteDto>();
        lignes.add(new LigneVenteDto(medicament, 20, 3.50)); // Demande 20, stock 10

        service.validerPanier(lignes, false);
    }

    @Test(expected = OrdonnanceRequiseException.class)
    public void testValiderPanier_OrdonnanceRequise() throws SQLException, StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException {
        Medicament medicament = creerMedicamentAvecStock("Amoxicilline", "Amoxicilline", 8.50, true, 100);

        List<LigneVenteDto> lignes = new ArrayList<LigneVenteDto>();
        lignes.add(new LigneVenteDto(medicament, 5, 8.50));

        service.validerPanier(lignes, false); // surOrdonnance = false
    }

    @Test
    public void testValiderPanier_AvecOrdonnance() throws SQLException, StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException {
        Medicament medicament = creerMedicamentAvecStock("Amoxicilline", "Amoxicilline", 8.50, true, 100);

        List<LigneVenteDto> lignes = new ArrayList<LigneVenteDto>();
        lignes.add(new LigneVenteDto(medicament, 5, 8.50));

        service.validerPanier(lignes, true); // surOrdonnance = true
    }

    @Test(expected = MedicamentPerimeException.class)
    public void testValiderPanier_MedicamentPerime() throws SQLException, StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException {
        // Créer médicament avec stock périmé uniquement
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol", 3.50, false);
        Stock stockPerime = new Stock();
        stockPerime.setMedicament(medicament);
        stockPerime.setQuantite(100);
        stockPerime.setSeuilMinimum(20);
        stockPerime.setDatePeremption(datePassee(30)); // Périmé
        stockDao.create(stockPerime);

        List<LigneVenteDto> lignes = new ArrayList<LigneVenteDto>();
        lignes.add(new LigneVenteDto(medicament, 5, 3.50));

        service.validerPanier(lignes, false);
    }

    // ==================== Tests création vente ====================

    @Test(expected = AuthentificationException.class)
    public void testCreerVente_NonConnecte() throws SQLException, StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException, AuthentificationException {
        Medicament medicament = creerMedicamentAvecStock("Doliprane", "Paracétamol", 3.50, false, 100);

        deconnecter();

        List<LigneVenteDto> lignes = new ArrayList<LigneVenteDto>();
        lignes.add(new LigneVenteDto(medicament, 5, 3.50));

        service.creerVente(lignes, false);
    }

    @Test
    public void testCreerVente_Success() throws SQLException, StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException, AuthentificationException {
        Medicament medicament = creerMedicamentAvecStock("Doliprane", "Paracétamol", 3.50, false, 100);

        List<LigneVenteDto> lignes = new ArrayList<LigneVenteDto>();
        lignes.add(new LigneVenteDto(medicament, 5, 3.50));

        VenteResultat resultat = service.creerVente(lignes, false);

        assertNotNull(resultat);
        assertNotNull(resultat.getVente());
        assertEquals(17.50, resultat.getVente().getMontantTotal(), 0.001);
        assertFalse(resultat.getVente().isSurOrdonnance());
    }

    @Test
    public void testCreerVente_AvecOrdonnance() throws SQLException, StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException, AuthentificationException {
        Medicament medicament = creerMedicamentAvecStock("Amoxicilline", "Amoxicilline", 8.50, true, 100);

        List<LigneVenteDto> lignes = new ArrayList<LigneVenteDto>();
        lignes.add(new LigneVenteDto(medicament, 2, 8.50));

        VenteResultat resultat = service.creerVente(lignes, true);

        assertNotNull(resultat);
        assertTrue(resultat.getVente().isSurOrdonnance());
    }

    @Test
    public void testCreerVente_DecrementerStock() throws SQLException, StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException, AuthentificationException {
        Medicament medicament = creerMedicamentAvecStock("Doliprane", "Paracétamol", 3.50, false, 100);

        List<LigneVenteDto> lignes = new ArrayList<LigneVenteDto>();
        lignes.add(new LigneVenteDto(medicament, 30, 3.50));

        service.creerVente(lignes, false);

        // Vérifier que le stock a été décrémenté
        int quantiteRestante = stockDao.getQuantiteTotaleDisponible(medicament.getId());
        assertEquals(70, quantiteRestante);
    }

    @Test
    public void testCreerVente_AlerteStockBas() throws SQLException, StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException, AuthentificationException {
        // Créer un stock qui passera sous le seuil après la vente
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol", 3.50, false);
        Stock stock = new Stock();
        stock.setMedicament(medicament);
        stock.setQuantite(30); // Quantité initiale
        stock.setSeuilMinimum(20); // Seuil d'alerte
        stock.setDatePeremption(dateDansMois(6));
        stockDao.create(stock);

        List<LigneVenteDto> lignes = new ArrayList<LigneVenteDto>();
        lignes.add(new LigneVenteDto(medicament, 15, 3.50)); // Après vente: 30-15=15 < 20

        VenteResultat resultat = service.creerVente(lignes, false);

        assertTrue("Doit avoir une alerte stock bas", resultat.hasAlertes());
        assertEquals(1, resultat.getAlertesStockBas().size());
    }

    @Test
    public void testCreerVente_PlusieursLignes() throws SQLException, StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException, AuthentificationException {
        Medicament m1 = creerMedicamentAvecStock("Doliprane", "Paracétamol", 3.50, false, 100);
        Medicament m2 = creerMedicamentAvecStock("Ibuprofène", "Ibuprofène", 4.20, false, 50);

        List<LigneVenteDto> lignes = new ArrayList<LigneVenteDto>();
        lignes.add(new LigneVenteDto(m1, 5, 3.50));  // 17.50
        lignes.add(new LigneVenteDto(m2, 3, 4.20));  // 12.60

        VenteResultat resultat = service.creerVente(lignes, false);

        assertEquals(30.10, resultat.getVente().getMontantTotal(), 0.001);
    }

    // ==================== Tests lister ventes ====================

    @Test
    public void testListerVentes() throws SQLException, StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException, AuthentificationException {
        Medicament medicament = creerMedicamentAvecStock("Doliprane", "Paracétamol", 3.50, false, 100);

        List<LigneVenteDto> lignes = new ArrayList<LigneVenteDto>();
        lignes.add(new LigneVenteDto(medicament, 5, 3.50));

        service.creerVente(lignes, false);
        service.creerVente(lignes, false);

        List<Vente> ventes = service.listerVentes();
        assertEquals(2, ventes.size());
    }

    @Test
    public void testListerLignesVente() throws SQLException, StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException, AuthentificationException {
        Medicament m1 = creerMedicamentAvecStock("Doliprane", "Paracétamol", 3.50, false, 100);
        Medicament m2 = creerMedicamentAvecStock("Ibuprofène", "Ibuprofène", 4.20, false, 50);

        List<LigneVenteDto> lignes = new ArrayList<LigneVenteDto>();
        lignes.add(new LigneVenteDto(m1, 5, 3.50));
        lignes.add(new LigneVenteDto(m2, 3, 4.20));

        VenteResultat resultat = service.creerVente(lignes, false);

        List<LigneVente> lignesVente = service.listerLignesVente(resultat.getVente().getId());
        assertEquals(2, lignesVente.size());
    }

    // ==================== Méthodes utilitaires ====================

    private Medicament creerMedicamentEnBase(String nom, String principeActif, double prix, boolean ordonnance) throws SQLException {
        Medicament m = new Medicament();
        m.setNomCommercial(nom);
        m.setPrincipeActif(principeActif);
        m.setFormeGalenique("Comprimé");
        m.setDosage("1000mg");
        m.setPrixPublic(prix);
        m.setNecessiteOrdonnance(ordonnance);
        medicamentDao.create(m);
        return m;
    }

    private Medicament creerMedicamentAvecStock(String nom, String principeActif, double prix, boolean ordonnance, int quantiteStock) throws SQLException {
        Medicament medicament = creerMedicamentEnBase(nom, principeActif, prix, ordonnance);

        Stock stock = new Stock();
        stock.setMedicament(medicament);
        stock.setQuantite(quantiteStock);
        stock.setSeuilMinimum(20);
        stock.setDatePeremption(dateDansMois(6));
        stockDao.create(stock);

        return medicament;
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
