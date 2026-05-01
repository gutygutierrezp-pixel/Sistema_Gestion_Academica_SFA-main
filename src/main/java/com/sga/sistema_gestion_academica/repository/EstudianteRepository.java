package com.sga.sistema_gestion_academica.repository;

import com.sga.sistema_gestion_academica.model.Estudiante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EstudianteRepository extends JpaRepository<Estudiante, Long> {

    Optional<Estudiante> findByDni(String dni);

    Optional<Estudiante> findByUsuarioId(Long usuarioId);

    List<Estudiante> findBySeccionId(Long seccionId);

    List<Estudiante> findByGradoIdAndSeccionId(Long gradoId, Long seccionId);

    List<Estudiante> findByPadreId(Long padreId);

    boolean existsByDni(String dni);
}
