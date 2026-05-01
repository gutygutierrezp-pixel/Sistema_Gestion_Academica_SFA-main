package com.sga.sistema_gestion_academica.service;

import com.sga.sistema_gestion_academica.model.Grado;
import com.sga.sistema_gestion_academica.model.Seccion;
import com.sga.sistema_gestion_academica.repository.GradoRepository;
import com.sga.sistema_gestion_academica.repository.SeccionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SeccionService {

    private final SeccionRepository seccionRepository;
    private final GradoRepository gradoRepository;

    public List<Seccion> listarTodas() {
        return seccionRepository.findAll();
    }

    public List<Grado> listarGrados() {
        return gradoRepository.findAll();
    }

    public Optional<Seccion> obtener(Long id) {
        return seccionRepository.findById(id);
    }

    @Transactional
    public Seccion crear(Long gradoId, String letra, String aula) {
        Grado grado = gradoRepository.findById(gradoId)
                .orElseThrow(() -> new IllegalArgumentException("Grado no encontrado"));
        if (seccionRepository.findByGradoIdAndLetra(gradoId, letra).isPresent()) {
            throw new IllegalArgumentException("Ya existe la seccion " + letra + " para este grado");
        }
        return seccionRepository.save(Seccion.builder()
                .grado(grado)
                .letra(letra)
                .aula(aula)
                .build());
    }
}
