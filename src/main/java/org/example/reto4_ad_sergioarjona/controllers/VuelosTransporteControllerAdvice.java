package org.example.reto4_ad_sergioarjona.controllers;

import org.example.reto4_ad_sergioarjona.dto.ErrorResponseDTO;
import org.example.reto4_ad_sergioarjona.exceptions.InvalidRequestException;
import org.example.reto4_ad_sergioarjona.exceptions.VueloNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Manejador global de errores de la API.
 */
@RestControllerAdvice
public class VuelosTransporteControllerAdvice {

    /**
     * Maneja errores de recurso no encontrado.
     *
     * @param ex excepcion de negocio.
     * @return respuesta de error 404.
     */
    @ExceptionHandler(VueloNotFoundException.class)
    public ResponseEntity<ErrorResponseDTO> handleVueloNotFound(VueloNotFoundException ex) {
        ErrorResponseDTO err = new ErrorResponseDTO("Vuelo no encontrado", ex.getMessage(), 404);
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .contentType(MediaType.APPLICATION_JSON)
                .body(err);
    }

    /**
     * Maneja errores de validacion de peticiones.
     *
     * @param ex excepcion de peticion invalida.
     * @return respuesta de error 400.
     */
    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<ErrorResponseDTO> handleInvalidRequest(InvalidRequestException ex) {
        ErrorResponseDTO err = new ErrorResponseDTO("Peticion invalida", ex.getMessage(), 400);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_JSON)
                .body(err);
    }

    /**
     * Maneja errores no controlados en la API.
     *
     * @param ex excepcion no controlada.
     * @return respuesta de error 500.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDTO> handleGeneric(Exception ex) {
        ErrorResponseDTO err = new ErrorResponseDTO("Error interno", "Se ha producido un error inesperado", 500);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .contentType(MediaType.APPLICATION_JSON)
                .body(err);
    }
}
