package com.pharmacie.exception;

/**
 * Exception lanc\u00e9e lorsqu'une vente est impossible car le m\u00e9dicament n\u00e9cessite une ordonnance.
 */
public class OrdonnanceRequiseException extends PharmacieException {

    public OrdonnanceRequiseException(String message) {
        super(message);
    }

    public OrdonnanceRequiseException(String message, Throwable cause) {
        super(message, cause);
    }
}
