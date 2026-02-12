package org.example.reto4_ad_sergioarjona.entities;

import lombok.Data;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * Entidad de reserva de vuelo almacenada en MongoDB.
 */
@Data
@Document(collection = "reservas")
public class Reserva {
    @Id
    private ObjectId _id;
    private String vuelo_codigo;
    private String nombre_pasajero;
    private String email;
    private LocalDateTime fecha_reserva;
    private Integer asientos_reservados;
    private Double precio_total;
}
