package com.pharmacie.model;

import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

/**
 * Tests unitaires pour le modèle Vente.
 */
public class VenteTest {

    @Test
    public void testGetDateHeureNullAvecConstructeurParDefaut() {
        Vente vente = new Vente();
        assertNull(vente.getDateHeure());
    }

    @Test
    public void testSetDateHeurePuisGet() {
        Vente vente = new Vente();
        Date now = new Date();
        vente.setDateHeure(now);
        assertNotNull(vente.getDateHeure());
        assertEquals(now.getTime(), vente.getDateHeure().getTime());
    }

    @Test
    public void testConstructeurComplet() {
        Date now = new Date();
        Vente vente = new Vente(1, now, 42.50, true);
        assertEquals(now.getTime(), vente.getDateHeure().getTime());
        assertEquals(42.50, vente.getMontantTotal(), 0.001);
        assertEquals(true, vente.isSurOrdonnance());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetDateHeureNull() {
        Vente vente = new Vente();
        vente.setDateHeure(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetMontantTotalNegatif() {
        Vente vente = new Vente();
        vente.setMontantTotal(-1.0);
    }
}
