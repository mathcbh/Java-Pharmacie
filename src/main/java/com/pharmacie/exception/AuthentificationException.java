package com.pharmacie.exception;

/**
 * Exception lancée lorsque l'authentification échoue.
 */
public class AuthentificationException extends PharmacieException {

    public AuthentificationException(String message) {
        super(message);
    }

    public AuthentificationException(String message, Throwable cause) {
        super(message, cause);
    }
}
