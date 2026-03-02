package org.example.reto4_ad_sergioarjona.services;

import org.example.reto4_ad_sergioarjona.dto.AdminDashboardDTO;
import org.example.reto4_ad_sergioarjona.entities.Reserva;
import org.example.reto4_ad_sergioarjona.repositories.AeropuertoRepository;
import org.example.reto4_ad_sergioarjona.repositories.ReservaRepository;
import org.example.reto4_ad_sergioarjona.repositories.UserRepository;
import org.example.reto4_ad_sergioarjona.repositories.VueloRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Servicio para estadisticas del dashboard de administracion.
 */
@Service
public class AdminEstadisticasService {

    private final VueloRepository vueloRepository;
    private final ReservaRepository reservaRepository;
    private final AeropuertoRepository aeropuertoRepository;
    private final UserRepository userRepository;

    public AdminEstadisticasService(VueloRepository vueloRepository, ReservaRepository reservaRepository,
                                    AeropuertoRepository aeropuertoRepository, UserRepository userRepository) {
        this.vueloRepository = vueloRepository;
        this.reservaRepository = reservaRepository;
        this.aeropuertoRepository = aeropuertoRepository;
        this.userRepository = userRepository;
    }

    /**
     * Genera las estadisticas para el dashboard de administracion.
     *
     * @return DTO con estadisticas.
     */
    public AdminDashboardDTO getDashboardStats() {
        AdminDashboardDTO dto = new AdminDashboardDTO();

        dto.setTotalVuelos(vueloRepository.count());
        dto.setTotalReservas(reservaRepository.count());
        dto.setTotalAeropuertos(aeropuertoRepository.count());
        dto.setTotalUsuarios(userRepository.count());

        List<Reserva> todasReservas = reservaRepository.findAll();

        double ingresosTotales = todasReservas.stream()
                .mapToDouble(r -> r.getPrecioTotal() != null ? r.getPrecioTotal() : 0)
                .sum();
        dto.setIngresosTotales(ingresosTotales);

        calcularEstadisticasMensuales(dto, todasReservas);
        calcularVuelosPopulares(dto, todasReservas);

        return dto;
    }

    /**
     * Calcula reservas e ingresos por mes (ultimos 6 meses).
     */
    private void calcularEstadisticasMensuales(AdminDashboardDTO dto, List<Reserva> reservas) {
        LocalDateTime ahora = LocalDateTime.now();
        List<String> meses = new ArrayList<>();
        List<Long> reservasPorMes = new ArrayList<>();
        List<Double> ingresosPorMes = new ArrayList<>();

        for (int i = 5; i >= 0; i--) {
            LocalDateTime mes = ahora.minusMonths(i);
            String nombreMes = mes.getMonth().getDisplayName(TextStyle.SHORT, new Locale("es", "ES"));
            meses.add(nombreMes);

            int mesActual = mes.getMonthValue();
            int anioActual = mes.getYear();

            long countReservas = reservas.stream()
                    .filter(r -> r.getFechaReserva() != null)
                    .filter(r -> r.getFechaReserva().getMonthValue() == mesActual && 
                                 r.getFechaReserva().getYear() == anioActual)
                    .count();

            double ingresos = reservas.stream()
                    .filter(r -> r.getFechaReserva() != null)
                    .filter(r -> r.getFechaReserva().getMonthValue() == mesActual && 
                                 r.getFechaReserva().getYear() == anioActual)
                    .mapToDouble(r -> r.getPrecioTotal() != null ? r.getPrecioTotal() : 0)
                    .sum();

            reservasPorMes.add(countReservas);
            ingresosPorMes.add(ingresos);
        }

        dto.setMeses(meses);
        dto.setReservasPorMes(reservasPorMes);
        dto.setIngresosPorMes(ingresosPorMes);
    }

    /**
     * Calcula los 5 vuelos mas reservados.
     */
    private void calcularVuelosPopulares(AdminDashboardDTO dto, List<Reserva> reservas) {
        Map<String, Long> conteoPorVuelo = reservas.stream()
                .filter(r -> r.getVueloCodigo() != null)
                .collect(Collectors.groupingBy(Reserva::getVueloCodigo, Collectors.counting()));

        List<Map.Entry<String, Long>> topVuelos = conteoPorVuelo.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(5)
                .collect(Collectors.toList());

        List<String> vuelosPopulares = new ArrayList<>();
        List<Long> reservasPorVuelo = new ArrayList<>();

        for (Map.Entry<String, Long> entry : topVuelos) {
            vuelosPopulares.add(entry.getKey());
            reservasPorVuelo.add(entry.getValue());
        }

        dto.setVuelosPopulares(vuelosPopulares);
        dto.setReservasPorVuelo(reservasPorVuelo);
    }
}
