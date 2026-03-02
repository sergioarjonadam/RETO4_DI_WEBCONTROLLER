package org.example.reto4_ad_sergioarjona.controllers;

import org.example.reto4_ad_sergioarjona.dto.EstadisticasUsuarioDTO;
import org.example.reto4_ad_sergioarjona.entities.Reserva;
import org.example.reto4_ad_sergioarjona.services.EstadisticasService;
import org.example.reto4_ad_sergioarjona.services.ReservaVueloService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

/**
 * Controlador para estadisticas del usuario.
 */
@Controller
@RequestMapping("/estadisticas")
public class EstadisticasController {

    private final EstadisticasService estadisticasService;
    private final ReservaVueloService reservaService;

    public EstadisticasController(EstadisticasService estadisticasService, ReservaVueloService reservaService) {
        this.estadisticasService = estadisticasService;
        this.reservaService = reservaService;
    }

    @GetMapping
    public String dashboard(@AuthenticationPrincipal UserDetails user, Model model) {
        String email = user.getUsername();
        EstadisticasUsuarioDTO stats = estadisticasService.getEstadisticas(email);
        List<Reserva> reservas = reservaService.findByEmail(email);

        model.addAttribute("stats", stats);
        model.addAttribute("reservas", reservas);

        return "estadisticas/dashboard";
    }
}
