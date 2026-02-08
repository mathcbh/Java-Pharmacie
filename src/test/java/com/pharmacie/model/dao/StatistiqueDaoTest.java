package com.pharmacie.model.dao;

import org.junit.Test;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Tests unitaires pour StatistiqueDao.
 */
public class StatistiqueDaoTest extends BaseDaoTest {

    private StatistiqueDao dao;
    private MedicamentDao medicamentDao;

    @Override
    public void setUp() throws Exception {
        super.setUp();
        dao = new StatistiqueDao();
        medicamentDao = new MedicamentDao();
    }

    // ==================== Tests compterMedicaments ====================

    @Test
    public void testCompterMedicaments_BaseVide() throws SQLException {
        int count = dao.compterMedicaments();

        assertEquals("Doit retourner 0 si aucun médicament", 0, count);
    }

    @Test
    public void testCompterMedicaments_AvecDonnees() throws SQLException {
        insererMedicament("Doliprane", "Paracétamol", "Comprimé", "1000mg", 3.50);
        insererMedicament("Ibuprofène", "Ibuprofène", "Gélule", "400mg", 4.20);
        insererMedicament("Aspirine", "Acide acétylsalicylique", "Comprimé", "500mg", 2.80);

        int count = dao.compterMedicaments();

        assertEquals("Doit retourner 3", 3, count);
    }

    // ==================== Tests chiffreAffairesDuJour ====================

    @Test
    public void testChiffreAffairesDuJour_SansVentes() throws SQLException {
        double ca = dao.chiffreAffairesDuJour();

        assertEquals("Doit retourner 0.0 sans ventes", 0.0, ca, 0.001);
    }

    @Test
    public void testChiffreAffairesDuJour_AvecVentes() throws SQLException {
        insererVenteAujourdhui(25.50);
        insererVenteAujourdhui(30.00);

        double ca = dao.chiffreAffairesDuJour();

        assertEquals("Doit additionner les montants du jour", 55.50, ca, 0.001);
    }

    @Test
    public void testChiffreAffairesDuJour_IgnoreVentesAnciennes() throws SQLException {
        insererVenteAujourdhui(25.50);
        insererVenteAvecDate("2024-01-15 10:00:00", 100.00);

        double ca = dao.chiffreAffairesDuJour();

        assertEquals("Doit ignorer les ventes anciennes", 25.50, ca, 0.001);
    }

    // ==================== Tests chiffreAffairesParJour ====================

    @Test
    public void testChiffreAffairesParJour_SansDonnees() throws SQLException {
        Map<String, Double> resultats = dao.chiffreAffairesParJour("-6 days");

        assertNotNull(resultats);
        assertTrue("Doit retourner une map vide", resultats.isEmpty());
    }

    @Test
    public void testChiffreAffairesParJour_AvecDonnees() throws SQLException {
        insererVenteAujourdhui(25.50);
        insererVenteAujourdhui(14.50);

        Map<String, Double> resultats = dao.chiffreAffairesParJour("-6 days");

        assertNotNull(resultats);
        assertFalse("Doit avoir au moins un jour", resultats.isEmpty());

        // Vérifier le total du jour courant
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String aujourdhui = sdf.format(new Date());
        assertTrue("Doit contenir la date du jour", resultats.containsKey(aujourdhui));
        assertEquals("Montant du jour doit être 40.00", 40.00, resultats.get(aujourdhui), 0.001);
    }

    // ==================== Tests topMedicamentsVendus ====================

    @Test
    public void testTopMedicamentsVendus_SansDonnees() throws SQLException {
        LinkedHashMap<String, Double> resultats = dao.topMedicamentsVendus(5);

        assertNotNull(resultats);
        assertTrue("Doit retourner une map vide", resultats.isEmpty());
    }

    @Test
    public void testTopMedicamentsVendus_AvecDonnees() throws SQLException {
        int medId1 = insererMedicament("Doliprane", "Paracétamol", "Comprimé", "1000mg", 3.50);
        int medId2 = insererMedicament("Ibuprofène", "Ibuprofène", "Gélule", "400mg", 4.20);

        int venteId = insererVenteEtRetournerId(50.00);
        insererLigneVente(venteId, medId1, 10, 3.50, 35.00);
        insererLigneVente(venteId, medId2, 5, 4.20, 21.00);

        LinkedHashMap<String, Double> resultats = dao.topMedicamentsVendus(5);

        assertEquals("Doit avoir 2 médicaments", 2, resultats.size());
        // Le premier doit être Doliprane (quantité 10 > 5)
        String premierNom = resultats.keySet().iterator().next();
        assertEquals("Le plus vendu doit être Doliprane", "Doliprane", premierNom);
    }

    @Test
    public void testTopMedicamentsVendus_LimitRespectee() throws SQLException {
        int medId1 = insererMedicament("Doliprane", "Paracétamol", "Comprimé", "1000mg", 3.50);
        int medId2 = insererMedicament("Ibuprofène", "Ibuprofène", "Gélule", "400mg", 4.20);
        int medId3 = insererMedicament("Aspirine", "AAS", "Comprimé", "500mg", 2.80);

        int venteId = insererVenteEtRetournerId(50.00);
        insererLigneVente(venteId, medId1, 10, 3.50, 35.00);
        insererLigneVente(venteId, medId2, 5, 4.20, 21.00);
        insererLigneVente(venteId, medId3, 3, 2.80, 8.40);

        LinkedHashMap<String, Double> resultats = dao.topMedicamentsVendus(2);

        assertEquals("Doit respecter la limite de 2", 2, resultats.size());
    }

    // ==================== Tests stockParFormeGalenique ====================

    @Test
    public void testStockParFormeGalenique_SansDonnees() throws SQLException {
        LinkedHashMap<String, Double> resultats = dao.stockParFormeGalenique();

        assertNotNull(resultats);
        assertTrue("Doit retourner une map vide", resultats.isEmpty());
    }

    @Test
    public void testStockParFormeGalenique_AvecDonnees() throws SQLException {
        int medId1 = insererMedicament("Doliprane", "Paracétamol", "Comprimé", "1000mg", 3.50);
        int medId2 = insererMedicament("Ibuprofène", "Ibuprofène", "Comprimé", "400mg", 4.20);
        int medId3 = insererMedicament("Sirop X", "Dextrométhorphane", "Sirop", "15mg/5ml", 6.00);

        insererStock(medId1, 50, "2027-12-31");
        insererStock(medId2, 30, "2027-12-31");
        insererStock(medId3, 20, "2027-12-31");

        LinkedHashMap<String, Double> resultats = dao.stockParFormeGalenique();

        assertEquals("Doit avoir 2 formes galéniques", 2, resultats.size());
        // Comprimé (50+30=80) doit être en premier (plus de stock)
        String premiereForme = resultats.keySet().iterator().next();
        assertEquals("Comprimé doit être en premier", "Comprimé", premiereForme);
        assertEquals("Comprimé doit avoir 80 unités", 80.0, resultats.get("Comprimé"), 0.001);
    }

    // ==================== Tests topStockMedicaments ====================

    @Test
    public void testTopStockMedicaments_SansDonnees() throws SQLException {
        LinkedHashMap<String, Double> resultats = dao.topStockMedicaments(5);

        assertNotNull(resultats);
        assertTrue("Doit retourner une map vide", resultats.isEmpty());
    }

    @Test
    public void testTopStockMedicaments_AvecDonnees() throws SQLException {
        int medId1 = insererMedicament("Doliprane", "Paracétamol", "Comprimé", "1000mg", 3.50);
        int medId2 = insererMedicament("Ibuprofène", "Ibuprofène", "Gélule", "400mg", 4.20);

        insererStock(medId1, 100, "2027-12-31");
        insererStock(medId2, 50, "2027-12-31");

        LinkedHashMap<String, Double> resultats = dao.topStockMedicaments(5);

        assertEquals("Doit avoir 2 médicaments", 2, resultats.size());
        // Le premier doit être Doliprane 1000mg (quantité 100)
        String premierNom = resultats.keySet().iterator().next();
        assertEquals("Doliprane 1000mg", premierNom);
    }

    @Test
    public void testTopStockMedicaments_LimitRespectee() throws SQLException {
        int medId1 = insererMedicament("Doliprane", "Paracétamol", "Comprimé", "1000mg", 3.50);
        int medId2 = insererMedicament("Ibuprofène", "Ibuprofène", "Gélule", "400mg", 4.20);
        int medId3 = insererMedicament("Aspirine", "AAS", "Comprimé", "500mg", 2.80);

        insererStock(medId1, 100, "2027-12-31");
        insererStock(medId2, 50, "2027-12-31");
        insererStock(medId3, 25, "2027-12-31");

        LinkedHashMap<String, Double> resultats = dao.topStockMedicaments(2);

        assertEquals("Doit respecter la limite de 2", 2, resultats.size());
    }

    // ==================== Méthodes utilitaires ====================

    private int insererMedicament(String nom, String principeActif, String forme,
                                   String dosage, double prix) throws SQLException {
        String sql = "INSERT INTO medicament (nom_commercial, principe_actif, forme_galenique, dosage, prix_public, necessite_ordonnance) " +
                "VALUES (?, ?, ?, ?, ?, 0)";
        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setString(1, nom);
            stmt.setString(2, principeActif);
            stmt.setString(3, forme);
            stmt.setString(4, dosage);
            stmt.setDouble(5, prix);
            stmt.executeUpdate();
        }
        try (PreparedStatement stmt = connexion.prepareStatement("SELECT last_insert_rowid()")) {
            return stmt.executeQuery().getInt(1);
        }
    }

    private void insererStock(int medicamentId, int quantite, String datePeremption) throws SQLException {
        String sql = "INSERT INTO stock (medicament_id, quantite, seuil_minimum, date_peremption) VALUES (?, ?, 10, ?)";
        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setInt(1, medicamentId);
            stmt.setInt(2, quantite);
            stmt.setString(3, datePeremption);
            stmt.executeUpdate();
        }
    }

    private void insererVenteAujourdhui(double montant) throws SQLException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String dateStr = sdf.format(new Date());
        insererVenteAvecDate(dateStr, montant);
    }

    private void insererVenteAvecDate(String dateHeure, double montant) throws SQLException {
        String sql = "INSERT INTO vente (date_heure, montant_total, sur_ordonnance) VALUES (?, ?, 0)";
        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setString(1, dateHeure);
            stmt.setDouble(2, montant);
            stmt.executeUpdate();
        }
    }

    private int insererVenteEtRetournerId(double montant) throws SQLException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String dateStr = sdf.format(new Date());
        String sql = "INSERT INTO vente (date_heure, montant_total, sur_ordonnance) VALUES (?, ?, 0)";
        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setString(1, dateStr);
            stmt.setDouble(2, montant);
            stmt.executeUpdate();
        }
        try (PreparedStatement stmt = connexion.prepareStatement("SELECT last_insert_rowid()")) {
            return stmt.executeQuery().getInt(1);
        }
    }

    private void insererLigneVente(int venteId, int medicamentId, int quantite,
                                    double prixUnitaire, double sousTotal) throws SQLException {
        String sql = "INSERT INTO ligne_vente (vente_id, medicament_id, quantite, prix_unitaire, sous_total) " +
                "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setInt(1, venteId);
            stmt.setInt(2, medicamentId);
            stmt.setInt(3, quantite);
            stmt.setDouble(4, prixUnitaire);
            stmt.setDouble(5, sousTotal);
            stmt.executeUpdate();
        }
    }

}
