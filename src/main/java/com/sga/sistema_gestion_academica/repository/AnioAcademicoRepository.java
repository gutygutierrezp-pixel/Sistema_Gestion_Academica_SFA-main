package com.sga.sistema_gestion_academica.repository;

import com.sga.sistema_gestion_academica.model.AnioAcademico;
import com.sga.sistema_gestion_academica.model.enums.EstadoBimestre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AnioAcademicoRepository extends JpaRepository<AnioAcademico, Long> {

    Optional<AnioAcademico> findByEstado(EstadoBimestre estado);

    Optional<AnioAcademico> findByAnio(Integer anio);
}
