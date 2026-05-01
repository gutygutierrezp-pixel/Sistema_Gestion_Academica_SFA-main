package com.sga.sistema_gestion_academica.repository;

import com.sga.sistema_gestion_academica.model.Bimestre;
import com.sga.sistema_gestion_academica.model.enums.EstadoBimestre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BimestreRepository extends JpaRepository<Bimestre, Long> {

    Optional<Bimestre> findByNumeroAndAnioAcademicoId(Integer numero, Long anioAcademicoId);

    Optional<Bimestre> findByEstadoAndAnioAcademicoId(EstadoBimestre estado, Long anioAcademicoId);

    List<Bimestre> findByAnioAcademicoIdOrderByNumeroAsc(Long anioAcademicoId);

    List<Bimestre> findByEstado(EstadoBimestre estado);
}
