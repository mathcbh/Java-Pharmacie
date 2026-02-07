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
 * Tests unitaires pour StockHandler.
 */
public class StockHandlerTest {

    private StockHandler handler;

    @Before
    public void setUp() {
        handler = new StockHandler();
    }

    // ==================== Tests validation stock ====================

    @Test
    public void testValider_StockSuffisant() throws StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException {
        Stock stock = creerStock("Doliprane", 100, dateDansMois(6), false);

        handler.valider(stock, 50, false);
        // Pas d'exception = succès
        assertTrue(true);
    }

    @Test
    public void testValider_StockExact() throws StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException {
        Stock stock = creerStock("Doliprane", 50, dateDansMois(6), false);

        handler.valider(stock, 50, false);
        // Pas d'exception = succès
        assertTrue(true);
    }

    @Test(expected = StockInsuffisantException.class)
    public void testValider_StockInsuffisant() throws StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException {
        Stock stock = creerStock("Doliprane", 10, dateDansMois(6), false);

        handler.valider(stock, 50, false);
    }

    @Test
    public void testValider_StockInsuffisant_MessageCorrect() {
        Stock stock = creerStock("Doliprane", 10, dateDansMois(6), false);

        try {
            handler.valider(stock, 50, false);
            fail("Devrait lever StockInsuffisantException");
        } catch (StockInsuffisantException e) {
            assertTrue("Le message doit contenir le nom du médicament",
                    e.getMessage().contains("Doliprane"));
            assertTrue("Le message doit contenir la quantité disponible",
                    e.getMessage().contains("10"));
            assertTrue("Le message doit contenir la quantité demandée",
                    e.getMessage().contains("50"));
        } catch (Exception e) {
            fail("Mauvaise exception: " + e.getClass().getName());
        }
    }

    @Test(expected = StockInsuffisantException.class)
    public void testValider_StockZero() throws StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException {
        Stock stock = creerStock("Doliprane", 0, dateDansMois(6), false);

        handler.valider(stock, 1, false);
    }

    // ==================== Tests chaînage ====================

    @Test
    public void testChainage_PasseAuSuivant() throws StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException {
        Stock stock = creerStock("Doliprane", 100, dateDansMois(6), false);

        // Créer un handler suivant qui lève une exception pour vérifier qu'il est appelé
        ValidationHandler suivant = new ValidationHandler() {
            @Override
            public void valider(Stock s, int q, boolean o) throws StockInsuffisantException {
                throw new StockInsuffisantException("Handler suivant appelé");
            }
        };
        handler.setSuivant(suivant);

        try {
            handler.valider(stock, 50, false);
            fail("Le handler suivant aurait dû être appelé");
        } catch (StockInsuffisantException e) {
            assertTrue(e.getMessage().contains("Handler suivant appelé"));
        }
    }

    @Test
    public void testChainage_SansSuivant() throws StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException {
        Stock stock = creerStock("Doliprane", 100, dateDansMois(6), false);

        // Pas de suivant défini
        handler.valider(stock, 50, false);
        // Pas d'exception = succès
        assertTrue(true);
    }

    @Test(expected = StockInsuffisantException.class)
    public void testChainage_EchecAvantSuivant() throws StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException {
        Stock stock = creerStock("Doliprane", 10, dateDansMois(6), false);

        // Le suivant ne devrait jamais être appelé car le stock est insuffisant
        ValidationHandler suivant = new ValidationHandler() {
            @Override
            public void valider(Stock s, int q, boolean o) {
                fail("Le handler suivant ne devrait pas être appelé");
            }
        };
        handler.setSuivant(suivant);

        handler.valider(stock, 50, false);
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
}
