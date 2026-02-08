package com.pharmacie.model;

import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

/**
 * Tests unitaires pour le modèle Commande.
 */
public class CommandeTest {

    private Fournisseur creerFournisseur() {
        Fournisseur f = new Fournisseur();
        f.setId(1);
        f.setNom("PharmaDistrib");
        f.setContact("contact@pharmadistrib.fr");
        f.setAdresse("1 rue de la Santé, Paris");
        return f;
    }

    @Test
    public void testGetDateCommandeNullAvecConstructeurParDefaut() {
        Commande commande = new Commande();
        assertNull(commande.getDateCommande());
    }

    @Test
    public void testGetDateReceptionNullAvecConstructeurParDefaut() {
        Commande commande = new Commande();
        assertNull(commande.getDateReception());
    }

    @Test
    public void testSetDateCommandePuisGet() {
        Commande commande = new Commande();
        Date now = new Date();
        commande.setDateCommande(now);
        assertNotNull(commande.getDateCommande());
        assertEquals(now.getTime(), commande.getDateCommande().getTime());
    }

    @Test
    public void testConstructeurComplet() {
        Date dateCmd = new Date();
        Commande commande = new Commande(1, creerFournisseur(), dateCmd, null, "EN_COURS");
        assertEquals(dateCmd.getTime(), commande.getDateCommande().getTime());
        assertNull(commande.getDateReception());
        assertEquals("EN_COURS", commande.getStatut());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetDateCommandeNull() {
        Commande commande = new Commande();
        commande.setDateCommande(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetStatutInvalide() {
        Commande commande = new Commande();
        commande.setStatut("INVALIDE");
    }
}
