package com.sga.sistema_gestion_academica.service;

import com.sga.sistema_gestion_academica.model.PadreFamilia;
import com.sga.sistema_gestion_academica.model.Usuario;
import com.sga.sistema_gestion_academica.model.enums.Rol;
import com.sga.sistema_gestion_academica.repository.PadreFamiliaRepository;
import com.sga.sistema_gestion_academica.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PadreFamiliaService {

    private final PadreFamiliaRepository padreFamiliaRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public List<PadreFamilia> listarTodos() {
        return padreFamiliaRepository.findAll();
    }

    public Optional<PadreFamilia> obtener(Long id) {
        return padreFamiliaRepository.findById(id);
    }

    public Optional<PadreFamilia> obtenerPorDni(String dni) {
        return padreFamiliaRepository.findByDni(dni);
    }

    public Optional<PadreFamilia> obtenerPorUsuarioId(Long usuarioId) {
        return padreFamiliaRepository.findByUsuarioId(usuarioId);
    }

    /**
     * Crea o reutiliza un padre por DNI. Si no existe, genera tambien su Usuario.
     */
    @Transactional
    public PadreFamilia crearOObtener(String dni, String nombres, String apellidos,
                                       String telefono, String correo, String direccion, String parentesco) {
        return padreFamiliaRepository.findByDni(dni).orElseGet(() -> {
            String username = "pad" + dni.substring(Math.max(0, dni.length() - 6));
            String unique = username;
            int i = 1;
            while (usuarioRepository.existsByUsername(unique)) {
                unique = username + i++;
            }
            Usuario usuario = usuarioRepository.save(Usuario.builder()
                    .username(unique)
                    .password(passwordEncoder.encode(dni))
                    .dni(dni)
                    .nombres(nombres)
                    .apellidos(apellidos)
                    .correo(correo)
                    .telefono(telefono)
                    .rol(Rol.PADRE)
                    .passwordTemporal(true)
                    .activo(true)
                    .build());
            return padreFamiliaRepository.save(PadreFamilia.builder()
                    .dni(dni)
                    .nombres(nombres)
                    .apellidos(apellidos)
                    .correo(correo)
                    .telefono(telefono)
                    .direccion(direccion)
                    .parentesco(parentesco)
                    .usuario(usuario)
                    .build());
        });
    }
}
