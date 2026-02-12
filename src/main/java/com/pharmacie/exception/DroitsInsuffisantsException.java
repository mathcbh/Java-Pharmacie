package com.pharmacie.exception;

/**
 * Exception lancée lorsqu'un utilisateur tente une action pour laquelle il n'a pas les droits.
 */
public class DroitsInsuffisantsException extends PharmacieException {

    public DroitsInsuffisantsException(String message) {
        super(message);
    }

    public DroitsInsuffisantsException(String message, Throwable cause) {
        super(message, cause);
    }
}
