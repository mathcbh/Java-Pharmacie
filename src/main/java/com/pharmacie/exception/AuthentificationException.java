package com.pharmacie.exception;

/**
 * Exception lanc\u00e9e lorsque l'authentification \u00e9choue (login ou mot de passe incorrect).
 */
public class AuthentificationException extends PharmacieException {

    public AuthentificationException(String message) {
        super(message);
    }

    public AuthentificationException(String message, Throwable cause) {
        super(message, cause);
    }
}
