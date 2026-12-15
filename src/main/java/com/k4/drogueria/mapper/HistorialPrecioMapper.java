package com.k4.drogueria.mapper;

import com.k4.drogueria.dto.response.HistorialPrecioResponse;
import com.k4.drogueria.model.HistorialPrecio;
import com.k4.drogueria.model.Producto;
import com.k4.drogueria.model.Usuario;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

// traduce entre HistorialPrecio (entidad) y su response
// no consulta la base de datos
@Component
public class HistorialPrecioMapper {

    // entidad -> response
    // lee el producto y el usuario que son LAZY
    // usarlo dentro del service con la sesion abierta
    public HistorialPrecioResponse toResponse(HistorialPrecio historial) {
        Objects.requireNonNull(historial, "El historial no puede ser nulo");
        Producto producto = historial.getProducto();
        Usuario usuario = historial.getUsuario();

        return new HistorialPrecioResponse(
                historial.getId(),
                producto.getId(),
                producto.getNombre(),
                historial.getPrecioAnterior(),
                historial.getPrecioNuevo(),
                historial.getFechaCambio(),
                usuario.getId(),
                usuario.getNombre() + " " + usuario.getApellido(),
                historial.getMotivo()
        );
    }

    public List<HistorialPrecioResponse> toResponseList(List<HistorialPrecio> historiales) {
        return historiales.stream().map(this::toResponse).toList();
    }
}
