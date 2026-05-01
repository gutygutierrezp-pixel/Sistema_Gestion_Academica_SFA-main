package com.sga.sistema_gestion_academica.service;

import com.sga.sistema_gestion_academica.model.Bimestre;
import com.sga.sistema_gestion_academica.model.DocenteSeccionCurso;
import com.sga.sistema_gestion_academica.model.Estudiante;
import com.sga.sistema_gestion_academica.model.Nota;
import com.sga.sistema_gestion_academica.repository.BimestreRepository;
import com.sga.sistema_gestion_academica.repository.DocenteSeccionCursoRepository;
import com.sga.sistema_gestion_academica.repository.EstudianteRepository;
import com.sga.sistema_gestion_academica.repository.NotaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class NotaService {

    private final NotaRepository notaRepository;
    private final EstudianteRepository estudianteRepository;
    private final BimestreRepository bimestreRepository;
    private final DocenteSeccionCursoRepository dscRepository;

    public List<Nota> listarPorEstudiante(Long estudianteId) {
        return notaRepository.findByEstudianteId(estudianteId);
    }

    public List<Nota> listarPorEstudianteYBimestre(Long estudianteId, Long bimestreId) {
        return notaRepository.findByEstudianteIdAndBimestreId(estudianteId, bimestreId);
    }

    public List<Nota> listarPorDscYBimestre(Long dscId, Long bimestreId) {
        return notaRepository.findByDocenteSeccionCursoIdAndBimestreId(dscId, bimestreId);
    }

    public Optional<Nota> obtener(Long id) {
        return notaRepository.findById(id);
    }

    @Transactional
    public Nota registrarOActualizar(Long estudianteId, Long dscId, Long bimestreId, Integer valor, String observacion) {
        if (valor < 0 || valor > 20) {
            throw new IllegalArgumentException("La nota debe estar entre 0 y 20");
        }
        Bimestre bimestre = bimestreRepository.findById(bimestreId)
                .orElseThrow(() -> new IllegalArgumentException("Bimestre no encontrado"));
        if (bimestre.getEstado().name().equals("CERRADO")) {
            throw new IllegalStateException("No se pueden registrar notas en un bimestre CERRADO");
        }

        Nota nota = notaRepository.findByEstudianteIdAndDocenteSeccionCursoIdAndBimestreId(
                estudianteId, dscId, bimestreId).orElseGet(() -> {
            Estudiante e = estudianteRepository.findById(estudianteId).orElseThrow();
            DocenteSeccionCurso d = dscRepository.findById(dscId).orElseThrow();
            return Nota.builder().estudiante(e).docenteSeccionCurso(d).bimestre(bimestre).build();
        });
        nota.setValor(valor);
        nota.setObservacion(observacion);
        return notaRepository.save(nota);
    }

    @Transactional
    public void registrarLote(Long dscId, Long bimestreId, Map<Long, Integer> valoresPorEstudiante) {
        valoresPorEstudiante.forEach((estId, valor) ->
                registrarOActualizar(estId, dscId, bimestreId, valor, null));
    }

    /**
     * Cuenta cuantos cursos tiene desaprobados (promedio < 11) un estudiante en un bimestre.
     */
    public long contarDesaprobadosEnBimestre(Long estudianteId, Long bimestreId) {
        return listarPorEstudianteYBimestre(estudianteId, bimestreId).stream()
                .filter(n -> n.getValor() != null && n.getValor() < 11)
                .count();
    }
}
