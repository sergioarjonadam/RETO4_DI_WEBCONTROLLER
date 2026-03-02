package org.example.reto4_ad_sergioarjona.repositories;

import org.bson.types.ObjectId;
import org.example.reto4_ad_sergioarjona.entities.Reserva;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositorio de reservas de vuelos.
 */
@Repository
public interface ReservaRepository extends MongoRepository<Reserva, ObjectId> {

    /**
     * Busca reservas por email del usuario.
     *
     * @param email email del usuario.
     * @return lista de reservas del usuario.
     */
    List<Reserva> findByEmail(String email);

    /**
     * Busca reservas por codigo de vuelo.
     *
     * @param vueloCodigo codigo del vuelo.
     * @return lista de reservas del vuelo.
     */
    List<Reserva> findByVueloCodigo(String vueloCodigo);
}
