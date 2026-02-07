package com.pharmacie.exception;

/**
 * Exception levée lorsqu'on tente de supprimer un enregistrement
 * qui possède des enregistrements liés.
 */
public class EnregistrementsLiesException extends PharmacieException {

    public EnregistrementsLiesException(String message) {
        super(message);
    }

    public EnregistrementsLiesException(String message, Throwable cause) {
        super(message, cause);
    }
}
