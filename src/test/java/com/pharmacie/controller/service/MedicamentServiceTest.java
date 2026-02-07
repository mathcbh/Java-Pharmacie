package com.pharmacie.controller.service;

import com.pharmacie.exception.DroitsInsuffisantsException;
import com.pharmacie.exception.EnregistrementsLiesException;
import com.pharmacie.model.Medicament;
import com.pharmacie.model.Stock;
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
 * Tests unitaires pour MedicamentService.
 */
public class MedicamentServiceTest extends BaseServiceTest {

    private MedicamentService service;
    private MedicamentDao medicamentDao;
    private StockDao stockDao;

    @Override
    public void setUp() throws Exception {
        super.setUp();
        service = new MedicamentService();
        medicamentDao = new MedicamentDao();
        stockDao = new StockDao();
    }

    // ==================== Tests créer médicament ====================

    @Test
    public void testCreerMedicament_Pharmacien() throws SQLException, DroitsInsuffisantsException {
        connecterPharmacien();
        Medicament medicament = creerMedicament("Doliprane", "Paracétamol", 3.50, false);

        boolean resultat = service.creerMedicament(medicament);

        assertTrue("Le pharmacien doit pouvoir créer un médicament", resultat);
        assertNotNull(medicament.getId());
    }

    @Test(expected = DroitsInsuffisantsException.class)
    public void testCreerMedicament_Preparateur() throws SQLException, DroitsInsuffisantsException {
        connecterPreparateur();
        Medicament medicament = creerMedicament("Doliprane", "Paracétamol", 3.50, false);

        service.creerMedicament(medicament);
    }

    @Test(expected = DroitsInsuffisantsException.class)
    public void testCreerMedicament_NonConnecte() throws SQLException, DroitsInsuffisantsException {
        // Pas de connexion
        Medicament medicament = creerMedicament("Doliprane", "Paracétamol", 3.50, false);

        service.creerMedicament(medicament);
    }

    // ==================== Tests modifier médicament ====================

    @Test
    public void testModifierMedicament_Pharmacien() throws SQLException, DroitsInsuffisantsException {
        connecterPharmacien();
        Medicament medicament = creerMedicament("Doliprane", "Paracétamol", 3.50, false);
        medicamentDao.create(medicament);

        medicament.setNomCommercial("Doliprane Forte");
        medicament.setPrixPublic(4.50);
        boolean resultat = service.modifierMedicament(medicament);

        assertTrue(resultat);
        Medicament mis_a_jour = medicamentDao.findById(medicament.getId());
        assertEquals("Doliprane Forte", mis_a_jour.getNomCommercial());
    }

    @Test(expected = DroitsInsuffisantsException.class)
    public void testModifierMedicament_Preparateur() throws SQLException, DroitsInsuffisantsException {
        // Créer d'abord en tant que pharmacien
        connecterPharmacien();
        Medicament medicament = creerMedicament("Doliprane", "Paracétamol", 3.50, false);
        medicamentDao.create(medicament);

        // Puis tenter de modifier en tant que préparateur
        deconnecter();
        connecterPreparateur();
        service.modifierMedicament(medicament);
    }

    // ==================== Tests supprimer médicament ====================

    @Test
    public void testSupprimerMedicament_SansLiens() throws SQLException, DroitsInsuffisantsException, EnregistrementsLiesException {
        connecterPharmacien();
        Medicament medicament = creerMedicament("Doliprane", "Paracétamol", 3.50, false);
        medicamentDao.create(medicament);

        boolean resultat = service.supprimerMedicament(medicament.getId());

        assertTrue(resultat);
        assertNull(medicamentDao.findById(medicament.getId()));
    }

    @Test(expected = EnregistrementsLiesException.class)
    public void testSupprimerMedicament_AvecStock() throws SQLException, DroitsInsuffisantsException, EnregistrementsLiesException {
        connecterPharmacien();
        Medicament medicament = creerMedicament("Doliprane", "Paracétamol", 3.50, false);
        medicamentDao.create(medicament);

        // Créer un stock lié
        Stock stock = new Stock();
        stock.setMedicament(medicament);
        stock.setQuantite(100);
        stock.setSeuilMinimum(20);
        stock.setDatePeremption(dateDansMois(6));
        stockDao.create(stock);

        service.supprimerMedicament(medicament.getId());
    }

    @Test(expected = DroitsInsuffisantsException.class)
    public void testSupprimerMedicament_Preparateur() throws SQLException, DroitsInsuffisantsException, EnregistrementsLiesException {
        connecterPharmacien();
        Medicament medicament = creerMedicament("Doliprane", "Paracétamol", 3.50, false);
        medicamentDao.create(medicament);

        deconnecter();
        connecterPreparateur();
        service.supprimerMedicament(medicament.getId());
    }

    // ==================== Tests lister médicaments ====================

    @Test
    public void testListerMedicaments_TousUtilisateurs() throws SQLException {
        // Les deux rôles peuvent lister (pas de connexion requise)
        medicamentDao.create(creerMedicament("Doliprane", "Paracétamol", 3.50, false));
        medicamentDao.create(creerMedicament("Ibuprofène", "Ibuprofène", 4.20, false));

        List<Medicament> liste = service.listerMedicaments();

        assertEquals(2, liste.size());
    }

    @Test
    public void testTrouverMedicamentParId() throws SQLException {
        Medicament medicament = creerMedicament("Doliprane", "Paracétamol", 3.50, false);
        medicamentDao.create(medicament);

        Medicament trouve = service.trouverMedicamentParId(medicament.getId());

        assertNotNull(trouve);
        assertEquals("Doliprane", trouve.getNomCommercial());
    }

    @Test
    public void testTrouverMedicamentParId_Inexistant() throws SQLException {
        Medicament trouve = service.trouverMedicamentParId(999);

        assertNull(trouve);
    }

    // ==================== Méthodes utilitaires ====================

    private Medicament creerMedicament(String nom, String principeActif, double prix, boolean ordonnance) {
        Medicament m = new Medicament();
        m.setNomCommercial(nom);
        m.setPrincipeActif(principeActif);
        m.setFormeGalenique("Comprimé");
        m.setDosage("1000mg");
        m.setPrixPublic(prix);
        m.setNecessiteOrdonnance(ordonnance);
        return m;
    }

    private Date dateDansMois(int mois) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MONTH, mois);
        return cal.getTime();
    }
}
