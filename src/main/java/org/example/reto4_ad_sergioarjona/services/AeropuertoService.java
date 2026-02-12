package org.example.reto4_ad_sergioarjona.services;

import org.example.reto4_ad_sergioarjona.entities.Aeropuerto;
import org.example.reto4_ad_sergioarjona.repositories.AeropuertoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Servicio de operaciones de lectura para aeropuertos.
 */
@Service
public class AeropuertoService {

    private final AeropuertoRepository aeropuertoRepository;

    public AeropuertoService(AeropuertoRepository aeropuertoRepository) {
        this.aeropuertoRepository = aeropuertoRepository;
    }

    /**
     * Devuelve todos los aeropuertos.
     *
     * @return lista de aeropuertos.
     */
    public List<Aeropuerto> findAll() {
        return aeropuertoRepository.findAll();
    }
}
