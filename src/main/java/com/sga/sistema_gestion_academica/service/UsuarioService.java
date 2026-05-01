package com.sga.sistema_gestion_academica.service;

import com.sga.sistema_gestion_academica.model.Usuario;
import com.sga.sistema_gestion_academica.model.enums.Rol;
import com.sga.sistema_gestion_academica.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    public List<Usuario> listarPorRol(Rol rol) {
        return usuarioRepository.findByRol(rol);
    }

    public Optional<Usuario> obtener(Long id) {
        return usuarioRepository.findById(id);
    }

    public Optional<Usuario> obtenerPorUsername(String username) {
        return usuarioRepository.findByUsername(username);
    }

    public Optional<Usuario> obtenerPorDni(String dni) {
        return usuarioRepository.findByDni(dni);
    }

    @Transactional
    public Usuario crear(Usuario usuario) {
        if (usuarioRepository.existsByUsername(usuario.getUsername())) {
            throw new IllegalArgumentException("El nombre de usuario ya existe");
        }
        if (usuarioRepository.existsByDni(usuario.getDni())) {
            throw new IllegalArgumentException("El DNI ya esta registrado");
        }
        usuario.setPassword(passwordEncoder.encode(usuario.getDni()));
        usuario.setPasswordTemporal(true);
        usuario.setActivo(true);
        return usuarioRepository.save(usuario);
    }

    @Transactional
    public Usuario actualizar(Long id, Usuario datos) {
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        u.setNombres(datos.getNombres());
        u.setApellidos(datos.getApellidos());
        u.setCorreo(datos.getCorreo());
        u.setTelefono(datos.getTelefono());
        u.setRol(datos.getRol());
        u.setActivo(datos.isActivo());
        return usuarioRepository.save(u);
    }

    @Transactional
    public void restablecerPassword(String dni) {
        Usuario u = usuarioRepository.findByDni(dni)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado para DNI: " + dni));
        u.setPassword(passwordEncoder.encode(dni));
        u.setPasswordTemporal(true);
        usuarioRepository.save(u);
    }

    @Transactional
    public void cambiarEstado(Long id, boolean activo) {
        Usuario u = usuarioRepository.findById(id).orElseThrow();
        u.setActivo(activo);
        usuarioRepository.save(u);
    }
}
