package com.pharmacie.exception;

/**
 * Exception lanc\u00e9e lorsqu'une vente est impossible car le stock est insuffisant.
 */
public class StockInsuffisantException extends PharmacieException {

    public StockInsuffisantException(String message) {
        super(message);
    }

    public StockInsuffisantException(String message, Throwable cause) {
        super(message, cause);
    }
}
