package org.example.reto4_ad_sergioarjona.repositories;

import org.example.reto4_ad_sergioarjona.entities.Aeropuerto;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositorio de aeropuertos.
 */
@Repository
public interface AeropuertoRepository extends MongoRepository<Aeropuerto, String> {
}
