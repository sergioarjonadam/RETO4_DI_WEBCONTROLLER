package org.example.reto4_ad_sergioarjona.services;

import org.example.reto4_ad_sergioarjona.dto.CreateReservaVueloRequestDTO;
import org.example.reto4_ad_sergioarjona.entities.Reserva;
import org.example.reto4_ad_sergioarjona.entities.Vuelo;
import org.example.reto4_ad_sergioarjona.exceptions.InvalidRequestException;
import org.example.reto4_ad_sergioarjona.repositories.ReservaRepository;
import org.example.reto4_ad_sergioarjona.repositories.VueloRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Servicio de creacion de reservas de vuelo.
 */
@Service
public class ReservaVueloService {

    private final ReservaRepository reservaRepository;
    private final VueloRepository vueloRepository;

    public ReservaVueloService(ReservaRepository reservaRepository, VueloRepository vueloRepository) {
        this.reservaRepository = reservaRepository;
        this.vueloRepository = vueloRepository;
    }

    /**
     * Crea una reserva y actualiza plazas del vuelo.
     *
     * @param request datos de la reserva.
     * @return reserva creada.
     */
    public Reserva createReserva(CreateReservaVueloRequestDTO request) {
        validateRequest(request);

        Vuelo vuelo = vueloRepository.findByCodigoVuelo(request.getVuelo_codigo())
                .orElseThrow(() -> new InvalidRequestException(
                        "No existe un vuelo con codigo: " + request.getVuelo_codigo()
                ));

        if (vuelo.getAsientos_disponibles() == null || vuelo.getAsientos_disponibles() < request.getAsientos_reservados()) {
            throw new InvalidRequestException("No hay asientos suficientes para completar la reserva");
        }

        int nuevosAsientos = vuelo.getAsientos_disponibles() - request.getAsientos_reservados();
        vuelo.setAsientos_disponibles(nuevosAsientos);
        vueloRepository.save(vuelo);

        Reserva reserva = new Reserva();
        reserva.setVuelo_codigo(request.getVuelo_codigo());
        reserva.setNombre_pasajero(request.getNombre_pasajero());
        reserva.setEmail(request.getEmail());
        reserva.setFecha_reserva(LocalDateTime.now());
        reserva.setAsientos_reservados(request.getAsientos_reservados());
        reserva.setPrecio_total(vuelo.getPrecio() * request.getAsientos_reservados());

        return reservaRepository.save(reserva);
    }

    /**
     * Valida la peticion de alta de reserva.
     *
     * @param request datos de entrada de reserva.
     */
    public void validateRequest(CreateReservaVueloRequestDTO request) {
        if (request == null) {
            throw new InvalidRequestException("El cuerpo de la reserva no puede ser nulo");
        }
        if (request.getVuelo_codigo() == null || request.getVuelo_codigo().isBlank()) {
            throw new InvalidRequestException("El campo vuelo_codigo es obligatorio");
        }
        if (request.getNombre_pasajero() == null || request.getNombre_pasajero().isBlank()) {
            throw new InvalidRequestException("El campo nombre_pasajero es obligatorio");
        }
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new InvalidRequestException("El campo email es obligatorio");
        }
        if (request.getAsientos_reservados() == null || request.getAsientos_reservados() <= 0) {
            throw new InvalidRequestException("El campo asientos_reservados debe ser mayor que cero");
        }
    }
}
