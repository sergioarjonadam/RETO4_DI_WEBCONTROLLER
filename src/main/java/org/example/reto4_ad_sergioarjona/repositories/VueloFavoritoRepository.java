package org.example.reto4_ad_sergioarjona.repositories;

import org.bson.types.ObjectId;
import org.example.reto4_ad_sergioarjona.entities.VueloFavorito;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio para operaciones de favoritos.
 */
@Repository
public interface VueloFavoritoRepository extends MongoRepository<VueloFavorito, ObjectId> {

    List<VueloFavorito> findByUsuarioEmail(String usuarioEmail);

    Optional<VueloFavorito> findByUsuarioEmailAndVueloId(String usuarioEmail, String vueloId);

    void deleteByUsuarioEmailAndVueloId(String usuarioEmail, String vueloId);

    boolean existsByUsuarioEmailAndVueloId(String usuarioEmail, String vueloId);
}
