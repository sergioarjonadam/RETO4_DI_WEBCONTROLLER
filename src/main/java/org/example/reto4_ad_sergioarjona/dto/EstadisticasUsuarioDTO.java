package org.example.reto4_ad_sergioarjona.dto;

import lombok.Data;

import java.util.List;
import java.util.Set;

/**
 * DTO con estadisticas del usuario.
 */
@Data
public class EstadisticasUsuarioDTO {
    private int totalReservas;
    private double gastoTotal;
    private double kmTotales;
    private Set<String> paisesVisitados;
    private int totalVuelos;

    public EstadisticasUsuarioDTO() {
        this.totalReservas = 0;
        this.gastoTotal = 0.0;
        this.kmTotales = 0.0;
    }
}
