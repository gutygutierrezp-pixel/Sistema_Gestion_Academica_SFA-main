package com.sga.sistema_gestion_academica.repository;

import com.sga.sistema_gestion_academica.model.DocenteSeccionCurso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DocenteSeccionCursoRepository extends JpaRepository<DocenteSeccionCurso, Long> {

    List<DocenteSeccionCurso> findByDocenteId(Long docenteId);

    List<DocenteSeccionCurso> findBySeccionId(Long seccionId);

    List<DocenteSeccionCurso> findByDocenteIdAndAnioAcademicoId(Long docenteId, Long anioAcademicoId);

    Optional<DocenteSeccionCurso> findByDocenteIdAndSeccionIdAndCursoIdAndAnioAcademicoId(
            Long docenteId, Long seccionId, Long cursoId, Long anioAcademicoId);
}
