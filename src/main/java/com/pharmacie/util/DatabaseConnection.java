package com.pharmacie.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Singleton pour gérer la connexion à la base de données SQLite.
 */
public class DatabaseConnection {

    private static DatabaseConnection instance;
    private Connection connexion;

    private DatabaseConnection() {
        try {
            String urlBd = System.getenv("DB_URL");
            if (urlBd == null || urlBd.isEmpty()) {
                // Utiliser une base de données SQLite locale par défaut
                urlBd = "jdbc:sqlite:pharmacie.db";
            }
            connexion = DriverManager.getConnection(urlBd);
            // Activer les contraintes de clés étrangères (désactivées par défaut dans SQLite)
            try (Statement stmt = connexion.createStatement()) {
                stmt.execute("PRAGMA foreign_keys = ON");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la connexion à la base de données", e);
        }
    }

    /**
     * Récupère l'instance unique de DatabaseConnection.
     *
     * @return l'instance unique
     * @throws RuntimeException erreur fatale si DB_URL non définie ou connexion impossible
     */
    public static synchronized DatabaseConnection obtenirInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public Connection getConnexion() {
        return connexion;
    }

    /**
     * Ferme la connexion à la base de données.
     *
     * @throws RuntimeException erreur fatale si la fermeture échoue
     */
    public void fermer() {
        try {
            if (connexion != null && !connexion.isClosed()) {
                connexion.close();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la fermeture de la connexion", e);
        }
    }

    /**
     * Réinitialise l'instance pour les tests unitaires.
     * Permet d'utiliser une nouvelle connexion (ex: base en mémoire).
     * NE PAS UTILISER EN PRODUCTION.
     */
    public static synchronized void reinitialiserPourTests() {
        if (instance != null) {
            instance.fermer();
            instance = null;
        }
    }

    /**
     * Injecte une connexion pour les tests unitaires.
     * NE PAS UTILISER EN PRODUCTION.
     *
     * @param testConnexion la connexion de test à utiliser
     */
    public static synchronized void setConnexionPourTests(Connection testConnexion) {
        if (instance == null) {
            instance = new DatabaseConnection(testConnexion);
        } else {
            instance.connexion = testConnexion;
        }
    }

    /**
     * Constructeur privé pour injection de test.
     */
    private DatabaseConnection(Connection connexion) {
        this.connexion = connexion;
    }
}
