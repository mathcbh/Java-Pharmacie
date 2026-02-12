package com.pharmacie.exception;

/**
 * Exception lancée lorsqu'une vente est impossible car le médicament est périmé
 */
public class MedicamentPerimeException extends PharmacieException {

    public MedicamentPerimeException(String message) {
        super(message);
    }

    public MedicamentPerimeException(String message, Throwable cause) {
        super(message, cause);
    }
}
