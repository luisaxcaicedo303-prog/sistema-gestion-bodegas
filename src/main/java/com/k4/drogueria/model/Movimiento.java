package com.k4.drogueria.model;
import com.k4.drogueria.auditoria.EntidadAuditable;

import com.k4.drogueria.model.enums.TipoMovimiento;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Entrada, salida o transferencia de productos
@Entity
@Table(name = "movimiento")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Movimiento extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false)
    private TipoMovimiento tipo;

    // quién hizo el movimiento
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    // ENTRADA: vacía / SALIDA y TRANSFERENCIA: la bodega que entrega
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bodega_origen_id")
    private Bodega bodegaOrigen;

    // SALIDA: vacía / ENTRADA y TRANSFERENCIA: la bodega que recibe
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bodega_destino_id")
    private Bodega bodegaDestino;

    @Column(name = "observacion", length = 200)
    private String observacion;

    // productos y cantidades; al guardar el movimiento se guardan sus detalles
    @OneToMany(mappedBy = "movimiento", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleMovimiento> detalles = new ArrayList<>();


    // agrega un producto al movimiento y los deja unidos

    public void agregarDetalle(DetalleMovimiento detalle) {
        // une el producto con su registro principal
        detalle.setMovimiento(this);
        detalles.add(detalle);
    }
}

