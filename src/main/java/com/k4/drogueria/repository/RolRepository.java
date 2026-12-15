package com.k4.drogueria.repository;

import com.k4.drogueria.model.Rol;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// consulta los roles (ADMIN, ENCARGADO_BODEGA, AUDITOR, EMPLEADO)
public interface RolRepository extends JpaRepository<Rol, Long> {

}