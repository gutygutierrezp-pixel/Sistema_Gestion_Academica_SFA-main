package com.sga.sistema_gestion_academica.repository;

import com.sga.sistema_gestion_academica.model.Notificacion;
import com.sga.sistema_gestion_academica.model.enums.EstadoNotificacion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {

    Page<Notificacion> findByDestinatarioIdOrderByFechaEnvioDesc(Long usuarioId, Pageable pageable);

    List<Notificacion> findTop5ByDestinatarioIdOrderByFechaEnvioDesc(Long usuarioId);

    List<Notificacion> findByDestinatarioIdAndEstado(Long usuarioId, EstadoNotificacion estado);

    long countByDestinatarioIdAndEstado(Long usuarioId, EstadoNotificacion estado);

    boolean existsByDestinatarioIdAndClaveEvento(Long destinatarioId, String claveEvento);
}
