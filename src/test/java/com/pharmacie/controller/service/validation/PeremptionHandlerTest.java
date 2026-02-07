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
 * Tests unitaires pour PeremptionHandler.
 */
public class PeremptionHandlerTest {

    private PeremptionHandler handler;

    @Before
    public void setUp() {
        handler = new PeremptionHandler();
    }

    // ==================== Tests validation péremption ====================

    @Test
    public void testValider_NonPerime() throws StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException {
        Stock stock = creerStock("Doliprane", 100, dateDansMois(6), false);

        handler.valider(stock, 50, false);
        // Pas d'exception = succès
        assertTrue(true);
    }

    @Test
    public void testValider_PeremptionDansPlusieurs() throws StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException {
        Stock stock = creerStock("Doliprane", 100, dateDansMois(12), false);

        handler.valider(stock, 50, false);
        assertTrue(true);
    }

    @Test
    public void testValider_PeremptionDemain() throws StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException {
        Stock stock = creerStock("Doliprane", 100, dateDansJours(1), false);

        handler.valider(stock, 50, false);
        // Encore valide car pas encore périmé
        assertTrue(true);
    }

    @Test(expected = MedicamentPerimeException.class)
    public void testValider_Perime() throws StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException {
        Stock stock = creerStock("Doliprane", 100, datePassee(30), false);

        handler.valider(stock, 50, false);
    }

    @Test(expected = MedicamentPerimeException.class)
    public void testValider_PerimeHier() throws StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException {
        Stock stock = creerStock("Doliprane", 100, datePassee(1), false);

        handler.valider(stock, 50, false);
    }

    @Test
    public void testValider_Perime_MessageCorrect() {
        Stock stock = creerStock("Amoxicilline", 100, datePassee(30), false);

        try {
            handler.valider(stock, 50, false);
            fail("Devrait lever MedicamentPerimeException");
        } catch (MedicamentPerimeException e) {
            assertTrue("Le message doit contenir le nom du médicament",
                    e.getMessage().contains("Amoxicilline"));
            assertTrue("Le message doit contenir 'périmé'",
                    e.getMessage().contains("périmé"));
        } catch (Exception e) {
            fail("Mauvaise exception: " + e.getClass().getName());
        }
    }

    // ==================== Tests chaînage ====================

    @Test
    public void testChainage_PasseAuSuivant() throws StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException {
        Stock stock = creerStock("Doliprane", 100, dateDansMois(6), false);

        ValidationHandler suivant = new ValidationHandler() {
            @Override
            public void valider(Stock s, int q, boolean o) throws MedicamentPerimeException {
                throw new MedicamentPerimeException("Handler suivant appelé");
            }
        };
        handler.setSuivant(suivant);

        try {
            handler.valider(stock, 50, false);
            fail("Le handler suivant aurait dû être appelé");
        } catch (MedicamentPerimeException e) {
            assertTrue(e.getMessage().contains("Handler suivant appelé"));
        }
    }

    @Test
    public void testChainage_SansSuivant() throws StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException {
        Stock stock = creerStock("Doliprane", 100, dateDansMois(6), false);

        handler.valider(stock, 50, false);
        assertTrue(true);
    }

    @Test(expected = MedicamentPerimeException.class)
    public void testChainage_EchecAvantSuivant() throws StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException {
        Stock stock = creerStock("Doliprane", 100, datePassee(30), false);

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

    private Date dateDansJours(int jours) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, jours);
        return cal.getTime();
    }

    private Date datePassee(int jours) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -jours);
        return cal.getTime();
    }
}
