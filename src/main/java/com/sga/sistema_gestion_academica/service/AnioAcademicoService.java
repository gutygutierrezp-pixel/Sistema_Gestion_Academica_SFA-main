package com.sga.sistema_gestion_academica.service;

import com.sga.sistema_gestion_academica.model.AnioAcademico;
import com.sga.sistema_gestion_academica.model.enums.EstadoBimestre;
import com.sga.sistema_gestion_academica.repository.AnioAcademicoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AnioAcademicoService {

    private final AnioAcademicoRepository anioAcademicoRepository;

    public List<AnioAcademico> listarTodos() {
        return anioAcademicoRepository.findAll();
    }

    public Optional<AnioAcademico> obtener(Long id) {
        return anioAcademicoRepository.findById(id);
    }

    public Optional<AnioAcademico> obtenerActivo() {
        return anioAcademicoRepository.findByEstado(EstadoBimestre.ACTIVO);
    }
}
