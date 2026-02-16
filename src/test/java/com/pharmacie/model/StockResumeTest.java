package com.pharmacie.model;

import org.junit.Test;

import java.util.Calendar;
import java.util.Date;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Tests unitaires pour StockResume.
 */
public class StockResumeTest {

    @Test
    public void testEvaluerStatutStock_Rupture() {
        StockResume resume = creerResume(0, 10);

        assertEquals(StatutStock.RUPTURE, resume.evaluerStatutStock());
    }

    @Test
    public void testEvaluerStatutStock_Bas() {
        StockResume resume = creerResume(5, 10);

        assertEquals(StatutStock.BAS, resume.evaluerStatutStock());
    }

    @Test
    public void testEvaluerStatutStock_BasEgalSeuil() {
        StockResume resume = creerResume(10, 10);

        assertEquals(StatutStock.BAS, resume.evaluerStatutStock());
    }

    @Test
    public void testEvaluerStatutStock_Ok() {
        StockResume resume = creerResume(50, 10);

        assertEquals(StatutStock.OK, resume.evaluerStatutStock());
    }

    @Test
    public void testEstEnAlerte_SousLeSeuil() {
        StockResume resume = creerResume(5, 10);

        assertTrue("Doit être en alerte car 5 ≤ 10", resume.estEnAlerte());
    }

    @Test
    public void testEstEnAlerte_EgalAuSeuil() {
        StockResume resume = creerResume(10, 10);

        assertTrue("Doit être en alerte car 10 ≤ 10", resume.estEnAlerte());
    }

    @Test
    public void testEstEnAlerte_AuDessusDuSeuil() {
        StockResume resume = creerResume(50, 10);

        assertFalse("Ne doit pas être en alerte car 50 > 10", resume.estEnAlerte());
    }

    @Test
    public void testEstEnAlerte_QuantiteZero() {
        StockResume resume = creerResume(0, 10);

        assertTrue("Doit être en alerte car 0 ≤ 10", resume.estEnAlerte());
    }

    @Test
    public void testConstructeurComplet() {
        Medicament med = creerMedicament("Doliprane");
        Date peremption = dateDansMois(3);

        StockResume resume = new StockResume(med, 100, 20, 3, 2, peremption);

        assertEquals(med, resume.getMedicament());
        assertEquals(100, resume.getQuantiteTotale());
        assertEquals(20, resume.getSeuilMinimum());
        assertEquals(3, resume.getNombreLots());
        assertEquals(2, resume.getNombreLotsValides());
        assertEquals(peremption, resume.getProchainePeremption());
    }

    @Test
    public void testConstructeurDefaut_LotsInitialises() {
        StockResume resume = new StockResume();

        assertTrue("La liste de lots doit être initialisée et vide", resume.getLots().isEmpty());
    }

    private StockResume creerResume(int quantiteTotale, int seuilMinimum) {
        Medicament med = creerMedicament("Doliprane");
        StockResume resume = new StockResume();
        resume.setMedicament(med);
        resume.setQuantiteTotale(quantiteTotale);
        resume.setSeuilMinimum(seuilMinimum);
        return resume;
    }

    private Medicament creerMedicament(String nom) {
        return new Medicament(1, nom, "Paracétamol", "Comprimé", "1000mg", 3.50, false);
    }

    private Date dateDansMois(int mois) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MONTH, mois);
        return cal.getTime();
    }
}
