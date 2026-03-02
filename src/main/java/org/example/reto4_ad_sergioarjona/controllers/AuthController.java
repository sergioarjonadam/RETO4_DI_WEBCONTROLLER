package org.example.reto4_ad_sergioarjona.controllers;

import org.example.reto4_ad_sergioarjona.services.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador para autenticacion y registro de usuarios.
 */
@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Muestra la pagina de login.
     *
     * @param error indica si hubo error de autenticacion.
     * @param logout indica si se cerro sesion.
     * @param model modelo para la vista.
     * @return nombre de la plantilla.
     */
    @GetMapping("/login")
    public String login(
            @RequestParam(required = false) String error,
            @RequestParam(required = false) String logout,
            Model model) {

        model.addAttribute("pageTitle", "Iniciar Sesión");

        if (error != null) {
            model.addAttribute("errorMessage", "Email o contraseña incorrectos");
        }
        if (logout != null) {
            model.addAttribute("successMessage", "Has cerrado sesión correctamente");
        }

        return "auth/login";
    }

    /**
     * Muestra la pagina de registro.
     *
     * @param model modelo para la vista.
     * @return nombre de la plantilla.
     */
    @GetMapping("/registro")
    public String registro(Model model) {
        model.addAttribute("pageTitle", "Crear cuenta");
        return "auth/registro";
    }

    /**
     * Procesa el registro de un nuevo usuario.
     *
     * @param nombre nombre del usuario.
     * @param email email del usuario.
     * @param password password del usuario.
     * @param confirmPassword confirmacion del password.
     * @param redirectAttributes atributos para redireccion.
     * @param model modelo para la vista.
     * @return redireccion o vista de registro.
     */
    @PostMapping("/registro")
    public String procesarRegistro(
            @RequestParam String nombre,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String confirmPassword,
            RedirectAttributes redirectAttributes,
            Model model) {

        model.addAttribute("pageTitle", "Crear cuenta");
        model.addAttribute("nombre", nombre);
        model.addAttribute("email", email);

        if (nombre == null || nombre.isBlank()) {
            model.addAttribute("errorMessage", "El nombre es obligatorio");
            return "auth/registro";
        }

        if (email == null || email.isBlank()) {
            model.addAttribute("errorMessage", "El email es obligatorio");
            return "auth/registro";
        }

        if (password == null || password.length() < 6) {
            model.addAttribute("errorMessage", "La contraseña debe tener al menos 6 caracteres");
            return "auth/registro";
        }

        if (!password.equals(confirmPassword)) {
            model.addAttribute("errorMessage", "Las contraseñas no coinciden");
            return "auth/registro";
        }

        if (userService.existsByEmail(email)) {
            model.addAttribute("errorMessage", "Ya existe una cuenta con este email");
            return "auth/registro";
        }

        userService.registerUser(nombre, email, password);
        redirectAttributes.addFlashAttribute("successMessage", "Cuenta creada correctamente. Ya puedes iniciar sesión.");

        return "redirect:/login";
    }
}
