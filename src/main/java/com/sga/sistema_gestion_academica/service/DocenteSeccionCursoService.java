package com.sga.sistema_gestion_academica.service;

import com.sga.sistema_gestion_academica.model.AnioAcademico;
import com.sga.sistema_gestion_academica.model.Curso;
import com.sga.sistema_gestion_academica.model.Docente;
import com.sga.sistema_gestion_academica.model.DocenteSeccionCurso;
import com.sga.sistema_gestion_academica.model.Seccion;
import com.sga.sistema_gestion_academica.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DocenteSeccionCursoService {

    private final DocenteSeccionCursoRepository repo;
    private final DocenteRepository docenteRepository;
    private final SeccionRepository seccionRepository;
    private final CursoRepository cursoRepository;
    private final AnioAcademicoRepository anioAcademicoRepository;

    public List<DocenteSeccionCurso> listarPorDocente(Long docenteId) {
        return repo.findByDocenteId(docenteId);
    }

    public List<DocenteSeccionCurso> listarPorSeccion(Long seccionId) {
        return repo.findBySeccionId(seccionId);
    }

    public List<DocenteSeccionCurso> listarTodos() {
        return repo.findAll();
    }

    @Transactional
    public DocenteSeccionCurso crear(Long docenteId, Long seccionId, Long cursoId, Long anioId) {
        if (repo.findByDocenteIdAndSeccionIdAndCursoIdAndAnioAcademicoId(docenteId, seccionId, cursoId, anioId).isPresent()) {
            throw new IllegalArgumentException("Esta asignacion ya existe");
        }
        Docente docente = docenteRepository.findById(docenteId).orElseThrow();
        Seccion seccion = seccionRepository.findById(seccionId).orElseThrow();
        Curso curso = cursoRepository.findById(cursoId).orElseThrow();
        AnioAcademico anio = anioAcademicoRepository.findById(anioId).orElseThrow();
        return repo.save(DocenteSeccionCurso.builder()
                .docente(docente).seccion(seccion).curso(curso).anioAcademico(anio).build());
    }

    @Transactional
    public void eliminar(Long id) {
        repo.deleteById(id);
    }
}
