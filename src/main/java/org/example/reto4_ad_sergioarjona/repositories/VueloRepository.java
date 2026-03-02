package org.example.reto4_ad_sergioarjona.repositories;

import org.bson.types.ObjectId;
import org.example.reto4_ad_sergioarjona.entities.Vuelo;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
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

    /**
     * Busca vuelos por origen.
     */
    List<Vuelo> findByOrigenId(String origenId);

    /**
     * Busca vuelos por destino.
     */
    List<Vuelo> findByDestinoId(String destinoId);

    /**
     * Busca vuelos por origen y destino.
     */
    List<Vuelo> findByOrigenIdAndDestinoId(String origenId, String destinoId);

    /**
     * Busca vuelos por fecha de salida entre rangos.
     */
    List<Vuelo> findByFechaSalidaBetween(LocalDateTime inicio, LocalDateTime fin);

    /**
     * Busca vuelos por origen, destino y rango de fechas.
     */
    @Query("{ 'origen_id': ?0, 'destino_id': ?1, 'fecha_salida': { $gte: ?2, $lt: ?3 } }")
    List<Vuelo> findByOrigenDestinoAndFecha(String origenId, String destinoId, 
                                            LocalDateTime fechaInicio, LocalDateTime fechaFin);

    /**
     * Busca vuelos por aerolinea.
     */
    List<Vuelo> findByAerolinea(String aerolinea);

    /**
     * Busca vuelos por rango de precios.
     */
    List<Vuelo> findByPrecioBetween(Double precioMin, Double precioMax);

    /**
     * Busca vuelos por aerolinea y rango de precios.
     */
    @Query("{ 'aerolinea': ?0, 'precio': { $gte: ?1, $lte: ?2 } }")
    List<Vuelo> findByAerolineaAndPrecioBetween(String aerolinea, Double precioMin, Double precioMax);

    /**
     * Devuelve todas las aerolineas distintas.
     */
    @Query(value = "{}", fields = "{ 'aerolinea': 1 }")
    List<Vuelo> findDistinctAerolineas();
}
