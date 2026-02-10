package com.pharmacie.exception;

/**
 * Classe de base pour les exceptions métier de la pharmacie.
 */
public abstract class PharmacieException extends Exception {

    public PharmacieException(String message) {
        super(message);
    }

    public PharmacieException(String message, Throwable cause) {
        super(message, cause);
    }
}
