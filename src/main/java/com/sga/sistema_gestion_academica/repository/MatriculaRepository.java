package com.sga.sistema_gestion_academica.repository;

import com.sga.sistema_gestion_academica.model.Matricula;
import com.sga.sistema_gestion_academica.model.enums.EstadoMatricula;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MatriculaRepository extends JpaRepository<Matricula, Long> {

    List<Matricula> findByEstudianteId(Long estudianteId);

    List<Matricula> findByAnioAcademicoIdAndEstado(Long anioId, EstadoMatricula estado);

    Optional<Matricula> findByEstudianteIdAndAnioAcademicoId(Long estudianteId, Long anioId);
}
