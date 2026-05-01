package com.sga.sistema_gestion_academica.controller;

import com.sga.sistema_gestion_academica.model.enums.EstadoMatricula;
import com.sga.sistema_gestion_academica.model.enums.Genero;
import com.sga.sistema_gestion_academica.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/secretaria")
@RequiredArgsConstructor
public class SecretariaController {

    private final EstudianteService estudianteService;
    private final MatriculaService matriculaService;
    private final SeccionService seccionService;
    private final AnioAcademicoService anioAcademicoService;

    @GetMapping
    public String dashboard() {
        return "secretaria/dashboard";
    }

    // ===== ESTUDIANTES =====

    @GetMapping("/estudiantes")
    public String listarEstudiantes(Model model,
                                    @RequestParam(required = false) Long seccionId) {
        var lista = (seccionId == null)
                ? estudianteService.listarTodos()
                : estudianteService.listarPorSeccion(seccionId);
        model.addAttribute("estudiantes", lista);
        model.addAttribute("secciones", seccionService.listarTodas());
        model.addAttribute("seccionFiltro", seccionId);
        return "secretaria/estudiantes/list";
    }

    @GetMapping("/estudiantes/nuevo")
    public String formNuevoEstudiante(Model model) {
        model.addAttribute("grados", seccionService.listarGrados());
        model.addAttribute("secciones", seccionService.listarTodas());
        model.addAttribute("generos", Genero.values());
        return "secretaria/estudiantes/form";
    }

    @PostMapping("/estudiantes")
    public String crearEstudiante(@RequestParam String dni,
                                  @RequestParam String nombres,
                                  @RequestParam String apellidos,
                                  @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaNacimiento,
                                  @RequestParam(required = false) Genero genero,
                                  @RequestParam(required = false) String direccion,
                                  @RequestParam Long gradoId,
                                  @RequestParam Long seccionId,
                                  @RequestParam String dniPadre,
                                  @RequestParam String nombresPadre,
                                  @RequestParam String apellidosPadre,
                                  @RequestParam(required = false) String telefonoPadre,
                                  @RequestParam(required = false) String correoPadre,
                                  @RequestParam(required = false) String direccionPadre,
                                  @RequestParam(required = false, defaultValue = "Padre") String parentescoPadre,
                                  RedirectAttributes ra) {
        try {
            estudianteService.crear(dni, nombres, apellidos, fechaNacimiento, genero, direccion,
                    gradoId, seccionId,
                    dniPadre, nombresPadre, apellidosPadre, telefonoPadre, correoPadre, direccionPadre, parentescoPadre);
            ra.addFlashAttribute("ok", "Estudiante registrado. Si el padre era nuevo, tambien se creo su usuario.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/secretaria/estudiantes";
    }

    @GetMapping("/estudiantes/editar/{id}")
    public String formEditarEstudiante(@PathVariable Long id, Model model) {
        model.addAttribute("estudiante", estudianteService.obtener(id).orElseThrow());
        model.addAttribute("grados", seccionService.listarGrados());
        model.addAttribute("secciones", seccionService.listarTodas());
        model.addAttribute("generos", Genero.values());
        return "secretaria/estudiantes/edit";
    }

    @PostMapping("/estudiantes/{id}")
    public String actualizarEstudiante(@PathVariable Long id,
                                       @RequestParam String nombres,
                                       @RequestParam String apellidos,
                                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaNacimiento,
                                       @RequestParam(required = false) Genero genero,
                                       @RequestParam(required = false) String direccion,
                                       @RequestParam Long gradoId,
                                       @RequestParam Long seccionId,
                                       RedirectAttributes ra) {
        try {
            estudianteService.actualizar(id, nombres, apellidos, fechaNacimiento, genero, direccion, gradoId, seccionId);
            ra.addFlashAttribute("ok", "Estudiante actualizado.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/secretaria/estudiantes";
    }

    // ===== MATRICULAS =====

    @GetMapping("/matriculas")
    public String listarMatriculas(Model model) {
        model.addAttribute("matriculas", matriculaService.listarTodas());
        return "secretaria/matriculas/list";
    }

    @GetMapping("/matriculas/nuevo")
    public String formNuevaMatricula(Model model) {
        model.addAttribute("estudiantes", estudianteService.listarTodos());
        model.addAttribute("anios", anioAcademicoService.listarTodos());
        return "secretaria/matriculas/form";
    }

    @PostMapping("/matriculas")
    public String crearMatricula(@RequestParam Long estudianteId,
                                 @RequestParam Long anioId,
                                 @RequestParam(required = false) String observaciones,
                                 RedirectAttributes ra) {
        try {
            matriculaService.crear(estudianteId, anioId, observaciones);
            ra.addFlashAttribute("ok", "Matricula creada.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/secretaria/matriculas";
    }

    @PostMapping("/matriculas/{id}/retirar")
    public String retirarMatricula(@PathVariable Long id,
                                   @RequestParam(required = false) String observaciones,
                                   RedirectAttributes ra) {
        matriculaService.cambiarEstado(id, EstadoMatricula.RETIRADO, observaciones);
        ra.addFlashAttribute("ok", "Matricula marcada como RETIRADO.");
        return "redirect:/secretaria/matriculas";
    }

    @PostMapping("/matriculas/{id}/trasladar")
    public String trasladarMatricula(@PathVariable Long id,
                                     @RequestParam(required = false) String observaciones,
                                     RedirectAttributes ra) {
        matriculaService.cambiarEstado(id, EstadoMatricula.TRASLADADO, observaciones);
        ra.addFlashAttribute("ok", "Matricula marcada como TRASLADADO.");
        return "redirect:/secretaria/matriculas";
    }

    // ===== REPORTES (placeholder, se completa en doc/15) =====

    @GetMapping("/reportes")
    public String reportesIndex() {
        return "secretaria/reportes/index";
    }
}
