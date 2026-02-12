package org.example.reto4_ad_sergioarjona.services;

import org.bson.types.ObjectId;
import org.example.reto4_ad_sergioarjona.entities.Vuelo;
import org.example.reto4_ad_sergioarjona.exceptions.InvalidRequestException;
import org.example.reto4_ad_sergioarjona.exceptions.VueloNotFoundException;
import org.example.reto4_ad_sergioarjona.repositories.VueloRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Servicio de operaciones sobre vuelos.
 */
@Service
public class VueloService {

    private final VueloRepository vueloRepository;

    public VueloService(VueloRepository vueloRepository) {
        this.vueloRepository = vueloRepository;
    }

    /**
     * Devuelve todos los vuelos.
     *
     * @return lista de vuelos.
     */
    public List<Vuelo> findAll() {
        return vueloRepository.findAll();
    }

    /**
     * Busca un vuelo por id.
     *
     * @param id identificador del vuelo.
     * @return vuelo encontrado.
     */
    public Vuelo findById(String id) {
        if (!ObjectId.isValid(id)) {
            throw new InvalidRequestException("El id del vuelo no tiene formato ObjectId valido");
        }

        return vueloRepository
                .findById(new ObjectId(id))
                .orElseThrow(() -> new VueloNotFoundException("No existe vuelo con id: " + id));
    }

    /**
     * Crea un nuevo vuelo.
     *
     * @param vuelo vuelo a guardar.
     * @return vuelo creado.
     */
    public Vuelo save(Vuelo vuelo) {
        if (vuelo == null) {
            throw new InvalidRequestException("El cuerpo de vuelo no puede ser nulo");
        }
        return vueloRepository.save(vuelo);
    }

    /**
     * Busca un vuelo por codigo.
     *
     * @param codigoVuelo codigo del vuelo.
     * @return vuelo encontrado.
     */
    public Vuelo findByCodigoVuelo(String codigoVuelo) {
        return vueloRepository
                .findByCodigoVuelo(codigoVuelo)
                .orElseThrow(() -> new VueloNotFoundException("No existe vuelo con codigo: " + codigoVuelo));
    }
}
