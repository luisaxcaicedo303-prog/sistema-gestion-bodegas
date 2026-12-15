package com.k4.drogueria.mapper;

import com.k4.drogueria.dto.response.InventarioResponse;
import com.k4.drogueria.model.Inventario;
import com.k4.drogueria.model.Producto;
import com.k4.drogueria.model.Bodega;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

// traduce entre Inventario (entidad) y su DTO
// no consulta la base de datos
@Component
public class InventarioMapper {

    // entidad -> response
    // producto y bodega son LAZY
    // usar dentro del service con la sesion abierta
    public InventarioResponse toResponse(Inventario inventario) {
        Objects.requireNonNull(inventario, "El inventario no puede ser nulo");

        Producto producto = inventario.getProducto();
        Bodega bodega = inventario.getBodega();

        return new InventarioResponse(
                producto.getId(),
                producto.getNombre(),
                bodega.getId(),
                bodega.getNombre(),
                inventario.getCantidad()
        );
    }

    // lista de inventarios -> lista de respuestas
    public List<InventarioResponse> toResponseList(List<Inventario> inventarios) {
        Objects.requireNonNull(inventarios, "La lista de inventarios no puede ser nula");

        return inventarios.stream()
                .map(this::toResponse)
                .toList();
    }
}
