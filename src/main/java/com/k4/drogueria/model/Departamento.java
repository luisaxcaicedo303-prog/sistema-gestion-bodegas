package com.k4.drogueria.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Departamento al que pertenece la ciudad
@Entity
@Table(name = "departamento")
@Setter
@Getter
@AllArgsConstructor @NoArgsConstructor

public class Departamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", nullable = false, length = 60, unique = true)
    private String nombre;
}