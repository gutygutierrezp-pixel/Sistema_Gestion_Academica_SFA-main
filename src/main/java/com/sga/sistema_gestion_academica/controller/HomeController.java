package com.sga.sistema_gestion_academica.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            return "redirect:/login";
        }
        for (GrantedAuthority a : authentication.getAuthorities()) {
            switch (a.getAuthority()) {
                case "ROLE_ADMIN": return "redirect:/admin";
                case "ROLE_SECRETARIA": return "redirect:/secretaria";
                case "ROLE_DIRECTOR": return "redirect:/director";
                case "ROLE_DOCENTE": return "redirect:/docente";
                case "ROLE_COORDINADOR_TOE": return "redirect:/toe";
                case "ROLE_AUXILIAR": return "redirect:/auxiliar";
                case "ROLE_ESTUDIANTE": return "redirect:/estudiante";
                case "ROLE_PADRE": return "redirect:/padre";
                default: break;
            }
        }
        return "redirect:/login";
    }

    @GetMapping("/error/403")
    public String forbidden() {
        return "error/403";
    }
}
