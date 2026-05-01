package com.sga.sistema_gestion_academica.controller;

import com.sga.sistema_gestion_academica.model.*;
import com.sga.sistema_gestion_academica.model.enums.DiaSemana;
import com.sga.sistema_gestion_academica.model.enums.EstadoBimestre;
import com.sga.sistema_gestion_academica.model.enums.Rol;
import com.sga.sistema_gestion_academica.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalTime;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UsuarioService usuarioService;
    private final DocenteService docenteService;
    private final SeccionService seccionService;
    private final CursoService cursoService;
    private final BimestreService bimestreService;
    private final HorarioService horarioService;
    private final TipoTramiteService tipoTramiteService;
    private final DocenteSeccionCursoService dscService;

    @GetMapping
    public String dashboard() {
        return "admin/dashboard";
    }

    // ===== USUARIOS =====

    @GetMapping("/usuarios")
    public String listarUsuarios(Model model) {
        model.addAttribute("usuarios", usuarioService.listarTodos());
        return "admin/usuarios/list";
    }

    @GetMapping("/usuarios/nuevo")
    public String formNuevoUsuario(Model model) {
        model.addAttribute("usuario", new Usuario());
        model.addAttribute("roles", Rol.values());
        return "admin/usuarios/form";
    }

    @PostMapping("/usuarios")
    public String crearUsuario(@ModelAttribute Usuario usuario, RedirectAttributes ra) {
        try {
            usuarioService.crear(usuario);
            ra.addFlashAttribute("ok", "Usuario creado. Contrasenia inicial = DNI.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/usuarios";
    }

    @GetMapping("/usuarios/editar/{id}")
    public String formEditarUsuario(@PathVariable Long id, Model model) {
        model.addAttribute("usuario", usuarioService.obtener(id).orElseThrow());
        model.addAttribute("roles", Rol.values());
        model.addAttribute("editando", true);
        return "admin/usuarios/form";
    }

    @PostMapping("/usuarios/{id}")
    public String actualizarUsuario(@PathVariable Long id, @ModelAttribute Usuario usuario, RedirectAttributes ra) {
        usuarioService.actualizar(id, usuario);
        ra.addFlashAttribute("ok", "Usuario actualizado.");
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/usuarios/restablecer/{dni}")
    public String restablecerPassword(@PathVariable String dni, RedirectAttributes ra) {
        try {
            usuarioService.restablecerPassword(dni);
            ra.addFlashAttribute("ok", "Contrasenia restablecida al DNI. El usuario debera cambiarla al iniciar sesion.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/usuarios/{id}/cambiar-estado")
    public String cambiarEstadoUsuario(@PathVariable Long id, @RequestParam boolean activo,
                                       RedirectAttributes ra) {
        usuarioService.cambiarEstado(id, activo);
        ra.addFlashAttribute("ok", "Estado actualizado.");
        return "redirect:/admin/usuarios";
    }

    // ===== DOCENTES =====

    @GetMapping("/docentes")
    public String listarDocentes(Model model) {
        model.addAttribute("docentes", docenteService.listarTodos());
        return "admin/docentes/list";
    }

    @GetMapping("/docentes/nuevo")
    public String formNuevoDocente(Model model) {
        model.addAttribute("docente", new Docente());
        return "admin/docentes/form";
    }

    @PostMapping("/docentes")
    public String crearDocente(@ModelAttribute Docente docente,
                               @RequestParam String username,
                               RedirectAttributes ra) {
        try {
            docenteService.crear(docente, username);
            ra.addFlashAttribute("ok", "Docente registrado. Contrasenia inicial = DNI.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/docentes";
    }

    @GetMapping("/docentes/{id}/secciones")
    public String asignacionesDocente(@PathVariable Long id, Model model) {
        model.addAttribute("docente", docenteService.obtener(id).orElseThrow());
        model.addAttribute("asignaciones", dscService.listarPorDocente(id));
        model.addAttribute("secciones", seccionService.listarTodas());
        model.addAttribute("cursos", cursoService.listarTodos());
        model.addAttribute("anios", bimestreService.listarAnios());
        return "admin/docentes/secciones";
    }

    @PostMapping("/docentes/{id}/secciones")
    public String asignarDocente(@PathVariable Long id,
                                 @RequestParam Long seccionId,
                                 @RequestParam Long cursoId,
                                 @RequestParam Long anioId,
                                 RedirectAttributes ra) {
        try {
            dscService.crear(id, seccionId, cursoId, anioId);
            ra.addFlashAttribute("ok", "Asignacion creada.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/docentes/" + id + "/secciones";
    }

    @PostMapping("/docentes/{id}/secciones/{dscId}/eliminar")
    public String eliminarAsignacion(@PathVariable Long id, @PathVariable Long dscId,
                                     RedirectAttributes ra) {
        dscService.eliminar(dscId);
        ra.addFlashAttribute("ok", "Asignacion eliminada.");
        return "redirect:/admin/docentes/" + id + "/secciones";
    }

    // ===== SECCIONES =====

    @GetMapping("/secciones")
    public String listarSecciones(Model model) {
        model.addAttribute("secciones", seccionService.listarTodas());
        return "admin/secciones/list";
    }

    @GetMapping("/secciones/nuevo")
    public String formNuevaSeccion(Model model) {
        model.addAttribute("grados", seccionService.listarGrados());
        return "admin/secciones/form";
    }

    @PostMapping("/secciones")
    public String crearSeccion(@RequestParam Long gradoId,
                               @RequestParam String letra,
                               @RequestParam(required = false) String aula,
                               RedirectAttributes ra) {
        try {
            seccionService.crear(gradoId, letra, aula);
            ra.addFlashAttribute("ok", "Seccion creada.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/secciones";
    }

    // ===== CURSOS =====

    @GetMapping("/cursos")
    public String listarCursos(Model model) {
        model.addAttribute("cursos", cursoService.listarTodos());
        return "admin/cursos/list";
    }

    @GetMapping("/cursos/nuevo")
    public String formNuevoCurso(Model model) {
        model.addAttribute("curso", new Curso());
        return "admin/cursos/form";
    }

    @PostMapping("/cursos")
    public String crearCurso(@ModelAttribute Curso curso, RedirectAttributes ra) {
        try {
            cursoService.crear(curso);
            ra.addFlashAttribute("ok", "Curso creado.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/cursos";
    }

    // ===== HORARIOS =====

    @GetMapping("/horarios")
    public String listarHorarios(Model model) {
        model.addAttribute("horarios", horarioService.listarTodos());
        model.addAttribute("dias", DiaSemana.values());
        return "admin/horarios/list";
    }

    @GetMapping("/horarios/nuevo")
    public String formNuevoHorario(Model model) {
        model.addAttribute("dscList", dscService.listarTodos());
        model.addAttribute("dias", DiaSemana.values());
        return "admin/horarios/form";
    }

    @PostMapping("/horarios")
    public String crearHorario(@RequestParam Long dscId,
                               @RequestParam DiaSemana dia,
                               @RequestParam String horaInicio,
                               @RequestParam String horaFin,
                               RedirectAttributes ra) {
        try {
            horarioService.crear(dscId, dia, LocalTime.parse(horaInicio), LocalTime.parse(horaFin));
            ra.addFlashAttribute("ok", "Horario creado.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/horarios";
    }

    @PostMapping("/horarios/{id}/eliminar")
    public String eliminarHorario(@PathVariable Long id, RedirectAttributes ra) {
        horarioService.eliminar(id);
        ra.addFlashAttribute("ok", "Horario eliminado.");
        return "redirect:/admin/horarios";
    }

    // ===== BIMESTRES =====

    @GetMapping("/bimestres")
    public String listarBimestres(Model model) {
        model.addAttribute("bimestres", bimestreService.listarTodos());
        return "admin/bimestres/list";
    }

    @GetMapping("/bimestres/nuevo")
    public String formNuevoBimestre(Model model) {
        model.addAttribute("anios", bimestreService.listarAnios());
        model.addAttribute("estados", EstadoBimestre.values());
        return "admin/bimestres/form";
    }

    @PostMapping("/bimestres")
    public String crearBimestre(@RequestParam Long anioId,
                                @RequestParam Integer numero,
                                @RequestParam String fechaInicio,
                                @RequestParam String fechaFin,
                                @RequestParam EstadoBimestre estado,
                                RedirectAttributes ra) {
        try {
            bimestreService.crear(anioId, numero, LocalDate.parse(fechaInicio), LocalDate.parse(fechaFin), estado);
            ra.addFlashAttribute("ok", "Bimestre creado.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/bimestres";
    }

    @PostMapping("/bimestres/{id}/cerrar")
    public String cerrarBimestre(@PathVariable Long id, RedirectAttributes ra) {
        try {
            bimestreService.cerrar(id);
            ra.addFlashAttribute("ok", "Bimestre cerrado.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/bimestres";
    }

    // ===== TIPOS DE TRAMITE =====

    @GetMapping("/tipos-tramite")
    public String listarTiposTramite(Model model) {
        model.addAttribute("tipos", tipoTramiteService.listarTodos());
        return "admin/tipos-tramite/list";
    }

    @GetMapping("/tipos-tramite/nuevo")
    public String formNuevoTipoTramite(Model model) {
        model.addAttribute("tipo", new TipoTramite());
        return "admin/tipos-tramite/form";
    }

    @PostMapping("/tipos-tramite")
    public String crearTipoTramite(@ModelAttribute TipoTramite tipo, RedirectAttributes ra) {
        try {
            tipoTramiteService.crear(tipo);
            ra.addFlashAttribute("ok", "Tipo de tramite creado.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/tipos-tramite";
    }
}
