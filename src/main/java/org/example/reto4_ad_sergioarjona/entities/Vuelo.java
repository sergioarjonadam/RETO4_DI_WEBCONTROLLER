package org.example.reto4_ad_sergioarjona.entities;

import lombok.Data;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * Entidad de vuelo almacenada en MongoDB.
 */
@Data
@Document(collection = "vuelos")
public class Vuelo {
    @Id
    private ObjectId _id;
    private String codigo_vuelo;
    private String aerolinea;
    private String origen_id;
    private String destino_id;
    private LocalDateTime fecha_salida;
    private LocalDateTime fecha_llegada;
    private Double precio;
    private Integer asientos_disponibles;
    private String estado;
}
