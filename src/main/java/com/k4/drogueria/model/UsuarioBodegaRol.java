package com.k4.drogueria.model;
import com.k4.drogueria.auditoria.EntidadAuditable;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


// Dice que rol tiene un usuario y en que bodega
@Entity
@Table(name = "usuario_bodega_rol")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class UsuarioBodegaRol extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "rol_id", nullable = false)
    private Rol rol;

    // si la bodega va vacía es un admin global
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bodega_id")
    private Bodega bodega;
}

