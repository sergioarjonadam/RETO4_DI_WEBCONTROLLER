package org.example.reto4_ad_sergioarjona.services;

import org.example.reto4_ad_sergioarjona.entities.Aeropuerto;
import org.example.reto4_ad_sergioarjona.exceptions.InvalidRequestException;
import org.example.reto4_ad_sergioarjona.repositories.AeropuertoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Servicio de operaciones para aeropuertos.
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

    /**
     * Busca un aeropuerto por su codigo IATA.
     *
     * @param id codigo IATA del aeropuerto.
     * @return aeropuerto encontrado o null.
     */
    public Aeropuerto findById(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        return aeropuertoRepository.findById(id).orElse(null);
    }

    /**
     * Busca un aeropuerto o lanza excepcion.
     *
     * @param id codigo IATA del aeropuerto.
     * @return aeropuerto encontrado.
     */
    public Aeropuerto findByIdOrThrow(String id) {
        return aeropuertoRepository.findById(id)
                .orElseThrow(() -> new InvalidRequestException("No existe aeropuerto con codigo: " + id));
    }

    /**
     * Devuelve un mapa de aeropuertos indexado por codigo.
     *
     * @return mapa codigo -> aeropuerto.
     */
    public Map<String, Aeropuerto> findAllAsMap() {
        return aeropuertoRepository.findAll().stream()
                .collect(Collectors.toMap(Aeropuerto::getId, Function.identity()));
    }

    /**
     * Guarda un aeropuerto con validaciones completas.
     *
     * @param aeropuerto aeropuerto a guardar.
     * @return aeropuerto guardado.
     */
    public Aeropuerto save(Aeropuerto aeropuerto) {
        validateAeropuerto(aeropuerto);
        return aeropuertoRepository.save(aeropuerto);
    }

    /**
     * Valida todos los campos obligatorios de un aeropuerto.
     *
     * @param aeropuerto aeropuerto a validar.
     */
    private void validateAeropuerto(Aeropuerto aeropuerto) {
        if (aeropuerto == null) {
            throw new InvalidRequestException("El aeropuerto no puede ser nulo");
        }
        if (aeropuerto.getId() == null || aeropuerto.getId().isBlank()) {
            throw new InvalidRequestException("El codigo IATA es obligatorio");
        }
        if (aeropuerto.getId().length() != 3) {
            throw new InvalidRequestException("El codigo IATA debe tener exactamente 3 caracteres");
        }
        if (aeropuerto.getNombre() == null || aeropuerto.getNombre().isBlank()) {
            throw new InvalidRequestException("El nombre del aeropuerto es obligatorio");
        }
        if (aeropuerto.getCiudad() == null || aeropuerto.getCiudad().isBlank()) {
            throw new InvalidRequestException("La ciudad es obligatoria");
        }
        if (aeropuerto.getPais() == null || aeropuerto.getPais().isBlank()) {
            throw new InvalidRequestException("El pais es obligatorio");
        }
        if (aeropuerto.getLatitud() == null) {
            throw new InvalidRequestException("La latitud es obligatoria");
        }
        if (aeropuerto.getLatitud() < -90 || aeropuerto.getLatitud() > 90) {
            throw new InvalidRequestException("La latitud debe estar entre -90 y 90");
        }
        if (aeropuerto.getLongitud() == null) {
            throw new InvalidRequestException("La longitud es obligatoria");
        }
        if (aeropuerto.getLongitud() < -180 || aeropuerto.getLongitud() > 180) {
            throw new InvalidRequestException("La longitud debe estar entre -180 y 180");
        }
    }

    /**
     * Elimina un aeropuerto por id.
     *
     * @param id codigo IATA del aeropuerto.
     */
    public void deleteById(String id) {
        aeropuertoRepository.deleteById(id);
    }

    /**
     * Cuenta el total de aeropuertos.
     *
     * @return numero total de aeropuertos.
     */
    public long count() {
        return aeropuertoRepository.count();
    }
}
