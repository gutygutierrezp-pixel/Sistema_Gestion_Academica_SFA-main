package com.sga.sistema_gestion_academica.repository;

import com.sga.sistema_gestion_academica.model.Incidencia;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface IncidenciaRepository extends JpaRepository<Incidencia, Long> {

    List<Incidencia> findByEstudianteId(Long estudianteId);

    List<Incidencia> findByFechaBetween(LocalDate inicio, LocalDate fin);

    Page<Incidencia> findAllByOrderByFechaDesc(Pageable pageable);
}
