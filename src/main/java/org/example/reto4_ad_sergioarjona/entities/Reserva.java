package org.example.reto4_ad_sergioarjona.entities;

import lombok.Data;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;

/**
 * Entidad de reserva de vuelo almacenada en MongoDB.
 */
@Data
@Document(collection = "reservas")
public class Reserva {
    @Id
    private ObjectId id;

    @Field("vuelo_codigo")
    private String vueloCodigo;

    @Field("nombre_pasajero")
    private String nombrePasajero;

    private String email;

    @Field("fecha_reserva")
    private LocalDateTime fechaReserva;

    @Field("asientos_reservados")
    private Integer asientosReservados;

    @Field("precio_total")
    private Double precioTotal;

    @Field("origen_id")
    private String origenId;

    @Field("destino_id")
    private String destinoId;

    @Field("distancia_km")
    private Double distanciaKm;

    @Field("pais_origen")
    private String paisOrigen;

    @Field("pais_destino")
    private String paisDestino;

    @Field("fecha_vuelo")
    private LocalDateTime fechaVuelo;
}
