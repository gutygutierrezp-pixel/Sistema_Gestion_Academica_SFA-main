package com.sga.sistema_gestion_academica.service;

import com.sga.sistema_gestion_academica.model.DocenteSeccionCurso;
import com.sga.sistema_gestion_academica.model.Horario;
import com.sga.sistema_gestion_academica.model.enums.DiaSemana;
import com.sga.sistema_gestion_academica.repository.DocenteSeccionCursoRepository;
import com.sga.sistema_gestion_academica.repository.HorarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class HorarioService {

    private static final LocalTime HORA_INICIO_JORNADA = LocalTime.of(7, 45);
    private static final LocalTime HORA_FIN_JORNADA = LocalTime.of(12, 45);
    private static final LocalTime BREAK_INICIO = LocalTime.of(10, 15);
    private static final LocalTime BREAK_FIN = LocalTime.of(10, 30);

    private final HorarioRepository horarioRepository;
    private final DocenteSeccionCursoRepository docenteSeccionCursoRepository;

    public List<Horario> listarTodos() {
        return horarioRepository.findAll();
    }

    public Optional<Horario> obtener(Long id) {
        return horarioRepository.findById(id);
    }

    public List<Horario> listarPorDocente(Long docenteId) {
        return horarioRepository.findByDocenteSeccionCursoDocenteId(docenteId);
    }

    public List<Horario> listarPorSeccion(Long seccionId) {
        return horarioRepository.findByDocenteSeccionCursoSeccionId(seccionId);
    }

    @Transactional
    public Horario crear(Long dscId, DiaSemana dia, LocalTime horaInicio, LocalTime horaFin) {
        validarRangoHorario(horaInicio, horaFin);
        DocenteSeccionCurso dsc = docenteSeccionCursoRepository.findById(dscId)
                .orElseThrow(() -> new IllegalArgumentException("Asignacion docente-seccion-curso no encontrada"));

        if (!horarioRepository.buscarConflictosDocente(dsc.getDocente().getId(), dia, horaInicio, horaFin).isEmpty()) {
            throw new IllegalArgumentException("El docente ya tiene una clase en ese horario");
        }
        if (!horarioRepository.buscarConflictosSeccion(dsc.getSeccion().getId(), dia, horaInicio, horaFin).isEmpty()) {
            throw new IllegalArgumentException("La seccion ya tiene una clase en ese horario");
        }

        return horarioRepository.save(Horario.builder()
                .docenteSeccionCurso(dsc)
                .dia(dia)
                .horaInicio(horaInicio)
                .horaFin(horaFin)
                .build());
    }

    private void validarRangoHorario(LocalTime inicio, LocalTime fin) {
        if (inicio.isAfter(fin) || inicio.equals(fin)) {
            throw new IllegalArgumentException("La hora de inicio debe ser anterior a la hora de fin");
        }
        if (inicio.isBefore(HORA_INICIO_JORNADA) || fin.isAfter(HORA_FIN_JORNADA)) {
            throw new IllegalArgumentException("El horario debe estar entre 07:45 y 12:45");
        }
        if (inicio.isBefore(BREAK_FIN) && fin.isAfter(BREAK_INICIO)) {
            throw new IllegalArgumentException("El horario no puede solaparse con el break (10:15 - 10:30)");
        }
    }

    @Transactional
    public void eliminar(Long id) {
        horarioRepository.deleteById(id);
    }
}
