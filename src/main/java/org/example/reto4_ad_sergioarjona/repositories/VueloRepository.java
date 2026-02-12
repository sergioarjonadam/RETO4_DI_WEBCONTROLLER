package org.example.reto4_ad_sergioarjona.repositories;

import org.bson.types.ObjectId;
import org.example.reto4_ad_sergioarjona.entities.Vuelo;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repositorio de vuelos.
 */
@Repository
public interface VueloRepository extends MongoRepository<Vuelo, ObjectId> {

    /**
     * Busca un vuelo por su codigo de vuelo.
     *
     * @param codigoVuelo codigo de vuelo.
     * @return vuelo encontrado si existe.
     */
    @Query("{ 'codigo_vuelo': ?0 }")
    Optional<Vuelo> findByCodigoVuelo(String codigoVuelo);
}
