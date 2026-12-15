package com.k4.drogueria.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Cantidad de cada producto en cada bodega
@Entity
@Table(
        name = "inventario",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_inventario_producto_bodega",
                        columnNames = {"producto_id", "bodega_id"}
                )
        }
)
// Un producto no podrá tener dos registros
// de inventario en la misma bodega, Si podra existir en diferentes bodegas

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Inventario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bodega_id", nullable = false)
    private Bodega bodega;

    @Column(name = "cantidad", nullable = false)
    private Integer cantidad = 0;
}
