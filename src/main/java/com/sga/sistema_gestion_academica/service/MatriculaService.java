package com.sga.sistema_gestion_academica.service;

import com.sga.sistema_gestion_academica.model.AnioAcademico;
import com.sga.sistema_gestion_academica.model.Estudiante;
import com.sga.sistema_gestion_academica.model.Matricula;
import com.sga.sistema_gestion_academica.model.enums.EstadoMatricula;
import com.sga.sistema_gestion_academica.repository.AnioAcademicoRepository;
import com.sga.sistema_gestion_academica.repository.EstudianteRepository;
import com.sga.sistema_gestion_academica.repository.MatriculaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MatriculaService {

    private final MatriculaRepository matriculaRepository;
    private final EstudianteRepository estudianteRepository;
    private final AnioAcademicoRepository anioAcademicoRepository;

    public List<Matricula> listarTodas() {
        return matriculaRepository.findAll();
    }

    public List<Matricula> listarPorEstudiante(Long estudianteId) {
        return matriculaRepository.findByEstudianteId(estudianteId);
    }

    public Optional<Matricula> obtener(Long id) {
        return matriculaRepository.findById(id);
    }

    @Transactional
    public Matricula crear(Long estudianteId, Long anioId, String observaciones) {
        Estudiante estudiante = estudianteRepository.findById(estudianteId)
                .orElseThrow(() -> new IllegalArgumentException("Estudiante no encontrado"));
        AnioAcademico anio = anioAcademicoRepository.findById(anioId)
                .orElseThrow(() -> new IllegalArgumentException("Anio academico no encontrado"));
        if (matriculaRepository.findByEstudianteIdAndAnioAcademicoId(estudianteId, anioId).isPresent()) {
            throw new IllegalArgumentException("El estudiante ya tiene matricula en ese anio");
        }
        return matriculaRepository.save(Matricula.builder()
                .estudiante(estudiante)
                .anioAcademico(anio)
                .fechaMatricula(LocalDate.now())
                .estado(EstadoMatricula.ACTIVA)
                .observaciones(observaciones)
                .build());
    }

    @Transactional
    public Matricula cambiarEstado(Long id, EstadoMatricula nuevoEstado, String observaciones) {
        Matricula m = matriculaRepository.findById(id).orElseThrow();
        m.setEstado(nuevoEstado);
        if (observaciones != null && !observaciones.isBlank()) {
            m.setObservaciones(observaciones);
        }
        return matriculaRepository.save(m);
    }
}
