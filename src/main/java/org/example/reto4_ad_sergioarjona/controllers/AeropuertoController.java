package org.example.reto4_ad_sergioarjona.controllers;

import org.example.reto4_ad_sergioarjona.entities.Aeropuerto;
import org.example.reto4_ad_sergioarjona.services.AeropuertoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Controlador REST para el recurso de aeropuertos.
 */
@RestController
@RequestMapping("/apiv1")
public class AeropuertoController {

    private final AeropuertoService aeropuertoService;

    public AeropuertoController(AeropuertoService aeropuertoService) {
        this.aeropuertoService = aeropuertoService;
    }

    /**
     * Lista todos los aeropuertos disponibles.
     *
     * @return lista de aeropuertos.
     */
    @GetMapping("/aeropuertos")
    public List<Aeropuerto> findAll() {
        return aeropuertoService.findAll();
    }
}
