package com.k4.drogueria.model;
import com.k4.drogueria.auditoria.EntidadAuditable;

import com.k4.drogueria.model.enums.EstadoSolicitud;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// una bodega le pide productos a otra y espera respuesta
@Entity
@Table(name = "solicitud_transferencia")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SolicitudTransferencia extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    private EstadoSolicitud estado = EstadoSolicitud.PENDIENTE;

    // quién hizo la solicitud
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_solicitante_id", nullable = false)
    private Usuario usuarioSolicitante;

    // la bodega que necesita el producto
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bodega_destino_id", nullable = false)
    private Bodega bodegaDestino;

    // la bodega a la que se le pide
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bodega_origen_id", nullable = false)
    private Bodega bodegaOrigen;

    @Column(name = "observacion", length = 700)
    private String observacion;

    // quién la aceptó o rechazó (vacío mientras esté pendiente)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_respuesta_id")
    private Usuario usuarioRespuesta;

    @Column(name = "fecha_respuesta")
    private LocalDateTime fechaRespuesta;

    // movimiento que se crea al aprobar
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "movimiento_id")
    private Movimiento movimiento;

    @OneToMany(mappedBy = "solicitud", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleSolicitud> detalles = new ArrayList<>();


    // agrega un producto a la solicitud y los deja unidos

    public void agregarDetalle(DetalleSolicitud detalle) {
        // une el producto con su registro principal
        detalle.setSolicitud(this);
        detalles.add(detalle);
    }
}

