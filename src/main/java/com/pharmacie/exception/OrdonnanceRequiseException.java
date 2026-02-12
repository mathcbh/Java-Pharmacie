package com.pharmacie.exception;

/**
 * Exception lancée lorsqu'une vente est impossible car le médicament nécessite une ordonnance.
 */
public class OrdonnanceRequiseException extends PharmacieException {

    public OrdonnanceRequiseException(String message) {
        super(message);
    }

    public OrdonnanceRequiseException(String message, Throwable cause) {
        super(message, cause);
    }
}
