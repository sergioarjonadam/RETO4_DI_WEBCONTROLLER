package org.example.reto4_ad_sergioarjona.services;

import org.bson.types.ObjectId;
import org.example.reto4_ad_sergioarjona.dto.CreateReservaVueloRequestDTO;
import org.example.reto4_ad_sergioarjona.entities.Aeropuerto;
import org.example.reto4_ad_sergioarjona.entities.Reserva;
import org.example.reto4_ad_sergioarjona.entities.Vuelo;
import org.example.reto4_ad_sergioarjona.exceptions.InvalidRequestException;
import org.example.reto4_ad_sergioarjona.repositories.AeropuertoRepository;
import org.example.reto4_ad_sergioarjona.repositories.ReservaRepository;
import org.example.reto4_ad_sergioarjona.repositories.VueloRepository;
import org.example.reto4_ad_sergioarjona.utils.GeoUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Servicio de creacion y gestion de reservas de vuelo.
 */
@Service
public class ReservaVueloService {

    private final ReservaRepository reservaRepository;
    private final VueloRepository vueloRepository;
    private final AeropuertoRepository aeropuertoRepository;

    public ReservaVueloService(ReservaRepository reservaRepository, VueloRepository vueloRepository,
                               AeropuertoRepository aeropuertoRepository) {
        this.reservaRepository = reservaRepository;
        this.vueloRepository = vueloRepository;
        this.aeropuertoRepository = aeropuertoRepository;
    }

    /**
     * Crea una reserva y actualiza plazas del vuelo.
     *
     * @param request datos de la reserva.
     * @return reserva creada.
     */
    public Reserva createReserva(CreateReservaVueloRequestDTO request) {
        validateRequest(request);

        Vuelo vuelo = vueloRepository.findByCodigoVuelo(request.getVueloCodigo())
                .orElseThrow(() -> new InvalidRequestException(
                        "No existe un vuelo con codigo: " + request.getVueloCodigo()
                ));

        if (!vuelo.isReservable()) {
            String estadoActual = vuelo.getEstadoEfectivo();
            if ("finalizado".equalsIgnoreCase(estadoActual)) {
                throw new InvalidRequestException("No se puede reservar un vuelo que ya ha finalizado");
            } else if ("cancelado".equalsIgnoreCase(estadoActual)) {
                throw new InvalidRequestException("No se puede reservar un vuelo cancelado");
            } else {
                throw new InvalidRequestException("Este vuelo no esta disponible para reservas");
            }
        }

        if (vuelo.getAsientosDisponibles() == null || vuelo.getAsientosDisponibles() < request.getAsientosReservados()) {
            throw new InvalidRequestException("No hay asientos suficientes para completar la reserva");
        }

        int nuevosAsientos = vuelo.getAsientosDisponibles() - request.getAsientosReservados();
        vuelo.setAsientosDisponibles(nuevosAsientos);
        vueloRepository.save(vuelo);

        Reserva reserva = new Reserva();
        reserva.setVueloCodigo(request.getVueloCodigo());
        reserva.setNombrePasajero(request.getNombrePasajero());
        reserva.setEmail(request.getEmail());
        reserva.setFechaReserva(LocalDateTime.now());
        reserva.setAsientosReservados(request.getAsientosReservados());
        reserva.setPrecioTotal(vuelo.getPrecio() * request.getAsientosReservados());

        reserva.setOrigenId(vuelo.getOrigenId());
        reserva.setDestinoId(vuelo.getDestinoId());
        reserva.setFechaVuelo(vuelo.getFechaSalida());

        Aeropuerto origen = aeropuertoRepository.findById(vuelo.getOrigenId()).orElse(null);
        Aeropuerto destino = aeropuertoRepository.findById(vuelo.getDestinoId()).orElse(null);

        if (origen != null && destino != null) {
            double distancia = GeoUtils.calcularDistanciaKm(
                    origen.getLatitud(), origen.getLongitud(),
                    destino.getLatitud(), destino.getLongitud());
            reserva.setDistanciaKm(distancia);
            reserva.setPaisOrigen(origen.getPais());
            reserva.setPaisDestino(destino.getPais());
        }

        return reservaRepository.save(reserva);
    }

    /**
     * Busca reservas por email del usuario.
     *
     * @param email email del usuario.
     * @return lista de reservas del usuario.
     */
    public List<Reserva> findByEmail(String email) {
        return reservaRepository.findByEmail(email);
    }

    /**
     * Busca una reserva por id.
     *
     * @param id identificador de la reserva.
     * @return reserva encontrada.
     */
    public Reserva findById(String id) {
        if (!ObjectId.isValid(id)) {
            throw new InvalidRequestException("El id de la reserva no tiene formato valido");
        }
        return reservaRepository.findById(new ObjectId(id))
                .orElseThrow(() -> new InvalidRequestException("No existe reserva con id: " + id));
    }

    /**
     * Cancela una reserva y restaura los asientos del vuelo.
     *
     * @param id identificador de la reserva.
     * @param email email del usuario (para verificar propiedad).
     */
    public void cancelarReserva(String id, String email) {
        Reserva reserva = findById(id);

        if (!reserva.getEmail().equals(email)) {
            throw new InvalidRequestException("No tienes permiso para cancelar esta reserva");
        }

        Vuelo vuelo = vueloRepository.findByCodigoVuelo(reserva.getVueloCodigo()).orElse(null);
        if (vuelo != null) {
            int asientosRestaurados = vuelo.getAsientosDisponibles() + reserva.getAsientosReservados();
            vuelo.setAsientosDisponibles(asientosRestaurados);
            vueloRepository.save(vuelo);
        }

        reservaRepository.deleteById(new ObjectId(id));
    }

    /**
     * Cuenta el total de reservas.
     *
     * @return numero total de reservas.
     */
    public long count() {
        return reservaRepository.count();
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
        if (request.getVueloCodigo() == null || request.getVueloCodigo().isBlank()) {
            throw new InvalidRequestException("El campo vueloCodigo es obligatorio");
        }
        if (request.getNombrePasajero() == null || request.getNombrePasajero().isBlank()) {
            throw new InvalidRequestException("El campo nombrePasajero es obligatorio");
        }
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new InvalidRequestException("El campo email es obligatorio");
        }
        if (request.getAsientosReservados() == null || request.getAsientosReservados() <= 0) {
            throw new InvalidRequestException("El campo asientosReservados debe ser mayor que cero");
        }
    }
}
