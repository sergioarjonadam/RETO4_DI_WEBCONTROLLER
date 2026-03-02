package org.example.reto4_ad_sergioarjona.entities;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Entidad de usuario para autenticacion con roles.
 */
@Data
@Document(collection = "users")
public class UserDB {
    @Id
    private String id;

    private String nombre;
    private String email;
    private String password;
    private String role;

    public static final String ROLE_USER = "USER";
    public static final String ROLE_ADMIN = "ADMIN";
}
