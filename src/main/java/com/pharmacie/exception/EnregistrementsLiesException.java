package com.pharmacie.exception;

/**
 * Exception levée lorsqu'on tente de supprimer un enregistrement
 * qui possède des enregistrements liés.
 */
public class EnregistrementsLiesException extends Exception {

    public EnregistrementsLiesException(String message) {
        super(message);
    }
}
