package org.example.reto4_ad_sergioarjona.controllers;

import org.example.reto4_ad_sergioarjona.dto.CreateReservaVueloRequestDTO;
import org.example.reto4_ad_sergioarjona.entities.Aeropuerto;
import org.example.reto4_ad_sergioarjona.entities.Reserva;
import org.example.reto4_ad_sergioarjona.entities.UserDB;
import org.example.reto4_ad_sergioarjona.entities.Vuelo;
import org.example.reto4_ad_sergioarjona.services.AeropuertoService;
import org.example.reto4_ad_sergioarjona.services.PdfService;
import org.example.reto4_ad_sergioarjona.services.ReservaVueloService;
import org.example.reto4_ad_sergioarjona.services.UserService;
import org.example.reto4_ad_sergioarjona.services.VueloService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Controlador MVC para las reservas de vuelos.
 */
@Controller
public class ReservaWebController {

    private final ReservaVueloService reservaVueloService;
    private final VueloService vueloService;
    private final AeropuertoService aeropuertoService;
    private final UserService userService;
    private final PdfService pdfService;

    public ReservaWebController(ReservaVueloService reservaVueloService, VueloService vueloService,
                                AeropuertoService aeropuertoService, UserService userService,
                                PdfService pdfService) {
        this.reservaVueloService = reservaVueloService;
        this.vueloService = vueloService;
        this.aeropuertoService = aeropuertoService;
        this.userService = userService;
        this.pdfService = pdfService;
    }

    /**
     * Muestra las reservas del usuario autenticado separadas en activas y pasadas.
     */
    @GetMapping("/mis-reservas")
    public String misReservas(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        String email = userDetails.getUsername();
        List<Reserva> reservas = reservaVueloService.findByEmail(email);
        Map<String, Aeropuerto> aeropuertosMap = aeropuertoService.findAllAsMap();

        LocalDateTime ahora = LocalDateTime.now();

        List<Reserva> reservasActivas = reservas.stream()
                .filter(r -> r.getFechaVuelo() == null || r.getFechaVuelo().isAfter(ahora))
                .collect(Collectors.toList());

        List<Reserva> reservasPasadas = reservas.stream()
                .filter(r -> r.getFechaVuelo() != null && r.getFechaVuelo().isBefore(ahora))
                .collect(Collectors.toList());

        model.addAttribute("pageTitle", "Mis Reservas");
        model.addAttribute("reservas", reservas);
        model.addAttribute("reservasActivas", reservasActivas);
        model.addAttribute("reservasPasadas", reservasPasadas);
        model.addAttribute("aeropuertosMap", aeropuertosMap);

        return "reservas/mis-reservas";
    }

    /**
     * Muestra el formulario de creacion de reserva.
     *
     * @param vueloId identificador del vuelo.
     * @param userDetails usuario autenticado.
     * @param model modelo para la vista.
     * @return nombre de la plantilla.
     */
    @GetMapping("/reservas/crear")
    public String mostrarFormularioReserva(
            @RequestParam String vueloId,
            @AuthenticationPrincipal UserDetails userDetails,
            Model model) {

        Vuelo vuelo = vueloService.findById(vueloId);
        Aeropuerto origen = aeropuertoService.findById(vuelo.getOrigenId());
        Aeropuerto destino = aeropuertoService.findById(vuelo.getDestinoId());

        String email = userDetails.getUsername();
        UserDB user = userService.findByEmail(email).orElse(null);

        model.addAttribute("pageTitle", "Crear Reserva");
        model.addAttribute("vuelo", vuelo);
        model.addAttribute("origen", origen);
        model.addAttribute("destino", destino);
        model.addAttribute("userEmail", email);
        model.addAttribute("userName", user != null ? user.getNombre() : "");

        return "reservas/crear";
    }

    /**
     * Procesa la creacion de una reserva.
     *
     * @param vueloId identificador del vuelo.
     * @param nombrePasajero nombre del pasajero.
     * @param email email del usuario.
     * @param asientos numero de asientos a reservar.
     * @param userDetails usuario autenticado.
     * @param redirectAttributes atributos para redireccion.
     * @param model modelo para la vista.
     * @return redireccion o vista de error.
     */
    @PostMapping("/reservas/crear")
    public String procesarReserva(
            @RequestParam String vueloId,
            @RequestParam String nombrePasajero,
            @RequestParam String email,
            @RequestParam Integer asientos,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes,
            Model model) {

        try {
            Vuelo vuelo = vueloService.findById(vueloId);

            CreateReservaVueloRequestDTO request = new CreateReservaVueloRequestDTO();
            request.setVueloCodigo(vuelo.getCodigoVuelo());
            request.setNombrePasajero(nombrePasajero);
            request.setEmail(userDetails.getUsername());
            request.setAsientosReservados(asientos);

            reservaVueloService.createReserva(request);

            redirectAttributes.addFlashAttribute("successMessage", 
                "Reserva creada correctamente para el vuelo " + vuelo.getCodigoVuelo());

            return "redirect:/mis-reservas";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/reservas/crear?vueloId=" + vueloId;
        }
    }

    /**
     * Cancela una reserva del usuario.
     *
     * @param id identificador de la reserva.
     * @param userDetails usuario autenticado.
     * @param redirectAttributes atributos para redireccion.
     * @return redireccion a mis reservas.
     */
    @PostMapping("/reservas/cancelar/{id}")
    public String cancelarReserva(
            @PathVariable String id,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {

        try {
            reservaVueloService.cancelarReserva(id, userDetails.getUsername());
            redirectAttributes.addFlashAttribute("successMessage", "Reserva cancelada correctamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/mis-reservas";
    }

    /**
     * Descarga el PDF de una reserva.
     */
    @GetMapping("/reservas/{id}/pdf")
    public ResponseEntity<byte[]> descargarPdf(
            @PathVariable String id,
            @AuthenticationPrincipal UserDetails userDetails) {

        Reserva reserva = reservaVueloService.findById(id);

        if (!reserva.getEmail().equals(userDetails.getUsername())) {
            return ResponseEntity.status(403).build();
        }

        try {
            byte[] pdfBytes = pdfService.generarPdfReserva(reserva);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", 
                    "reserva-" + reserva.getVueloCodigo() + ".pdf");

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(pdfBytes);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
