package com.sga.sistema_gestion_academica.repository;

import com.sga.sistema_gestion_academica.model.Grado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GradoRepository extends JpaRepository<Grado, Long> {

    Optional<Grado> findByNumero(Integer numero);
}
