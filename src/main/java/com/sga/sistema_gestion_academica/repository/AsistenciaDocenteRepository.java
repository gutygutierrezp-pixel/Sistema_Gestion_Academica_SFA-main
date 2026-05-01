package com.sga.sistema_gestion_academica.repository;

import com.sga.sistema_gestion_academica.model.AsistenciaDocente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AsistenciaDocenteRepository extends JpaRepository<AsistenciaDocente, Long> {

    List<AsistenciaDocente> findByDocenteId(Long docenteId);

    List<AsistenciaDocente> findByFecha(LocalDate fecha);

    List<AsistenciaDocente> findByDocenteIdAndFechaBetween(Long docenteId, LocalDate inicio, LocalDate fin);

    Optional<AsistenciaDocente> findByDocenteIdAndFecha(Long docenteId, LocalDate fecha);
}
