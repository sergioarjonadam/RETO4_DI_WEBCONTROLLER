package org.example.reto4_ad_sergioarjona.security;

import org.example.reto4_ad_sergioarjona.entities.UserDB;
import org.example.reto4_ad_sergioarjona.repositories.UserRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Servicio de carga de usuarios para Spring Security.
 */
@Service
public class AppUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public AppUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Carga un usuario por su email.
     *
     * @param username email del usuario.
     * @return detalles de usuario para autenticacion.
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserDB currentUser = userRepository.findUserDBByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));

        String role = currentUser.getRole() != null ? currentUser.getRole() : UserDB.ROLE_USER;

        return User.withUsername(currentUser.getEmail())
                .password(currentUser.getPassword())
                .roles(role)
                .build();
    }
}
