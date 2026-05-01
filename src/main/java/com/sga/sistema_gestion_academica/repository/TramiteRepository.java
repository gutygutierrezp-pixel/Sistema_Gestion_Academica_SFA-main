package com.sga.sistema_gestion_academica.repository;

import com.sga.sistema_gestion_academica.model.Tramite;
import com.sga.sistema_gestion_academica.model.enums.EstadoTramite;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TramiteRepository extends JpaRepository<Tramite, Long> {

    List<Tramite> findByPadreId(Long padreId);

    List<Tramite> findByEstado(EstadoTramite estado);

    List<Tramite> findByEstadoIn(List<EstadoTramite> estados);

    Page<Tramite> findByEstadoOrderByFechaEnvioDesc(EstadoTramite estado, Pageable pageable);
}
