package com.sga.sistema_gestion_academica.model;

import com.sga.sistema_gestion_academica.model.enums.EstadoTramite;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "tramites")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"padre", "estudiante", "tipoTramite", "revisadoPorSecretaria", "revisadoPorDirector"})
public class Tramite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "padre_id", nullable = false)
    private PadreFamilia padre;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "estudiante_id", nullable = false)
    private Estudiante estudiante;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tipo_tramite_id", nullable = false)
    private TipoTramite tipoTramite;

    @NotBlank
    @Column(nullable = false, length = 1500)
    private String descripcion;

    @Column(name = "archivo_nombre", length = 255)
    private String archivoNombre;

    @Column(name = "archivo_ruta", length = 500)
    private String archivoRuta;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoTramite estado;

    @Column(name = "observaciones_secretaria", length = 1500)
    private String observacionesSecretaria;

    @Column(name = "respuesta_director", length = 1500)
    private String respuestaDirector;

    @Column(name = "fecha_envio", nullable = false)
    private LocalDateTime fechaEnvio;

    @Column(name = "fecha_revision_secretaria")
    private LocalDateTime fechaRevisionSecretaria;

    @Column(name = "fecha_revision_director")
    private LocalDateTime fechaRevisionDirector;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "revisado_por_secretaria_id")
    private Usuario revisadoPorSecretaria;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "revisado_por_director_id")
    private Usuario revisadoPorDirector;

    @PrePersist
    public void prePersist() {
        if (fechaEnvio == null) {
            fechaEnvio = LocalDateTime.now();
        }
        if (estado == null) {
            estado = EstadoTramite.ENVIADO;
        }
    }
}
