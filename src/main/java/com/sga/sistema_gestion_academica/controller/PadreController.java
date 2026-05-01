package com.sga.sistema_gestion_academica.controller;

import com.sga.sistema_gestion_academica.model.Estudiante;
import com.sga.sistema_gestion_academica.model.PadreFamilia;
import com.sga.sistema_gestion_academica.repository.EstudianteRepository;
import com.sga.sistema_gestion_academica.repository.PadreFamiliaRepository;
import com.sga.sistema_gestion_academica.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/padre")
@RequiredArgsConstructor
public class PadreController {

    private final UsuarioRepository usuarioRepository;
    private final PadreFamiliaRepository padreFamiliaRepository;
    private final EstudianteRepository estudianteRepository;

    @GetMapping
    public String dashboard(Authentication authentication, Model model) {
        var usuario = usuarioRepository.findByUsername(authentication.getName()).orElseThrow();
        PadreFamilia padre = padreFamiliaRepository.findByUsuarioId(usuario.getId()).orElse(null);
        List<Estudiante> hijos = padre == null ? List.of() : estudianteRepository.findByPadreId(padre.getId());
        model.addAttribute("padre", padre);
        model.addAttribute("hijos", hijos);
        return "padre/dashboard";
    }
}
