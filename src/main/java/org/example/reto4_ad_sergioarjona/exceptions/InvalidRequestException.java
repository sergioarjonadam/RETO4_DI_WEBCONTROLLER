package org.example.reto4_ad_sergioarjona.exceptions;

/**
 * Excepcion para peticiones invalidas de la API.
 */
public class InvalidRequestException extends RuntimeException {
    public InvalidRequestException(String message) {
        super(message);
    }
}
