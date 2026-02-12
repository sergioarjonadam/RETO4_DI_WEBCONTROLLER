package org.example.reto4_ad_sergioarjona.repositories;

import org.bson.types.ObjectId;
import org.example.reto4_ad_sergioarjona.entities.Reserva;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositorio de reservas de vuelos.
 */
@Repository
public interface ReservaRepository extends MongoRepository<Reserva, ObjectId> {
}
