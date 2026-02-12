package org.example.reto4_ad_sergioarjona.repositories;

import org.example.reto4_ad_sergioarjona.entities.UserDB;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repositorio de usuarios para autenticacion.
 */
@Repository
public interface UserRepository extends MongoRepository<UserDB, String> {

    /**
     * Busca un usuario por email.
     *
     * @param username email del usuario.
     * @return usuario encontrado si existe.
     */
    Optional<UserDB> findUserDBByEmail(String username);
}
