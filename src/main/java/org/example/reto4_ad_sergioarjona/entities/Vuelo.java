package org.example.reto4_ad_sergioarjona.entities;

import lombok.Data;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;

/**
 * Entidad de vuelo almacenada en MongoDB.
 */
@Data
@Document(collection = "vuelos")
public class Vuelo {
    @Id
    private ObjectId id;

    @Field("codigo_vuelo")
    private String codigoVuelo;

    private String aerolinea;

    @Field("origen_id")
    private String origenId;

    @Field("destino_id")
    private String destinoId;

    @Field("fecha_salida")
    private LocalDateTime fechaSalida;

    @Field("fecha_llegada")
    private LocalDateTime fechaLlegada;

    private Double precio;

    @Field("asientos_disponibles")
    private Integer asientosDisponibles;

    private String estado;

    /**
     * Devuelve el estado efectivo del vuelo considerando la fecha actual.
     * Si el vuelo esta cancelado, devuelve "CANCELADO".
     * Si la fecha de salida ya paso, devuelve "FINALIZADO".
     * En caso contrario, devuelve el estado original en mayusculas.
     */
    @Transient
    public String getEstadoEfectivo() {
        if ("cancelado".equalsIgnoreCase(this.estado)) {
            return "CANCELADO";
        }
        if (this.fechaSalida != null && this.fechaSalida.isBefore(LocalDateTime.now())) {
            return "FINALIZADO";
        }
        return this.estado != null ? this.estado.toUpperCase() : "PROGRAMADO";
    }

    /**
     * Indica si el vuelo puede ser reservado.
     * Un vuelo es reservable si:
     * - No esta cancelado ni finalizado
     * - Tiene asientos disponibles
     * - La fecha de salida no ha pasado
     */
    @Transient
    public boolean isReservable() {
        String estadoActual = getEstadoEfectivo();
        if ("cancelado".equalsIgnoreCase(estadoActual) || "finalizado".equalsIgnoreCase(estadoActual)) {
            return false;
        }
        if (this.asientosDisponibles == null || this.asientosDisponibles <= 0) {
            return false;
        }
        return true;
    }
}
