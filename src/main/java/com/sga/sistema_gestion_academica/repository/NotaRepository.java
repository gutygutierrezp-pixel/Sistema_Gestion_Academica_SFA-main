package com.sga.sistema_gestion_academica.repository;

import com.sga.sistema_gestion_academica.model.Nota;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NotaRepository extends JpaRepository<Nota, Long> {

    List<Nota> findByEstudianteId(Long estudianteId);

    List<Nota> findByEstudianteIdAndBimestreId(Long estudianteId, Long bimestreId);

    List<Nota> findByDocenteSeccionCursoIdAndBimestreId(Long dscId, Long bimestreId);

    Optional<Nota> findByEstudianteIdAndDocenteSeccionCursoIdAndBimestreId(
            Long estudianteId, Long dscId, Long bimestreId);
}
