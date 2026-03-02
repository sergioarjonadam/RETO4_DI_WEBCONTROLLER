package org.example.reto4_ad_sergioarjona.controllers;

import org.example.reto4_ad_sergioarjona.entities.Aeropuerto;
import org.example.reto4_ad_sergioarjona.entities.Vuelo;
import org.example.reto4_ad_sergioarjona.services.AeropuertoService;
import org.example.reto4_ad_sergioarjona.services.FavoritoService;
import org.example.reto4_ad_sergioarjona.services.VueloService;
import org.example.reto4_ad_sergioarjona.utils.GeoUtils;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Controlador MVC para las vistas de vuelos.
 */
@Controller
@RequestMapping("/vuelos")
public class VueloWebController {

    private final VueloService vueloService;
    private final AeropuertoService aeropuertoService;
    private final FavoritoService favoritoService;

    public VueloWebController(VueloService vueloService, AeropuertoService aeropuertoService,
                              FavoritoService favoritoService) {
        this.vueloService = vueloService;
        this.aeropuertoService = aeropuertoService;
        this.favoritoService = favoritoService;
    }

    /**
     * Muestra el listado de vuelos con filtros opcionales.
     */
    @GetMapping
    public String listarVuelos(
            @RequestParam(required = false) String origen,
            @RequestParam(required = false) String destino,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam(required = false) String aerolinea,
            @RequestParam(required = false) Double precioMin,
            @RequestParam(required = false) Double precioMax,
            @RequestParam(required = false) String ordenarPor,
            @RequestParam(required = false) String direccion,
            Model model) {

        List<Vuelo> vuelos = vueloService.buscarConFiltrosAvanzados(
                origen, destino, fecha, aerolinea, precioMin, precioMax, ordenarPor, direccion);
        Map<String, Aeropuerto> aeropuertosMap = aeropuertoService.findAllAsMap();

        model.addAttribute("pageTitle", "Buscar Vuelos");
        model.addAttribute("vuelos", vuelos);
        model.addAttribute("aeropuertosMap", aeropuertosMap);
        model.addAttribute("aeropuertos", aeropuertoService.findAll());
        model.addAttribute("aerolineas", vueloService.getAerolineasDisponibles());
        model.addAttribute("filtroOrigen", origen);
        model.addAttribute("filtroDestino", destino);
        model.addAttribute("filtroFecha", fecha);
        model.addAttribute("filtroAerolinea", aerolinea);
        model.addAttribute("filtroPrecioMin", precioMin);
        model.addAttribute("filtroPrecioMax", precioMax);
        model.addAttribute("ordenarPor", ordenarPor);
        model.addAttribute("direccion", direccion);

        return "vuelos/lista";
    }

    /**
     * Muestra el detalle de un vuelo con mapa de ruta.
     */
    @GetMapping("/{id}")
    public String detalleVuelo(@PathVariable String id, 
                               @AuthenticationPrincipal UserDetails user,
                               Model model) {
        Vuelo vuelo = vueloService.findById(id);
        Aeropuerto origen = aeropuertoService.findById(vuelo.getOrigenId());
        Aeropuerto destino = aeropuertoService.findById(vuelo.getDestinoId());

        model.addAttribute("pageTitle", "Vuelo " + vuelo.getCodigoVuelo());
        model.addAttribute("vuelo", vuelo);
        model.addAttribute("origen", origen);
        model.addAttribute("destino", destino);

        if (origen != null && destino != null) {
            double distanciaKm = GeoUtils.calcularDistanciaKm(
                    origen.getLatitud(), origen.getLongitud(),
                    destino.getLatitud(), destino.getLongitud());
            int duracionMin = GeoUtils.calcularDuracionMinutos(distanciaKm);

            model.addAttribute("distanciaKm", GeoUtils.formatearDistancia(distanciaKm));
            model.addAttribute("duracion", GeoUtils.formatearDuracion(duracionMin));

            if (vuelo.getFechaLlegada() != null && origen.getZonaHoraria() != null && destino.getZonaHoraria() != null
                    && !origen.getZonaHoraria().isBlank() && !destino.getZonaHoraria().isBlank()) {
                try {
                    java.time.LocalDateTime llegadaHoraLocalDestino = GeoUtils.convertirLlegadaAHoraLocalDestino(
                            vuelo.getFechaLlegada(), origen.getZonaHoraria(), destino.getZonaHoraria());
                    model.addAttribute("llegadaHoraLocalDestino", llegadaHoraLocalDestino);
                } catch (Exception ignored) {
                    model.addAttribute("llegadaHoraLocalDestino", null);
                }
            }
        }

        boolean esFavorito = false;
        if (user != null) {
            esFavorito = favoritoService.isFavorito(user.getUsername(), id);
        }
        model.addAttribute("esFavorito", esFavorito);

        return "vuelos/detalle";
    }
}
