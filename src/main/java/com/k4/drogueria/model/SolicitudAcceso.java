
package com.k4.drogueria.model;

import com.k4.drogueria.model.enums.EstadoSolicitud;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// Solicitud de una persona nueva para entrar a una bodega
@Entity
@Table(name = "solicitud_acceso")
@Getter
@Setter
@NoArgsConstructor
public class SolicitudAcceso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Usuario que solicita el acceso
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    // Bodega a la que desea ingresar
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bodega_id", nullable = false)
    private Bodega bodega;

    // Estado actual de la solicitud
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoSolicitud estado = EstadoSolicitud.PENDIENTE;

    // Fecha en la que se envio la solicitud
    @Column(name = "fecha_solicitud", nullable = false, updatable = false)
    private LocalDateTime fechaSolicitud = LocalDateTime.now();

    // Administrador que reviso la solicitud
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "revisado_por")
    private Usuario revisadoPor;

    // Fecha en la que se tomo una decision
    @Column(name = "fecha_revision")
    private LocalDateTime fechaRevision;

    // Motivo del rechazo u observaciones del administrador
    @Column(length = 500)
    private String observacion;
}

