package org.example.reto4_ad_sergioarjona.services;

import org.example.reto4_ad_sergioarjona.dto.EstadisticasUsuarioDTO;
import org.example.reto4_ad_sergioarjona.entities.Reserva;
import org.example.reto4_ad_sergioarjona.repositories.ReservaRepository;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Servicio para calcular estadisticas de usuario.
 */
@Service
public class EstadisticasService {

    private final ReservaRepository reservaRepository;

    public EstadisticasService(ReservaRepository reservaRepository) {
        this.reservaRepository = reservaRepository;
    }

    /**
     * Calcula las estadisticas de un usuario basado en sus reservas.
     *
     * @param email email del usuario.
     * @return estadisticas del usuario.
     */
    public EstadisticasUsuarioDTO getEstadisticas(String email) {
        List<Reserva> reservas = reservaRepository.findByEmail(email);

        EstadisticasUsuarioDTO stats = new EstadisticasUsuarioDTO();
        stats.setTotalReservas(reservas.size());

        double gastoTotal = 0.0;
        double kmTotales = 0.0;
        int totalVuelos = 0;
        Set<String> paises = new HashSet<>();

        for (Reserva reserva : reservas) {
            if (reserva.getPrecioTotal() != null) {
                gastoTotal += reserva.getPrecioTotal();
            }
            if (reserva.getDistanciaKm() != null) {
                kmTotales += reserva.getDistanciaKm();
            }
            if (reserva.getAsientosReservados() != null) {
                totalVuelos += reserva.getAsientosReservados();
            }
            if (reserva.getPaisOrigen() != null && !reserva.getPaisOrigen().isBlank()) {
                paises.add(reserva.getPaisOrigen());
            }
            if (reserva.getPaisDestino() != null && !reserva.getPaisDestino().isBlank()) {
                paises.add(reserva.getPaisDestino());
            }
        }

        stats.setGastoTotal(gastoTotal);
        stats.setKmTotales(kmTotales);
        stats.setTotalVuelos(totalVuelos);
        stats.setPaisesVisitados(paises);

        return stats;
    }
}
