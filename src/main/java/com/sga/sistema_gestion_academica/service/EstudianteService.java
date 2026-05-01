package com.sga.sistema_gestion_academica.service;

import com.sga.sistema_gestion_academica.model.Estudiante;
import com.sga.sistema_gestion_academica.model.Grado;
import com.sga.sistema_gestion_academica.model.PadreFamilia;
import com.sga.sistema_gestion_academica.model.Seccion;
import com.sga.sistema_gestion_academica.model.Usuario;
import com.sga.sistema_gestion_academica.model.enums.Genero;
import com.sga.sistema_gestion_academica.model.enums.Rol;
import com.sga.sistema_gestion_academica.repository.EstudianteRepository;
import com.sga.sistema_gestion_academica.repository.GradoRepository;
import com.sga.sistema_gestion_academica.repository.SeccionRepository;
import com.sga.sistema_gestion_academica.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EstudianteService {

    private final EstudianteRepository estudianteRepository;
    private final UsuarioRepository usuarioRepository;
    private final GradoRepository gradoRepository;
    private final SeccionRepository seccionRepository;
    private final PadreFamiliaService padreFamiliaService;
    private final PasswordEncoder passwordEncoder;

    public List<Estudiante> listarTodos() {
        return estudianteRepository.findAll();
    }

    public List<Estudiante> listarPorSeccion(Long seccionId) {
        return estudianteRepository.findBySeccionId(seccionId);
    }

    public List<Estudiante> listarPorPadre(Long padreId) {
        return estudianteRepository.findByPadreId(padreId);
    }

    public Optional<Estudiante> obtener(Long id) {
        return estudianteRepository.findById(id);
    }

    public Optional<Estudiante> obtenerPorDni(String dni) {
        return estudianteRepository.findByDni(dni);
    }

    public Optional<Estudiante> obtenerPorUsuarioId(Long usuarioId) {
        return estudianteRepository.findByUsuarioId(usuarioId);
    }

    @Transactional
    public Estudiante crear(String dni, String nombres, String apellidos,
                            LocalDate fechaNacimiento, Genero genero, String direccion,
                            Long gradoId, Long seccionId,
                            String dniPadre, String nombresPadre, String apellidosPadre,
                            String telefonoPadre, String correoPadre, String direccionPadre,
                            String parentescoPadre) {
        if (estudianteRepository.existsByDni(dni)) {
            throw new IllegalArgumentException("Ya existe un estudiante con ese DNI");
        }

        // Padre (lo crea si no existe)
        PadreFamilia padre = padreFamiliaService.crearOObtener(
                dniPadre, nombresPadre, apellidosPadre, telefonoPadre, correoPadre, direccionPadre, parentescoPadre);

        // Usuario del estudiante
        String username = "est" + dni.substring(Math.max(0, dni.length() - 6));
        String unique = username;
        int i = 1;
        while (usuarioRepository.existsByUsername(unique)) {
            unique = username + i++;
        }
        Usuario usuario = usuarioRepository.save(Usuario.builder()
                .username(unique)
                .password(passwordEncoder.encode(dni))
                .dni(dni)
                .nombres(nombres)
                .apellidos(apellidos)
                .rol(Rol.ESTUDIANTE)
                .passwordTemporal(true)
                .activo(true)
                .build());

        Grado grado = gradoRepository.findById(gradoId)
                .orElseThrow(() -> new IllegalArgumentException("Grado no encontrado"));
        Seccion seccion = seccionRepository.findById(seccionId)
                .orElseThrow(() -> new IllegalArgumentException("Seccion no encontrada"));

        return estudianteRepository.save(Estudiante.builder()
                .dni(dni)
                .nombres(nombres)
                .apellidos(apellidos)
                .fechaNacimiento(fechaNacimiento)
                .genero(genero)
                .direccion(direccion)
                .grado(grado)
                .seccion(seccion)
                .padre(padre)
                .usuario(usuario)
                .build());
    }

    @Transactional
    public Estudiante actualizar(Long id, String nombres, String apellidos,
                                 LocalDate fechaNacimiento, Genero genero, String direccion,
                                 Long gradoId, Long seccionId) {
        Estudiante e = estudianteRepository.findById(id).orElseThrow();
        e.setNombres(nombres);
        e.setApellidos(apellidos);
        e.setFechaNacimiento(fechaNacimiento);
        e.setGenero(genero);
        e.setDireccion(direccion);
        if (gradoId != null) {
            e.setGrado(gradoRepository.findById(gradoId).orElseThrow());
        }
        if (seccionId != null) {
            e.setSeccion(seccionRepository.findById(seccionId).orElseThrow());
        }
        return estudianteRepository.save(e);
    }
}
