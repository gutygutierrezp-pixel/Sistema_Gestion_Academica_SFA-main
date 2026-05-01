package com.sga.sistema_gestion_academica.service;

import com.sga.sistema_gestion_academica.model.AnioAcademico;
import com.sga.sistema_gestion_academica.model.Bimestre;
import com.sga.sistema_gestion_academica.model.enums.EstadoBimestre;
import com.sga.sistema_gestion_academica.repository.AnioAcademicoRepository;
import com.sga.sistema_gestion_academica.repository.BimestreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BimestreService {

    private final BimestreRepository bimestreRepository;
    private final AnioAcademicoRepository anioAcademicoRepository;

    public List<Bimestre> listarTodos() {
        return bimestreRepository.findAll();
    }

    public List<AnioAcademico> listarAnios() {
        return anioAcademicoRepository.findAll();
    }

    public Optional<Bimestre> obtener(Long id) {
        return bimestreRepository.findById(id);
    }

    public Optional<Bimestre> obtenerActivo(Long anioId) {
        return bimestreRepository.findByEstadoAndAnioAcademicoId(EstadoBimestre.ACTIVO, anioId);
    }

    @Transactional
    public Bimestre crear(Long anioId, Integer numero, LocalDate inicio, LocalDate fin, EstadoBimestre estado) {
        AnioAcademico anio = anioAcademicoRepository.findById(anioId)
                .orElseThrow(() -> new IllegalArgumentException("Anio academico no encontrado"));
        if (bimestreRepository.findByNumeroAndAnioAcademicoId(numero, anioId).isPresent()) {
            throw new IllegalArgumentException("Ya existe el bimestre " + numero + " para ese anio");
        }
        if (estado == EstadoBimestre.ACTIVO) {
            bimestreRepository.findByEstadoAndAnioAcademicoId(EstadoBimestre.ACTIVO, anioId).ifPresent(b -> {
                b.setEstado(EstadoBimestre.CERRADO);
                bimestreRepository.save(b);
            });
        }
        return bimestreRepository.save(Bimestre.builder()
                .numero(numero)
                .anioAcademico(anio)
                .fechaInicio(inicio)
                .fechaFin(fin)
                .estado(estado)
                .build());
    }

    @Transactional
    public Bimestre cerrar(Long bimestreId) {
        Bimestre b = bimestreRepository.findById(bimestreId).orElseThrow();
        if (b.getEstado() != EstadoBimestre.ACTIVO) {
            throw new IllegalStateException("Solo se puede cerrar un bimestre ACTIVO");
        }
        b.setEstado(EstadoBimestre.CERRADO);
        return bimestreRepository.save(b);
    }
}
