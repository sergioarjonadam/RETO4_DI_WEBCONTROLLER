package org.example.reto4_ad_sergioarjona.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * DTO estandar para respuestas de error de la API.
 */
@AllArgsConstructor
@Getter
public class ErrorResponseDTO {
    private String error;
    private String message;
    private Integer errorCode;
}
