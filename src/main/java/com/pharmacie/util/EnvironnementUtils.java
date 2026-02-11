package com.pharmacie.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Logger;

/** Charge les variables depuis un fichier .env et les expose en propriétés système. */
public class EnvironnementUtils {

    private static final Logger LOGGER = Logger.getLogger(EnvironnementUtils.class.getName());

    public static void charger(String chemin) {
        Path fichier = Path.of(chemin);
        if (!Files.exists(fichier)) {
            LOGGER.info("Fichier .env non trouvé : " + chemin);
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(fichier)) {
            String ligne;
            while ((ligne = reader.readLine()) != null) {
                ligne = ligne.trim();
                if (ligne.isEmpty() || ligne.startsWith("#")) {
                    continue;
                }
                int separateur = ligne.indexOf('=');
                if (separateur <= 0) {
                    continue;
                }
                String cle = ligne.substring(0, separateur).trim();
                String valeur = ligne.substring(separateur + 1).trim();
                System.setProperty(cle, valeur);
            }
        } catch (IOException e) {
            LOGGER.warning("Erreur lors du chargement du .env : " + e.getMessage());
        }
    }
}
