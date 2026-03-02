package org.example.reto4_ad_sergioarjona.controllers;

import org.example.reto4_ad_sergioarjona.exceptions.InvalidRequestException;
import org.example.reto4_ad_sergioarjona.exceptions.VueloNotFoundException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * Manejador global de excepciones para la aplicacion MVC.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Maneja excepciones de vuelo no encontrado.
     */
    @ExceptionHandler(VueloNotFoundException.class)
    public String handleVueloNotFound(VueloNotFoundException ex, Model model) {
        model.addAttribute("errorTitle", "Vuelo no encontrado");
        model.addAttribute("errorMessage", ex.getMessage());
        model.addAttribute("errorCode", 404);
        return "error";
    }

    /**
     * Maneja excepciones de peticion invalida.
     */
    @ExceptionHandler(InvalidRequestException.class)
    public String handleInvalidRequest(InvalidRequestException ex, Model model) {
        model.addAttribute("errorTitle", "Solicitud inválida");
        model.addAttribute("errorMessage", ex.getMessage());
        model.addAttribute("errorCode", 400);
        return "error";
    }

    /**
     * Maneja excepciones generales.
     */
    @ExceptionHandler(Exception.class)
    public String handleGenericException(Exception ex, Model model) {
        model.addAttribute("errorTitle", "Error inesperado");
        model.addAttribute("errorMessage", "Ha ocurrido un error. Por favor, inténtalo de nuevo más tarde.");
        model.addAttribute("errorCode", 500);
        return "error";
    }
}
