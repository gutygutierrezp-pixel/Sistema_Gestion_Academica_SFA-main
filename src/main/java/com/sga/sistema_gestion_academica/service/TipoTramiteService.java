package com.sga.sistema_gestion_academica.service;

import com.sga.sistema_gestion_academica.model.TipoTramite;
import com.sga.sistema_gestion_academica.repository.TipoTramiteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TipoTramiteService {

    private final TipoTramiteRepository tipoTramiteRepository;

    public List<TipoTramite> listarTodos() {
        return tipoTramiteRepository.findAll();
    }

    public List<TipoTramite> listarActivos() {
        return tipoTramiteRepository.findByActivoTrue();
    }

    public Optional<TipoTramite> obtener(Long id) {
        return tipoTramiteRepository.findById(id);
    }

    @Transactional
    public TipoTramite crear(TipoTramite tipo) {
        if (tipoTramiteRepository.findByCodigo(tipo.getCodigo()).isPresent()) {
            throw new IllegalArgumentException("Ya existe un tipo de tramite con ese codigo");
        }
        tipo.setActivo(true);
        return tipoTramiteRepository.save(tipo);
    }

    @Transactional
    public TipoTramite actualizar(Long id, TipoTramite datos) {
        TipoTramite t = tipoTramiteRepository.findById(id).orElseThrow();
        t.setNombre(datos.getNombre());
        t.setDescripcion(datos.getDescripcion());
        t.setDocumentosRequeridos(datos.getDocumentosRequeridos());
        t.setActivo(datos.isActivo());
        return tipoTramiteRepository.save(t);
    }
}
