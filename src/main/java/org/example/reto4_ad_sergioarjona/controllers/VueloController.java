package org.example.reto4_ad_sergioarjona.controllers;

import org.example.reto4_ad_sergioarjona.entities.Vuelo;
import org.example.reto4_ad_sergioarjona.services.VueloService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para el recurso de vuelos.
 */
@RestController
@RequestMapping("/apiv1")
public class VueloController {

    private final VueloService vueloService;

    public VueloController(VueloService vueloService) {
        this.vueloService = vueloService;
    }

    /**
     * Lista todos los vuelos disponibles.
     *
     * @return lista de vuelos.
     */
    @GetMapping("/vuelos")
    public List<Vuelo> findAll() {
        return vueloService.findAll();
    }

    /**
     * Obtiene un vuelo por su id.
     *
     * @param id id del vuelo.
     * @return vuelo encontrado.
     */
    @GetMapping("/vuelos/{id}")
    public Vuelo findById(@PathVariable String id) {
        return vueloService.findById(id);
    }

    /**
     * Crea un nuevo vuelo.
     *
     * @param vuelo vuelo a registrar.
     * @return vuelo creado.
     */
    @PostMapping("/vuelos")
    public ResponseEntity<Vuelo> save(@RequestBody Vuelo vuelo) {
        return ResponseEntity.ok(vueloService.save(vuelo));
    }
}
