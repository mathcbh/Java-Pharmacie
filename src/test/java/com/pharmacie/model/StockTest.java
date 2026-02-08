package com.pharmacie.model;

import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/**
 * Tests unitaires pour le modèle Stock.
 */
public class StockTest {

    private Medicament creerMedicament() {
        Medicament m = new Medicament();
        m.setId(1);
        m.setNomCommercial("Doliprane");
        m.setPrincipeActif("Paracétamol");
        m.setFormeGalenique("Comprimé");
        m.setDosage("1000mg");
        m.setPrixPublic(3.50);
        m.setNecessiteOrdonnance(false);
        return m;
    }

    @Test
    public void testEvaluerStatutStockRupture() {
        Stock stock = new Stock(1, creerMedicament(), 0, 10, new Date());
        assertEquals(StatutStock.RUPTURE, stock.evaluerStatutStock());
    }

    @Test
    public void testEvaluerStatutStockBas() {
        Stock stock = new Stock(2, creerMedicament(), 5, 10, new Date());
        assertEquals(StatutStock.BAS, stock.evaluerStatutStock());
    }

    @Test
    public void testEvaluerStatutStockBasAuSeuil() {
        Stock stock = new Stock(3, creerMedicament(), 10, 10, new Date());
        assertEquals(StatutStock.BAS, stock.evaluerStatutStock());
    }

    @Test
    public void testEvaluerStatutStockOk() {
        Stock stock = new Stock(4, creerMedicament(), 50, 10, new Date());
        assertEquals(StatutStock.OK, stock.evaluerStatutStock());
    }

    @Test
    public void testGetDatePeremptionNullAvecConstructeurParDefaut() {
        Stock stock = new Stock();
        assertNull(stock.getDatePeremption());
    }
}
