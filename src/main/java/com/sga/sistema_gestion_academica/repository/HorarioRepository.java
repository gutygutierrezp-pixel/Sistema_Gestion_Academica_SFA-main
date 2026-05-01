package com.sga.sistema_gestion_academica.repository;

import com.sga.sistema_gestion_academica.model.Horario;
import com.sga.sistema_gestion_academica.model.enums.DiaSemana;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalTime;
import java.util.List;

@Repository
public interface HorarioRepository extends JpaRepository<Horario, Long> {

    List<Horario> findByDocenteSeccionCursoDocenteId(Long docenteId);

    List<Horario> findByDocenteSeccionCursoSeccionId(Long seccionId);

    @Query("""
            SELECT h FROM Horario h
            WHERE h.docenteSeccionCurso.docente.id = :docenteId
              AND h.dia = :dia
              AND h.horaInicio < :horaFin
              AND h.horaFin > :horaInicio
            """)
    List<Horario> buscarConflictosDocente(@Param("docenteId") Long docenteId,
                                          @Param("dia") DiaSemana dia,
                                          @Param("horaInicio") LocalTime horaInicio,
                                          @Param("horaFin") LocalTime horaFin);

    @Query("""
            SELECT h FROM Horario h
            WHERE h.docenteSeccionCurso.seccion.id = :seccionId
              AND h.dia = :dia
              AND h.horaInicio < :horaFin
              AND h.horaFin > :horaInicio
            """)
    List<Horario> buscarConflictosSeccion(@Param("seccionId") Long seccionId,
                                          @Param("dia") DiaSemana dia,
                                          @Param("horaInicio") LocalTime horaInicio,
                                          @Param("horaFin") LocalTime horaFin);
}
