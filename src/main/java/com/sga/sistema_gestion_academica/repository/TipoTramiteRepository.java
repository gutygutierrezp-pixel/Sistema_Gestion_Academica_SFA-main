package com.sga.sistema_gestion_academica.repository;

import com.sga.sistema_gestion_academica.model.TipoTramite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TipoTramiteRepository extends JpaRepository<TipoTramite, Long> {

    List<TipoTramite> findByActivoTrue();

    Optional<TipoTramite> findByCodigo(String codigo);
}
