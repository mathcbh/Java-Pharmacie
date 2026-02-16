package com.pharmacie.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Singleton de connexion PostgreSQL. */
public class ConnexionUtils {

    private static ConnexionUtils instance;
    private Connection connexion;

    private ConnexionUtils() {
        try {
            String urlBd = System.getProperty("DB_URL", System.getenv("DB_URL"));
            if (urlBd == null || urlBd.isEmpty()) {
                urlBd = "jdbc:postgresql://localhost:5433/sgpa";
            }
            String user = System.getProperty("DB_USER", System.getenv("DB_USER"));
            String password = System.getProperty("DB_PASSWORD", System.getenv("DB_PASSWORD"));
            connexion = DriverManager.getConnection(urlBd, user, password);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la connexion à la base de données", e);
        }
    }

    public static synchronized ConnexionUtils obtenirInstance() {
        if (instance == null) {
            instance = new ConnexionUtils();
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
            instance = new ConnexionUtils(testConnexion);
        } else {
            instance.connexion = testConnexion;
        }
    }

    private ConnexionUtils(Connection connexion) {
        this.connexion = connexion;
    }
}
