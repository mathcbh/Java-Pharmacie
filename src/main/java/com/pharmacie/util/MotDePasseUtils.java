package com.pharmacie.util;

import org.mindrot.jbcrypt.BCrypt;

public class MotDePasseUtils {

    public static String hacherMotDePasse(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }

    public static boolean verifierMotDePasse(String password, String hash) {
        return BCrypt.checkpw(password, hash);
    }
}
