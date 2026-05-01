package com.sga.sistema_gestion_academica.controller;

import com.sga.sistema_gestion_academica.model.Usuario;
import com.sga.sistema_gestion_academica.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/cambiar-password")
    public String mostrarCambioPassword() {
        return "auth/cambiar-password";
    }

    @PostMapping("/cambiar-password")
    public String procesarCambioPassword(Authentication authentication,
                                         @RequestParam String passwordActual,
                                         @RequestParam String passwordNueva,
                                         @RequestParam String passwordConfirmar,
                                         Model model) {
        Usuario usuario = usuarioRepository.findByUsername(authentication.getName())
                .orElseThrow();

        if (!passwordEncoder.matches(passwordActual, usuario.getPassword())) {
            model.addAttribute("error", "La contrasenia actual es incorrecta.");
            return "auth/cambiar-password";
        }
        if (passwordNueva == null || passwordNueva.length() < 8) {
            model.addAttribute("error", "La nueva contrasenia debe tener al menos 8 caracteres.");
            return "auth/cambiar-password";
        }
        if (!passwordNueva.equals(passwordConfirmar)) {
            model.addAttribute("error", "La confirmacion no coincide con la nueva contrasenia.");
            return "auth/cambiar-password";
        }
        if (passwordNueva.equals(usuario.getDni())) {
            model.addAttribute("error", "La nueva contrasenia no puede ser igual al DNI.");
            return "auth/cambiar-password";
        }

        usuario.setPassword(passwordEncoder.encode(passwordNueva));
        usuario.setPasswordTemporal(false);
        usuarioRepository.save(usuario);

        return "redirect:/" + dashboardPorRol(usuario);
    }

    private String dashboardPorRol(Usuario u) {
        switch (u.getRol()) {
            case ADMIN: return "admin";
            case SECRETARIA: return "secretaria";
            case DIRECTOR: return "director";
            case DOCENTE: return "docente";
            case COORDINADOR_TOE: return "toe";
            case AUXILIAR: return "auxiliar";
            case ESTUDIANTE: return "estudiante";
            case PADRE: return "padre";
            default: return "";
        }
    }
}
