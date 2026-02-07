package com.pharmacie.controller.service.validation;

import com.pharmacie.exception.MedicamentPerimeException;
import com.pharmacie.exception.OrdonnanceRequiseException;
import com.pharmacie.exception.StockInsuffisantException;
import com.pharmacie.model.Medicament;
import com.pharmacie.model.Stock;
import org.junit.Before;
import org.junit.Test;

import java.util.Calendar;
import java.util.Date;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests unitaires pour OrdonnanceHandler.
 */
public class OrdonnanceHandlerTest {

    private OrdonnanceHandler handler;

    @Before
    public void setUp() {
        handler = new OrdonnanceHandler();
    }

    // ==================== Tests validation ordonnance ====================

    @Test
    public void testValider_SansOrdonnanceRequise() throws StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException {
        Stock stock = creerStock("Doliprane", 100, dateDansMois(6), false);

        handler.valider(stock, 50, false);
        // Pas d'exception = succès
        assertTrue(true);
    }

    @Test
    public void testValider_OrdonnanceRequise_AvecOrdonnance() throws StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException {
        Stock stock = creerStock("Amoxicilline", 100, dateDansMois(6), true);

        handler.valider(stock, 50, true); // ordonnance fournie
        assertTrue(true);
    }

    @Test(expected = OrdonnanceRequiseException.class)
    public void testValider_OrdonnanceRequise_SansOrdonnance() throws StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException {
        Stock stock = creerStock("Amoxicilline", 100, dateDansMois(6), true);

        handler.valider(stock, 50, false); // pas d'ordonnance
    }

    @Test
    public void testValider_OrdonnanceRequise_MessageCorrect() {
        Stock stock = creerStock("Amoxicilline", 100, dateDansMois(6), true);

        try {
            handler.valider(stock, 50, false);
            fail("Devrait lever OrdonnanceRequiseException");
        } catch (OrdonnanceRequiseException e) {
            assertTrue("Le message doit contenir le nom du médicament",
                    e.getMessage().contains("Amoxicilline"));
            assertTrue("Le message doit contenir 'ordonnance'",
                    e.getMessage().contains("ordonnance"));
        } catch (Exception e) {
            fail("Mauvaise exception: " + e.getClass().getName());
        }
    }

    @Test
    public void testValider_SansOrdonnanceRequise_MaisOrdonnanceFournie() throws StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException {
        // Médicament sans ordonnance mais ordonnance fournie quand même
        Stock stock = creerStock("Doliprane", 100, dateDansMois(6), false);

        handler.valider(stock, 50, true);
        // Pas d'erreur, l'ordonnance en plus ne pose pas de problème
        assertTrue(true);
    }

    // ==================== Tests chaînage ====================

    @Test
    public void testChainage_PasseAuSuivant() throws StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException {
        Stock stock = creerStock("Doliprane", 100, dateDansMois(6), false);

        ValidationHandler suivant = new ValidationHandler() {
            @Override
            public void valider(Stock s, int q, boolean o) throws OrdonnanceRequiseException {
                throw new OrdonnanceRequiseException("Handler suivant appelé");
            }
        };
        handler.setSuivant(suivant);

        try {
            handler.valider(stock, 50, false);
            fail("Le handler suivant aurait dû être appelé");
        } catch (OrdonnanceRequiseException e) {
            assertTrue(e.getMessage().contains("Handler suivant appelé"));
        }
    }

    @Test
    public void testChainage_SansSuivant() throws StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException {
        Stock stock = creerStock("Doliprane", 100, dateDansMois(6), false);

        handler.valider(stock, 50, false);
        assertTrue(true);
    }

    @Test(expected = OrdonnanceRequiseException.class)
    public void testChainage_EchecAvantSuivant() throws StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException {
        Stock stock = creerStock("Amoxicilline", 100, dateDansMois(6), true);

        ValidationHandler suivant = new ValidationHandler() {
            @Override
            public void valider(Stock s, int q, boolean o) {
                fail("Le handler suivant ne devrait pas être appelé");
            }
        };
        handler.setSuivant(suivant);

        handler.valider(stock, 50, false);
    }

    // ==================== Tests chaîne complète ====================

    @Test
    public void testChaineComplete_ToutValide() throws StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException {
        Stock stock = creerStock("Amoxicilline", 100, dateDansMois(6), true);

        // Créer la chaîne: Stock -> Péremption -> Ordonnance
        StockHandler stockHandler = new StockHandler();
        PeremptionHandler peremptionHandler = new PeremptionHandler();
        OrdonnanceHandler ordonnanceHandler = new OrdonnanceHandler();

        stockHandler.setSuivant(peremptionHandler).setSuivant(ordonnanceHandler);

        stockHandler.valider(stock, 50, true);
        assertTrue(true);
    }

    @Test(expected = StockInsuffisantException.class)
    public void testChaineComplete_EchecStock() throws StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException {
        Stock stock = creerStock("Amoxicilline", 10, dateDansMois(6), true);

        StockHandler stockHandler = new StockHandler();
        PeremptionHandler peremptionHandler = new PeremptionHandler();
        OrdonnanceHandler ordonnanceHandler = new OrdonnanceHandler();

        stockHandler.setSuivant(peremptionHandler).setSuivant(ordonnanceHandler);

        stockHandler.valider(stock, 50, true);
    }

    @Test(expected = MedicamentPerimeException.class)
    public void testChaineComplete_EchecPeremption() throws StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException {
        Stock stock = creerStock("Amoxicilline", 100, datePassee(30), true);

        StockHandler stockHandler = new StockHandler();
        PeremptionHandler peremptionHandler = new PeremptionHandler();
        OrdonnanceHandler ordonnanceHandler = new OrdonnanceHandler();

        stockHandler.setSuivant(peremptionHandler).setSuivant(ordonnanceHandler);

        stockHandler.valider(stock, 50, true);
    }

    @Test(expected = OrdonnanceRequiseException.class)
    public void testChaineComplete_EchecOrdonnance() throws StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException {
        Stock stock = creerStock("Amoxicilline", 100, dateDansMois(6), true);

        StockHandler stockHandler = new StockHandler();
        PeremptionHandler peremptionHandler = new PeremptionHandler();
        OrdonnanceHandler ordonnanceHandler = new OrdonnanceHandler();

        stockHandler.setSuivant(peremptionHandler).setSuivant(ordonnanceHandler);

        stockHandler.valider(stock, 50, false); // pas d'ordonnance
    }

    // ==================== Méthodes utilitaires ====================

    private Stock creerStock(String nomMedicament, int quantite, Date datePeremption, boolean ordonnance) {
        Medicament medicament = new Medicament();
        medicament.setId(1);
        medicament.setNomCommercial(nomMedicament);
        medicament.setPrincipeActif("Actif");
        medicament.setFormeGalenique("Comprimé");
        medicament.setDosage("1000mg");
        medicament.setPrixPublic(3.50);
        medicament.setNecessiteOrdonnance(ordonnance);

        Stock stock = new Stock();
        stock.setId(1);
        stock.setMedicament(medicament);
        stock.setQuantite(quantite);
        stock.setSeuilMinimum(20);
        stock.setDatePeremption(datePeremption);

        return stock;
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
