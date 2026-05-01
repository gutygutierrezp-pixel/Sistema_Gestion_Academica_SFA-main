package com.sga.sistema_gestion_academica.config;

import com.sga.sistema_gestion_academica.model.Usuario;
import com.sga.sistema_gestion_academica.repository.UsuarioRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class CustomAuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final UsuarioRepository usuarioRepository;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication)
            throws IOException, ServletException {

        Usuario usuario = usuarioRepository.findByUsername(authentication.getName())
                .orElseThrow();

        if (usuario.isPasswordTemporal()) {
            getRedirectStrategy().sendRedirect(request, response, "/cambiar-password");
            return;
        }

        String destino = resolverDashboardPorRol(authentication);
        getRedirectStrategy().sendRedirect(request, response, destino);
    }

    private String resolverDashboardPorRol(Authentication authentication) {
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            switch (authority.getAuthority()) {
                case "ROLE_ADMIN":
                    return "/admin";
                case "ROLE_SECRETARIA":
                    return "/secretaria";
                case "ROLE_DIRECTOR":
                    return "/director";
                case "ROLE_DOCENTE":
                    return "/docente";
                case "ROLE_COORDINADOR_TOE":
                    return "/toe";
                case "ROLE_AUXILIAR":
                    return "/auxiliar";
                case "ROLE_ESTUDIANTE":
                    return "/estudiante";
                case "ROLE_PADRE":
                    return "/padre";
                default:
                    break;
            }
        }
        return "/";
    }
}
