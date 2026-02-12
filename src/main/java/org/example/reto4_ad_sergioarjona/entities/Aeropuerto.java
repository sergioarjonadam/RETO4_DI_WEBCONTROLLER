package org.example.reto4_ad_sergioarjona.entities;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Entidad de aeropuerto almacenada en MongoDB.
 */
@Data
@Document(collection = "aeropuertos")
public class Aeropuerto {
    @Id
    private String _id;
    private String nombre;
    private String ciudad;
    private String pais;
    private Double latitud;
    private Double longitud;
    private String zonas_horaria;
}
