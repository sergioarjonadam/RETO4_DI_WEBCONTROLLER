package org.example.reto4_ad_sergioarjona.services;

import org.example.reto4_ad_sergioarjona.entities.VueloFavorito;
import org.example.reto4_ad_sergioarjona.entities.Vuelo;
import org.example.reto4_ad_sergioarjona.repositories.VueloFavoritoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio para gestionar vuelos favoritos de usuarios.
 */
@Service
public class FavoritoService {

    private final VueloFavoritoRepository favoritoRepository;
    private final VueloService vueloService;

    public FavoritoService(VueloFavoritoRepository favoritoRepository, VueloService vueloService) {
        this.favoritoRepository = favoritoRepository;
        this.vueloService = vueloService;
    }

    /**
     * Añade un vuelo a favoritos del usuario.
     *
     * @param usuarioEmail email del usuario.
     * @param vueloId id del vuelo.
     * @return el favorito creado.
     */
    public VueloFavorito addFavorito(String usuarioEmail, String vueloId) {
        if (isFavorito(usuarioEmail, vueloId)) {
            return favoritoRepository.findByUsuarioEmailAndVueloId(usuarioEmail, vueloId).orElse(null);
        }
        VueloFavorito favorito = new VueloFavorito(usuarioEmail, vueloId);
        return favoritoRepository.save(favorito);
    }

    /**
     * Elimina un vuelo de favoritos del usuario.
     *
     * @param usuarioEmail email del usuario.
     * @param vueloId id del vuelo.
     */
    @Transactional
    public void removeFavorito(String usuarioEmail, String vueloId) {
        favoritoRepository.deleteByUsuarioEmailAndVueloId(usuarioEmail, vueloId);
    }

    /**
     * Obtiene todos los vuelos favoritos de un usuario.
     *
     * @param usuarioEmail email del usuario.
     * @return lista de vuelos favoritos.
     */
    public List<Vuelo> getFavoritos(String usuarioEmail) {
        List<VueloFavorito> favoritos = favoritoRepository.findByUsuarioEmail(usuarioEmail);
        return favoritos.stream()
                .map(fav -> {
                    try {
                        return vueloService.findById(fav.getVueloId());
                    } catch (Exception e) {
                        return null;
                    }
                })
                .filter(v -> v != null)
                .collect(Collectors.toList());
    }

    /**
     * Verifica si un vuelo es favorito del usuario.
     *
     * @param usuarioEmail email del usuario.
     * @param vueloId id del vuelo.
     * @return true si es favorito.
     */
    public boolean isFavorito(String usuarioEmail, String vueloId) {
        return favoritoRepository.existsByUsuarioEmailAndVueloId(usuarioEmail, vueloId);
    }

    /**
     * Cuenta el total de favoritos de un usuario.
     *
     * @param usuarioEmail email del usuario.
     * @return numero de favoritos.
     */
    public long countFavoritos(String usuarioEmail) {
        return favoritoRepository.findByUsuarioEmail(usuarioEmail).size();
    }
}
