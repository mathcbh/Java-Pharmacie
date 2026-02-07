package com.pharmacie.util;

import org.mindrot.jbcrypt.BCrypt;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.Statement;

/**
 * Initialise la base de données au démarrage de l'application.
 */
public class DatabaseInitializer {

    /**
     * Initialise la base de données (schéma + données de test).
     */
    public static void initialiser() {
        try {
            Connection connexion = DatabaseConnection.getInstance().getConnexion();

            if (baseDeDonneesVide(connexion)) {
                System.out.println("Initialisation de la base de données...");
                creerSchema(connexion);
                insererDonneesTest(connexion);
                System.out.println("Base de données initialisée avec succès!");
            } else {
                System.out.println("Base de données déjà initialisée.");
            }

        } catch (Exception e) {
            System.err.println("Erreur lors de l'initialisation de la base de données: " + e.getMessage());
            e.printStackTrace();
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
        BufferedReader reader = new BufferedReader(new InputStreamReader(is));
        StringBuilder sql = new StringBuilder();
        String ligne;

        while ((ligne = reader.readLine()) != null) {
            sql.append(ligne).append("\n");
        }
        reader.close();

        try (Statement stmt = connexion.createStatement()) {
            String[] requetes = sql.toString().split(";");

            for (String requete : requetes) {
                String requeteTrim = requete.trim();
                if (!requeteTrim.isEmpty()) {
                    stmt.execute(requeteTrim);
                }
            }
        }

        System.out.println("Schéma créé avec succès.");
    }

    /**
     * Insère les données de test.
     */
    private static void insererDonneesTest(Connection connexion) throws Exception {
        String hashAdmin = BCrypt.hashpw("admin123", BCrypt.gensalt());
        String hashPrep = BCrypt.hashpw("prep123", BCrypt.gensalt());

        try (Statement stmt = connexion.createStatement()) {
            stmt.execute("INSERT INTO utilisateur (login, password_hash, nom, prenom, role) VALUES " +
                         "('admin', '" + hashAdmin + "', 'Dupont', 'Jean', 'PHARMACIEN')");

            stmt.execute("INSERT INTO utilisateur (login, password_hash, nom, prenom, role) VALUES " +
                         "('preparateur', '" + hashPrep + "', 'Martin', 'Marie', 'PREPARATEUR')");

            stmt.execute("INSERT INTO fournisseur (nom, contact, adresse) VALUES " +
                         "('Pharmafrance', '01.23.45.67.89', '12 rue de la Santé, Paris'), " +
                         "('MediSupply', '01.98.76.54.32', '45 avenue des Sciences, Lyon')");

            stmt.execute("INSERT INTO medicament (nom_commercial, principe_actif, forme_galenique, dosage, prix_public, necessite_ordonnance) VALUES " +
                         "('Doliprane', 'Paracétamol', 'Comprimé', '1000mg', 3.50, 0), " +
                         "('Ibuprofène 400', 'Ibuprofène', 'Comprimé', '400mg', 4.20, 0), " +
                         "('Amoxicilline', 'Amoxicilline', 'Gélule', '500mg', 8.50, 1), " +
                         "('Aspirine', 'Acide acétylsalicylique', 'Comprimé', '500mg', 2.80, 0), " +
                         "('Ventoline', 'Salbutamol', 'Spray', '100µg', 6.90, 1)");

            stmt.execute("INSERT INTO stock (medicament_id, quantite, seuil_minimum, date_peremption) VALUES " +
                         "(1, 150, 50, '2026-12-31'), " +
                         "(2, 80, 30, '2026-06-30'), " +
                         "(3, 25, 40, '2025-03-15'), " +
                         "(4, 200, 50, '2027-01-31'), " +
                         "(5, 15, 20, '2025-02-28')");

            stmt.execute("INSERT INTO vente (date_heure, montant_total, sur_ordonnance) VALUES " +
                         "('2026-01-05 10:30:00', 7.00, 0), " +
                         "('2026-01-05 14:15:00', 17.00, 1)");

            stmt.execute("INSERT INTO ligne_vente (vente_id, medicament_id, quantite, prix_unitaire, sous_total) VALUES " +
                         "(1, 1, 2, 3.50, 7.00), " +
                         "(2, 3, 2, 8.50, 17.00)");

            stmt.execute("INSERT INTO commande (fournisseur_id, date_commande, date_reception, statut) VALUES " +
                         "(1, '2026-01-01 09:00:00', '2026-01-04 14:30:00', 'RECUE'), " +
                         "(2, '2026-01-05 11:00:00', NULL, 'EN_COURS')");
        }

        System.out.println("Données de test insérées avec succès.");
        System.out.println("\nUtilisateurs de test créés:");
        System.out.println("  - Login: admin / Mot de passe: admin123 (Pharmacien)");
        System.out.println("  - Login: preparateur / Mot de passe: prep123 (Préparateur)");
    }
}
