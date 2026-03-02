package org.example.reto4_ad_sergioarjona.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * DTO con estadisticas para el dashboard de administracion.
 */
@Data
public class AdminDashboardDTO {
    private long totalVuelos;
    private long totalReservas;
    private long totalAeropuertos;
    private long totalUsuarios;
    private double ingresosTotales;

    private List<String> meses;
    private List<Long> reservasPorMes;
    private List<Double> ingresosPorMes;

    private List<String> vuelosPopulares;
    private List<Long> reservasPorVuelo;
}
