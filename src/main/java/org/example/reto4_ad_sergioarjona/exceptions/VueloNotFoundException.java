package org.example.reto4_ad_sergioarjona.exceptions;

/**
 * Excepcion lanzada cuando no se encuentra un vuelo.
 */
public class VueloNotFoundException extends RuntimeException {
    public VueloNotFoundException(String message) {
        super(message);
    }
}
