package com.sga.sistema_gestion_academica.repository;

import com.sga.sistema_gestion_academica.model.Seccion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SeccionRepository extends JpaRepository<Seccion, Long> {

    List<Seccion> findByGradoId(Long gradoId);

    Optional<Seccion> findByGradoIdAndLetra(Long gradoId, String letra);
}
