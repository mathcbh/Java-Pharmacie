package com.pharmacie.exception;

/**
 * Classe abstraite de base pour toutes les exceptions métier de la pharmacie.
 * Sert de racine pour le sous-arbre d'héritage des exceptions (slide 3 - classe abstraite).
 */
public abstract class PharmacieException extends Exception {

    public PharmacieException(String message) {
        super(message);
    }

    public PharmacieException(String message, Throwable cause) {
        super(message, cause);
    }
}
