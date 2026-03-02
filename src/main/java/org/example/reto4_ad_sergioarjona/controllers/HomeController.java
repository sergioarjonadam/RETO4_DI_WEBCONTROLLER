package org.example.reto4_ad_sergioarjona.controllers;

import org.example.reto4_ad_sergioarjona.services.AeropuertoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controlador para la pagina principal.
 */
@Controller
public class HomeController {

    private final AeropuertoService aeropuertoService;

    public HomeController(AeropuertoService aeropuertoService) {
        this.aeropuertoService = aeropuertoService;
    }

    /**
     * Muestra la pagina principal con el buscador de vuelos.
     *
     * @param model modelo para la vista.
     * @return nombre de la plantilla.
     */
    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("pageTitle", "Inicio");
        model.addAttribute("aeropuertos", aeropuertoService.findAll());
        return "index";
    }
}
