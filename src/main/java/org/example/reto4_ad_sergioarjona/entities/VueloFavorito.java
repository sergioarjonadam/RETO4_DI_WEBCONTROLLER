package org.example.reto4_ad_sergioarjona.entities;

import lombok.Data;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;

/**
 * Entidad para almacenar vuelos favoritos de usuarios.
 */
@Data
@Document(collection = "favoritos")
public class VueloFavorito {
    @Id
    private ObjectId id;

    @Field("usuario_email")
    private String usuarioEmail;

    @Field("vuelo_id")
    private String vueloId;

    @Field("fecha_agregado")
    private LocalDateTime fechaAgregado;

    public VueloFavorito() {
    }

    public VueloFavorito(String usuarioEmail, String vueloId) {
        this.usuarioEmail = usuarioEmail;
        this.vueloId = vueloId;
        this.fechaAgregado = LocalDateTime.now();
    }
}
