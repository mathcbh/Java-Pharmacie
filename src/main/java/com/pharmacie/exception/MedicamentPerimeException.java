package com.pharmacie.exception;

/**
 * Exception lanc\u00e9e lorsqu'une vente est impossible car le m\u00e9dicament est p\u00e9rim\u00e9.
 */
public class MedicamentPerimeException extends PharmacieException {

    public MedicamentPerimeException(String message) {
        super(message);
    }

    public MedicamentPerimeException(String message, Throwable cause) {
        super(message, cause);
    }
}
