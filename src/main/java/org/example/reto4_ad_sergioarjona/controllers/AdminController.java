package org.example.reto4_ad_sergioarjona.controllers;

import org.example.reto4_ad_sergioarjona.dto.AdminDashboardDTO;
import org.example.reto4_ad_sergioarjona.entities.Aeropuerto;
import org.example.reto4_ad_sergioarjona.entities.Vuelo;
import org.example.reto4_ad_sergioarjona.services.AdminEstadisticasService;
import org.example.reto4_ad_sergioarjona.services.AeropuertoService;
import org.example.reto4_ad_sergioarjona.services.ReservaVueloService;
import org.example.reto4_ad_sergioarjona.services.UserService;
import org.example.reto4_ad_sergioarjona.services.VueloService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Controlador para el panel de administracion.
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final VueloService vueloService;
    private final AeropuertoService aeropuertoService;
    private final ReservaVueloService reservaVueloService;
    private final UserService userService;
    private final AdminEstadisticasService adminEstadisticasService;

    public AdminController(VueloService vueloService, AeropuertoService aeropuertoService,
                           ReservaVueloService reservaVueloService, UserService userService,
                           AdminEstadisticasService adminEstadisticasService) {
        this.vueloService = vueloService;
        this.aeropuertoService = aeropuertoService;
        this.reservaVueloService = reservaVueloService;
        this.userService = userService;
        this.adminEstadisticasService = adminEstadisticasService;
    }

    /**
     * Muestra el dashboard de administracion con graficas.
     */
    @GetMapping
    public String dashboard(Model model) {
        AdminDashboardDTO stats = adminEstadisticasService.getDashboardStats();

        model.addAttribute("pageTitle", "Panel de Administración");
        model.addAttribute("stats", stats);
        model.addAttribute("totalVuelos", stats.getTotalVuelos());
        model.addAttribute("totalAeropuertos", stats.getTotalAeropuertos());
        model.addAttribute("totalReservas", stats.getTotalReservas());
        model.addAttribute("totalUsuarios", stats.getTotalUsuarios());

        return "admin/dashboard";
    }

    // ==================== VUELOS ====================

    /**
     * Lista todos los vuelos para administracion.
     */
    @GetMapping("/vuelos")
    public String listarVuelos(Model model) {
        model.addAttribute("pageTitle", "Gestión de Vuelos");
        model.addAttribute("vuelos", vueloService.findAll());
        model.addAttribute("aeropuertosMap", aeropuertoService.findAllAsMap());

        return "admin/vuelos/lista";
    }

    /**
     * Muestra el formulario de creacion de vuelo.
     */
    @GetMapping("/vuelos/nuevo")
    public String nuevoVuelo(Model model) {
        model.addAttribute("pageTitle", "Nuevo Vuelo");
        model.addAttribute("vuelo", new Vuelo());
        model.addAttribute("aeropuertos", aeropuertoService.findAll());
        model.addAttribute("aerolineas", vueloService.getAerolineasParaFormulario());
        model.addAttribute("modoEdicion", false);

        return "admin/vuelos/form";
    }

    /**
     * Muestra el formulario de edicion de vuelo.
     */
    @GetMapping("/vuelos/editar/{id}")
    public String editarVuelo(@PathVariable String id, Model model) {
        Vuelo vuelo = vueloService.findById(id);

        model.addAttribute("pageTitle", "Editar Vuelo");
        model.addAttribute("vuelo", vuelo);
        model.addAttribute("aeropuertos", aeropuertoService.findAll());
        model.addAttribute("aerolineas", vueloService.getAerolineasParaFormulario());
        model.addAttribute("modoEdicion", true);

        return "admin/vuelos/form";
    }

    /**
     * Guarda un vuelo (crear o actualizar).
     */
    @PostMapping("/vuelos/guardar")
    public String guardarVuelo(
            @RequestParam(required = false) String id,
            @RequestParam(required = false) String codigoVuelo,
            @RequestParam String aerolinea,
            @RequestParam String origenId,
            @RequestParam String destinoId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaSalida,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaLlegada,
            @RequestParam Double precio,
            @RequestParam Integer asientosDisponibles,
            @RequestParam String estado,
            RedirectAttributes redirectAttributes) {

        try {
            Vuelo vuelo;
            if (id != null && !id.isBlank()) {
                vuelo = vueloService.findById(id);
            } else {
                vuelo = new Vuelo();
            }

            if (id == null || id.isBlank()) {
                vuelo.setCodigoVuelo(vueloService.generarCodigoVuelo(aerolinea));
            } else {
                vuelo.setCodigoVuelo(codigoVuelo != null ? codigoVuelo.trim() : vuelo.getCodigoVuelo());
            }
            vuelo.setAerolinea(aerolinea);
            vuelo.setOrigenId(origenId);
            vuelo.setDestinoId(destinoId);
            vuelo.setFechaSalida(fechaSalida);
            vuelo.setFechaLlegada(fechaLlegada);
            vuelo.setPrecio(precio);
            vuelo.setAsientosDisponibles(asientosDisponibles);
            vuelo.setEstado(estado);

            vueloService.save(vuelo);
            redirectAttributes.addFlashAttribute("successMessage", "Vuelo guardado correctamente");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error al guardar: " + e.getMessage());
        }

        return "redirect:/admin/vuelos";
    }

    /**
     * Elimina un vuelo.
     */
    @PostMapping("/vuelos/eliminar/{id}")
    public String eliminarVuelo(@PathVariable String id, RedirectAttributes redirectAttributes) {
        try {
            vueloService.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Vuelo eliminado correctamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error al eliminar: " + e.getMessage());
        }

        return "redirect:/admin/vuelos";
    }

    // ==================== AEROPUERTOS ====================

    /**
     * Lista todos los aeropuertos para administracion.
     */
    @GetMapping("/aeropuertos")
    public String listarAeropuertos(Model model) {
        model.addAttribute("pageTitle", "Gestión de Aeropuertos");
        model.addAttribute("aeropuertos", aeropuertoService.findAll());

        return "admin/aeropuertos/lista";
    }

    /**
     * Muestra el formulario de creacion de aeropuerto.
     */
    @GetMapping("/aeropuertos/nuevo")
    public String nuevoAeropuerto(Model model) {
        model.addAttribute("pageTitle", "Nuevo Aeropuerto");
        model.addAttribute("aeropuerto", new Aeropuerto());
        model.addAttribute("modoEdicion", false);

        return "admin/aeropuertos/form";
    }

    /**
     * Muestra el formulario de edicion de aeropuerto.
     */
    @GetMapping("/aeropuertos/editar/{id}")
    public String editarAeropuerto(@PathVariable String id, Model model) {
        Aeropuerto aeropuerto = aeropuertoService.findByIdOrThrow(id);

        model.addAttribute("pageTitle", "Editar Aeropuerto");
        model.addAttribute("aeropuerto", aeropuerto);
        model.addAttribute("modoEdicion", true);

        return "admin/aeropuertos/form";
    }

    /**
     * Guarda un aeropuerto (crear o actualizar).
     */
    @PostMapping("/aeropuertos/guardar")
    public String guardarAeropuerto(
            @RequestParam String codigo,
            @RequestParam String nombre,
            @RequestParam String ciudad,
            @RequestParam String pais,
            @RequestParam Double latitud,
            @RequestParam Double longitud,
            @RequestParam String zonaHoraria,
            @RequestParam(required = false) String modoEdicion,
            RedirectAttributes redirectAttributes) {

        try {
            Aeropuerto aeropuerto;
            if ("true".equals(modoEdicion)) {
                aeropuerto = aeropuertoService.findById(codigo);
                if (aeropuerto == null) {
                    aeropuerto = new Aeropuerto();
                    aeropuerto.setId(codigo);
                }
            } else {
                aeropuerto = new Aeropuerto();
                aeropuerto.setId(codigo);
            }

            aeropuerto.setNombre(nombre);
            aeropuerto.setCiudad(ciudad);
            aeropuerto.setPais(pais);
            aeropuerto.setLatitud(latitud);
            aeropuerto.setLongitud(longitud);
            aeropuerto.setZonaHoraria(zonaHoraria);

            aeropuertoService.save(aeropuerto);
            redirectAttributes.addFlashAttribute("successMessage", "Aeropuerto guardado correctamente");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error al guardar: " + e.getMessage());
        }

        return "redirect:/admin/aeropuertos";
    }

    /**
     * Elimina un aeropuerto.
     */
    @PostMapping("/aeropuertos/eliminar/{id}")
    public String eliminarAeropuerto(@PathVariable String id, RedirectAttributes redirectAttributes) {
        try {
            aeropuertoService.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Aeropuerto eliminado correctamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error al eliminar: " + e.getMessage());
        }

        return "redirect:/admin/aeropuertos";
    }
}
