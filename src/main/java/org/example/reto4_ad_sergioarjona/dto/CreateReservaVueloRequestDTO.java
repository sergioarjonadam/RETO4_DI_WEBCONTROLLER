package org.example.reto4_ad_sergioarjona.dto;

import lombok.Data;

/**
 * DTO de entrada para crear reservas de vuelo.
 */
@Data
public class CreateReservaVueloRequestDTO {
    private String vuelo_codigo;
    private String nombre_pasajero;
    private String email;
    private Integer asientos_reservados;
}
