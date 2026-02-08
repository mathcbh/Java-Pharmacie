package com.pharmacie.util;

import org.mindrot.jbcrypt.BCrypt;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Initialise la base de données au démarrage de l'application.
 */
public class DatabaseInitializer {

    private static final Logger LOGGER = Logger.getLogger(DatabaseInitializer.class.getName());

    /**
     * Initialise la base de données (schéma + données de test).
     */
    public static void initialiser() {
        try {
            Connection connexion = DatabaseConnection.getInstance().getConnexion();

            if (baseDeDonneesVide(connexion)) {
                LOGGER.info("Initialisation de la base de données...");
                creerSchema(connexion);
                insererDonneesTest(connexion);
                LOGGER.info("Base de données initialisée avec succès!");
            } else {
                LOGGER.info("Base de données déjà initialisée.");
            }

        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Erreur lors de l'initialisation de la base de données", e);
        }
    }

    /**
     * Vérifie si la base de données est vide.
     */
    private static boolean baseDeDonneesVide(Connection connexion) {
        try (Statement stmt = connexion.createStatement()) {
            stmt.executeQuery("SELECT 1 FROM utilisateur LIMIT 1");
            return false;
        } catch (Exception e) {
            return true;
        }
    }

    /**
     * Crée le schéma de la base de données.
     */
    private static void creerSchema(Connection connexion) throws Exception {
        InputStream is = DatabaseInitializer.class.getResourceAsStream("/schema.sql");

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
            StringBuilder sql = new StringBuilder();
            String ligne;

            while ((ligne = reader.readLine()) != null) {
                sql.append(ligne).append("\n");
            }

            try (Statement stmt = connexion.createStatement()) {
                String[] requetes = sql.toString().split(";");

                for (String requete : requetes) {
                    String requeteTrim = requete.trim();
                    if (!requeteTrim.isEmpty()) {
                        stmt.execute(requeteTrim);
                    }
                }
            }
        }

        LOGGER.info("Schéma créé avec succès.");
    }

    /**
     * Insère les données de test via PreparedStatement.
     */
    private static void insererDonneesTest(Connection connexion) throws Exception {
        String hashAdmin = BCrypt.hashpw("admin123", BCrypt.gensalt());
        String hashPrep = BCrypt.hashpw("prep123", BCrypt.gensalt());

        // Utilisateurs
        String sqlUtilisateur = "INSERT INTO utilisateur (login, password_hash, nom, prenom, role) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connexion.prepareStatement(sqlUtilisateur)) {
            ps.setString(1, "admin");
            ps.setString(2, hashAdmin);
            ps.setString(3, "Dupont");
            ps.setString(4, "Jean");
            ps.setString(5, "PHARMACIEN");
            ps.executeUpdate();

            ps.setString(1, "preparateur");
            ps.setString(2, hashPrep);
            ps.setString(3, "Martin");
            ps.setString(4, "Marie");
            ps.setString(5, "PREPARATEUR");
            ps.executeUpdate();
        }

        // Fournisseurs
        String sqlFournisseur = "INSERT INTO fournisseur (nom, contact, adresse) VALUES (?, ?, ?)";
        try (PreparedStatement ps = connexion.prepareStatement(sqlFournisseur)) {
            ps.setString(1, "Pharmafrance");
            ps.setString(2, "01.23.45.67.89");
            ps.setString(3, "12 rue de la Santé, Paris");
            ps.executeUpdate();

            ps.setString(1, "MediSupply");
            ps.setString(2, "01.98.76.54.32");
            ps.setString(3, "45 avenue des Sciences, Lyon");
            ps.executeUpdate();
        }

        // Médicaments
        String sqlMedicament = "INSERT INTO medicament (nom_commercial, principe_actif, forme_galenique, dosage, prix_public, necessite_ordonnance) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connexion.prepareStatement(sqlMedicament)) {
            insererMedicament(ps, "Doliprane", "Paracétamol", "Comprimé", "1000mg", 3.50, false);
            insererMedicament(ps, "Ibuprofène 400", "Ibuprofène", "Comprimé", "400mg", 4.20, false);
            insererMedicament(ps, "Amoxicilline", "Amoxicilline", "Gélule", "500mg", 8.50, true);
            insererMedicament(ps, "Aspirine", "Acide acétylsalicylique", "Comprimé", "500mg", 2.80, false);
            insererMedicament(ps, "Ventoline", "Salbutamol", "Spray", "100µg", 6.90, true);
        }

        // Stocks
        String sqlStock = "INSERT INTO stock (medicament_id, quantite, seuil_minimum, date_peremption) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = connexion.prepareStatement(sqlStock)) {
            insererStock(ps, 1, 150, 50, "2026-12-31");
            insererStock(ps, 2, 80, 30, "2026-06-30");
            insererStock(ps, 3, 25, 40, "2025-03-15");
            insererStock(ps, 4, 200, 50, "2027-01-31");
            insererStock(ps, 5, 15, 20, "2025-02-28");
        }

        // Ventes
        String sqlVente = "INSERT INTO vente (date_heure, montant_total, sur_ordonnance) VALUES (?, ?, ?)";
        try (PreparedStatement ps = connexion.prepareStatement(sqlVente)) {
            ps.setString(1, "2026-01-05 10:30:00");
            ps.setDouble(2, 7.00);
            ps.setInt(3, 0);
            ps.executeUpdate();

            ps.setString(1, "2026-01-05 14:15:00");
            ps.setDouble(2, 17.00);
            ps.setInt(3, 1);
            ps.executeUpdate();
        }

        // Lignes de vente
        String sqlLigneVente = "INSERT INTO ligne_vente (vente_id, medicament_id, quantite, prix_unitaire, sous_total) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connexion.prepareStatement(sqlLigneVente)) {
            ps.setInt(1, 1);
            ps.setInt(2, 1);
            ps.setInt(3, 2);
            ps.setDouble(4, 3.50);
            ps.setDouble(5, 7.00);
            ps.executeUpdate();

            ps.setInt(1, 2);
            ps.setInt(2, 3);
            ps.setInt(3, 2);
            ps.setDouble(4, 8.50);
            ps.setDouble(5, 17.00);
            ps.executeUpdate();
        }

        // Commandes
        String sqlCommande = "INSERT INTO commande (fournisseur_id, date_commande, date_reception, statut) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = connexion.prepareStatement(sqlCommande)) {
            ps.setInt(1, 1);
            ps.setString(2, "2026-01-01 09:00:00");
            ps.setString(3, "2026-01-04 14:30:00");
            ps.setString(4, "RECUE");
            ps.executeUpdate();

            ps.setInt(1, 2);
            ps.setString(2, "2026-01-05 11:00:00");
            ps.setString(3, null);
            ps.setString(4, "EN_COURS");
            ps.executeUpdate();
        }

        LOGGER.info("Données de test insérées avec succès.");
        LOGGER.info("Utilisateurs de test créés:");
        LOGGER.info("  - Login: admin / Mot de passe: admin123 (Pharmacien)");
        LOGGER.info("  - Login: preparateur / Mot de passe: prep123 (Préparateur)");
    }

    /**
     * Insère un médicament via PreparedStatement réutilisé.
     */
    private static void insererMedicament(PreparedStatement ps, String nom, String principeActif,
            String forme, String dosage, double prix, boolean ordonnance) throws Exception {
        ps.setString(1, nom);
        ps.setString(2, principeActif);
        ps.setString(3, forme);
        ps.setString(4, dosage);
        ps.setDouble(5, prix);
        ps.setInt(6, ordonnance ? 1 : 0);
        ps.executeUpdate();
    }

    /**
     * Insère une entrée de stock via PreparedStatement réutilisé.
     */
    private static void insererStock(PreparedStatement ps, int medicamentId, int quantite,
            int seuilMinimum, String datePeremption) throws Exception {
        ps.setInt(1, medicamentId);
        ps.setInt(2, quantite);
        ps.setInt(3, seuilMinimum);
        ps.setString(4, datePeremption);
        ps.executeUpdate();
    }
}
