package org.example.reto4_ad_sergioarjona.controllers;

import org.example.reto4_ad_sergioarjona.entities.Vuelo;
import org.example.reto4_ad_sergioarjona.services.AeropuertoService;
import org.example.reto4_ad_sergioarjona.services.FavoritoService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Controlador para gestionar vuelos favoritos.
 */
@Controller
@RequestMapping("/favoritos")
public class FavoritoController {

    private final FavoritoService favoritoService;
    private final AeropuertoService aeropuertoService;

    public FavoritoController(FavoritoService favoritoService, AeropuertoService aeropuertoService) {
        this.favoritoService = favoritoService;
        this.aeropuertoService = aeropuertoService;
    }

    @GetMapping
    public String listaFavoritos(@AuthenticationPrincipal UserDetails user, Model model) {
        String email = user.getUsername();
        List<Vuelo> favoritos = favoritoService.getFavoritos(email);

        model.addAttribute("vuelos", favoritos);
        model.addAttribute("aeropuertosMap", aeropuertoService.findAllAsMap());

        return "favoritos/lista";
    }

    @PostMapping("/add")
    public String addFavorito(@RequestParam String vueloId,
                              @AuthenticationPrincipal UserDetails user,
                              RedirectAttributes redirectAttributes) {
        String email = user.getUsername();
        favoritoService.addFavorito(email, vueloId);
        redirectAttributes.addFlashAttribute("mensaje", "Vuelo añadido a favoritos");
        return "redirect:/vuelos/" + vueloId;
    }

    @PostMapping("/remove")
    public String removeFavorito(@RequestParam String vueloId,
                                 @AuthenticationPrincipal UserDetails user,
                                 @RequestParam(required = false) String redirect,
                                 RedirectAttributes redirectAttributes) {
        String email = user.getUsername();
        favoritoService.removeFavorito(email, vueloId);
        redirectAttributes.addFlashAttribute("mensaje", "Vuelo eliminado de favoritos");

        if ("lista".equals(redirect)) {
            return "redirect:/favoritos";
        }
        return "redirect:/vuelos/" + vueloId;
    }
}
