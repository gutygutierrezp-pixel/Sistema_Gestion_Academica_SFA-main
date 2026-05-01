package com.sga.sistema_gestion_academica.repository;

import com.sga.sistema_gestion_academica.model.Docente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DocenteRepository extends JpaRepository<Docente, Long> {

    Optional<Docente> findByDni(String dni);

    Optional<Docente> findByUsuarioId(Long usuarioId);

    boolean existsByDni(String dni);
}
