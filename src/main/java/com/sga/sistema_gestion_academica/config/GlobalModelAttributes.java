package com.sga.sistema_gestion_academica.config;

import com.sga.sistema_gestion_academica.model.Notificacion;
import com.sga.sistema_gestion_academica.model.Usuario;
import com.sga.sistema_gestion_academica.model.enums.EstadoNotificacion;
import com.sga.sistema_gestion_academica.repository.NotificacionRepository;
import com.sga.sistema_gestion_academica.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

@ControllerAdvice
@RequiredArgsConstructor
public class GlobalModelAttributes {

    private final UsuarioRepository usuarioRepository;
    private final NotificacionRepository notificacionRepository;

    @Value("${sga.whatsapp.admin}")
    private String whatsappAdmin;

    @Value("${sga.whatsapp.mensaje}")
    private String whatsappMensaje;

    @ModelAttribute("usuarioActual")
    public Usuario usuarioActual(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            return null;
        }
        return usuarioRepository.findByUsername(authentication.getName()).orElse(null);
    }

    @ModelAttribute("notificacionesNoLeidas")
    public long notificacionesNoLeidas(Authentication authentication) {
        Usuario u = usuarioActual(authentication);
        if (u == null) return 0L;
        return notificacionRepository.countByDestinatarioIdAndEstado(u.getId(), EstadoNotificacion.NO_LEIDA);
    }

    @ModelAttribute("notificacionesPreview")
    public List<Notificacion> notificacionesPreview(Authentication authentication) {
        Usuario u = usuarioActual(authentication);
        if (u == null) return List.of();
        return notificacionRepository.findTop5ByDestinatarioIdOrderByFechaEnvioDesc(u.getId());
    }

    @ModelAttribute("whatsappAdmin")
    public String whatsappAdmin() {
        return whatsappAdmin;
    }

    @ModelAttribute("whatsappMensaje")
    public String whatsappMensaje() {
        return whatsappMensaje;
    }
}
