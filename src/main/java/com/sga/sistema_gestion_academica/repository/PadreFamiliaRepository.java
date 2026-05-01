package com.sga.sistema_gestion_academica.repository;

import com.sga.sistema_gestion_academica.model.PadreFamilia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PadreFamiliaRepository extends JpaRepository<PadreFamilia, Long> {

    Optional<PadreFamilia> findByDni(String dni);

    Optional<PadreFamilia> findByUsuarioId(Long usuarioId);

    boolean existsByDni(String dni);
}
