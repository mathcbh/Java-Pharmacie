package com.pharmacie.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/** Singleton de connexion SQLite. Active PRAGMA foreign_keys = ON. */
public class DatabaseConnection {

    private static DatabaseConnection instance;
    private Connection connexion;

    private DatabaseConnection() {
        try {
            String urlBd = System.getProperty("DB_URL", System.getenv("DB_URL"));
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

    public static synchronized DatabaseConnection obtenirInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public Connection getConnexion() {
        return connexion;
    }

    public void fermer() {
        try {
            if (connexion != null && !connexion.isClosed()) {
                connexion.close();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la fermeture de la connexion", e);
        }
    }

    /** Tests uniquement. NE PAS UTILISER EN PRODUCTION. */
    public static synchronized void reinitialiserPourTests() {
        if (instance != null) {
            instance.fermer();
            instance = null;
        }
    }

    /** Tests uniquement. NE PAS UTILISER EN PRODUCTION. */
    public static synchronized void setConnexionPourTests(Connection testConnexion) {
        if (instance == null) {
            instance = new DatabaseConnection(testConnexion);
        } else {
            instance.connexion = testConnexion;
        }
    }

    private DatabaseConnection(Connection connexion) {
        this.connexion = connexion;
    }
}
