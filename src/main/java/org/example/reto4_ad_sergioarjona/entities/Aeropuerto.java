package org.example.reto4_ad_sergioarjona.entities;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

/**
 * Entidad de aeropuerto almacenada en MongoDB.
 */
@Data
@Document(collection = "aeropuertos")
public class Aeropuerto {
    @Id
    private String id;

    private String nombre;
    private String ciudad;
    private String pais;
    private Double latitud;
    private Double longitud;

    @Field("zonas_horaria")
    private String zonaHoraria;
}
