package org.example.reto4_ad_sergioarjona.dto;

import lombok.Data;

/**
 * DTO de entrada para crear reservas de vuelo.
 */
@Data
public class CreateReservaVueloRequestDTO {
    private String vueloCodigo;
    private String nombrePasajero;
    private String email;
    private Integer asientosReservados;
}
