package com.pharmacie.model.dao;

import com.pharmacie.util.DatabaseConnection;
import org.junit.After;
import org.junit.Before;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.Statement;

/**
 * Classe de base pour les tests DAO.
 * Configure une base de données SQLite en mémoire avant chaque test.
 */
public abstract class BaseDaoTest {

    protected Connection connexion;

    @Before
    public void setUp() throws Exception {
        // Reset le singleton avant chaque test
        DatabaseConnection.reinitialiserPourTests();

        // Créer une nouvelle connexion SQLite en mémoire
        connexion = java.sql.DriverManager.getConnection("jdbc:sqlite::memory:");

        // Injecter la connexion de test dans le singleton
        DatabaseConnection.setConnexionPourTests(connexion);

        // Initialiser le schéma
        initialiserSchema();
    }

    @After
    public void tearDown() throws Exception {
        if (connexion != null && !connexion.isClosed()) {
            connexion.close();
        }
        DatabaseConnection.reinitialiserPourTests();
    }

    /**
     * Initialise le schéma de la base de données à partir du fichier schema.sql
     */
    private void initialiserSchema() throws Exception {
        InputStream is = getClass().getClassLoader().getResourceAsStream("schema.sql");
        if (is == null) {
            throw new RuntimeException("Fichier schema.sql non trouvé dans les ressources");
        }

        BufferedReader reader = new BufferedReader(new InputStreamReader(is));
        StringBuilder sql = new StringBuilder();
        String ligne;

        while ((ligne = reader.readLine()) != null) {
            // Ignorer les commentaires et lignes vides
            String ligneTrimmed = ligne.trim();
            if (ligneTrimmed.isEmpty() || ligneTrimmed.startsWith("--")) {
                continue;
            }
            sql.append(ligne).append("\n");
        }
        reader.close();

        // Exécuter chaque instruction SQL séparément
        String[] instructions = sql.toString().split(";");
        Statement stmt = connexion.createStatement();

        for (int i = 0; i < instructions.length; i++) {
            String instruction = instructions[i].trim();
            if (!instruction.isEmpty()) {
                stmt.execute(instruction);
            }
        }
        stmt.close();
    }

    /**
     * Retourne la connexion de test.
     * Les sous-classes peuvent l'utiliser pour créer des DAOs de test.
     */
    protected Connection getConnexion() {
        return connexion;
    }
}
