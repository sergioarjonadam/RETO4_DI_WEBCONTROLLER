package org.example.reto4_ad_sergioarjona.controllers;

import org.example.reto4_ad_sergioarjona.dto.CreateReservaVueloRequestDTO;
import org.example.reto4_ad_sergioarjona.entities.Reserva;
import org.example.reto4_ad_sergioarjona.services.ReservaVueloService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para reservas de vuelo.
 */
@RestController
@RequestMapping("/apiv1")
public class ReservaVueloController {

    private final ReservaVueloService reservaVueloService;

    public ReservaVueloController(ReservaVueloService reservaVueloService) {
        this.reservaVueloService = reservaVueloService;
    }

    /**
     * Crea una reserva de vuelo validando disponibilidad.
     *
     * @param request datos de la reserva.
     * @return reserva creada.
     */
    @PostMapping("/reservas-vuelos")
    public ResponseEntity<Reserva> createReserva(@RequestBody CreateReservaVueloRequestDTO request) {
        return ResponseEntity.ok(reservaVueloService.createReserva(request));
    }
}
