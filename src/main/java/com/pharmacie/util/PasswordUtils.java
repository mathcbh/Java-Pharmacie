package com.pharmacie.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Utilitaire pour le hachage et la vérification des mots de passe.
 */
public class PasswordUtils {

    /**
     * Hache un mot de passe en utilisant BCrypt.
     *
     * @param password le mot de passe en clair
     * @return le hash BCrypt du mot de passe
     */
    public static String hacherMotDePasse(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }

    /**
     * Vérifie si un mot de passe correspond à un hash.
     *
     * @param password le mot de passe en clair
     * @param hash le hash BCrypt à vérifier
     * @return true si le mot de passe correspond, false sinon
     */
    public static boolean verifierMotDePasse(String password, String hash) {
        return BCrypt.checkpw(password, hash);
    }
}
