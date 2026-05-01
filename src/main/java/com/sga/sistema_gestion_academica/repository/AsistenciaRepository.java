package com.sga.sistema_gestion_academica.repository;

import com.sga.sistema_gestion_academica.model.Asistencia;
import com.sga.sistema_gestion_academica.model.enums.EstadoAsistencia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AsistenciaRepository extends JpaRepository<Asistencia, Long> {

    List<Asistencia> findByEstudianteId(Long estudianteId);

    List<Asistencia> findByEstudianteIdAndFechaBetween(Long estudianteId, LocalDate inicio, LocalDate fin);

    List<Asistencia> findByDocenteSeccionCursoIdAndFecha(Long dscId, LocalDate fecha);

    long countByEstudianteIdAndEstado(Long estudianteId, EstadoAsistencia estado);
}
