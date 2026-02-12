package org.example.reto4_ad_sergioarjona.entities;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Entidad de usuario para autenticacion basica.
 */
@Data
@Document(collection = "users")
public class UserDB {
    @Id
    private String _id;
    private String email;
    private String password;
}
