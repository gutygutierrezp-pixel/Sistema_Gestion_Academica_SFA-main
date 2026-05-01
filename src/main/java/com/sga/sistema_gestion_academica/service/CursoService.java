package com.sga.sistema_gestion_academica.service;

import com.sga.sistema_gestion_academica.model.Curso;
import com.sga.sistema_gestion_academica.repository.CursoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CursoService {

    private final CursoRepository cursoRepository;

    public List<Curso> listarTodos() {
        return cursoRepository.findAll();
    }

    public Optional<Curso> obtener(Long id) {
        return cursoRepository.findById(id);
    }

    @Transactional
    public Curso crear(Curso curso) {
        if (cursoRepository.findByNombre(curso.getNombre()).isPresent()) {
            throw new IllegalArgumentException("Ya existe un curso con ese nombre");
        }
        return cursoRepository.save(curso);
    }

    @Transactional
    public Curso actualizar(Long id, Curso datos) {
        Curso c = cursoRepository.findById(id).orElseThrow();
        c.setNombre(datos.getNombre());
        c.setDescripcion(datos.getDescripcion());
        c.setHorasSemanales(datos.getHorasSemanales());
        return cursoRepository.save(c);
    }
}
