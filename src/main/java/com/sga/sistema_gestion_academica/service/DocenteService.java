package com.sga.sistema_gestion_academica.service;

import com.sga.sistema_gestion_academica.model.Docente;
import com.sga.sistema_gestion_academica.model.Usuario;
import com.sga.sistema_gestion_academica.model.enums.Rol;
import com.sga.sistema_gestion_academica.repository.DocenteRepository;
import com.sga.sistema_gestion_academica.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DocenteService {

    private final DocenteRepository docenteRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public List<Docente> listarTodos() {
        return docenteRepository.findAll();
    }

    public Optional<Docente> obtener(Long id) {
        return docenteRepository.findById(id);
    }

    @Transactional
    public Docente crear(Docente docente, String username) {
        if (docenteRepository.existsByDni(docente.getDni())) {
            throw new IllegalArgumentException("Ya existe un docente con ese DNI");
        }
        if (usuarioRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("El nombre de usuario ya existe");
        }
        Usuario usuario = Usuario.builder()
                .username(username)
                .password(passwordEncoder.encode(docente.getDni()))
                .dni(docente.getDni())
                .nombres(docente.getNombres())
                .apellidos(docente.getApellidos())
                .correo(docente.getCorreo())
                .telefono(docente.getTelefono())
                .rol(Rol.DOCENTE)
                .passwordTemporal(true)
                .activo(true)
                .build();
        usuario = usuarioRepository.save(usuario);
        docente.setUsuario(usuario);
        return docenteRepository.save(docente);
    }

    @Transactional
    public Docente actualizar(Long id, Docente datos) {
        Docente d = docenteRepository.findById(id).orElseThrow();
        d.setNombres(datos.getNombres());
        d.setApellidos(datos.getApellidos());
        d.setCorreo(datos.getCorreo());
        d.setTelefono(datos.getTelefono());
        d.setEspecialidad(datos.getEspecialidad());
        return docenteRepository.save(d);
    }
}
