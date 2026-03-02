package org.example.reto4_ad_sergioarjona.services;

import org.example.reto4_ad_sergioarjona.entities.UserDB;
import org.example.reto4_ad_sergioarjona.repositories.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Servicio de operaciones sobre usuarios.
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Registra un nuevo usuario con rol USER.
     *
     * @param nombre nombre del usuario.
     * @param email email del usuario.
     * @param password password sin encriptar.
     * @return usuario creado.
     */
    public UserDB registerUser(String nombre, String email, String password) {
        UserDB user = new UserDB();
        user.setNombre(nombre);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(UserDB.ROLE_USER);
        return userRepository.save(user);
    }

    /**
     * Busca un usuario por email.
     *
     * @param email email del usuario.
     * @return usuario encontrado si existe.
     */
    public Optional<UserDB> findByEmail(String email) {
        return userRepository.findUserDBByEmail(email);
    }

    /**
     * Verifica si existe un usuario con el email dado.
     *
     * @param email email a verificar.
     * @return true si existe.
     */
    public boolean existsByEmail(String email) {
        return userRepository.findUserDBByEmail(email).isPresent();
    }

    /**
     * Cuenta el total de usuarios.
     *
     * @return numero total de usuarios.
     */
    public long count() {
        return userRepository.count();
    }
}
