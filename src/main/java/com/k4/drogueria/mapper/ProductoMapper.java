package com.k4.drogueria.mapper;

import com.k4.drogueria.dto.request.ProductoRequest;
import com.k4.drogueria.dto.response.ProductoResponse;
import com.k4.drogueria.model.Categoria;
import com.k4.drogueria.model.Producto;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

// Convierte entre Producto y los datos que se reciben o se envian
// no consulta la base: la categoria llega ya buscada
@Component
public class ProductoMapper {

    // pasa los datos recibidos a un registro nuevo (crear)
    public Producto toEntity(ProductoRequest request, Categoria categoria) {
        Producto producto = new Producto();
        updateEntity(producto, request, categoria);
        return producto;
    }

    // pasa los datos recibidos a un registro que ya existe (editar)
    // el id no se toca
    // el motivo no se guarda aqui: es del historial de precios y lo usa el service

    public void updateEntity(Producto producto, ProductoRequest request, Categoria categoria) {
        Objects.requireNonNull(producto, "El producto no puede ser nulo");
        Objects.requireNonNull(request, "Los datos del producto no pueden ser nulos");
        Objects.requireNonNull(categoria, "La categoria no puede ser nula");

        producto.setNombre(request.nombre().strip());
        producto.setMarca(request.marca().strip());
        producto.setCategoria(categoria);
        producto.setPresentacion(request.presentacion().strip());
        producto.setPrecio(request.precio());
    }

    // pasa de la tabla a la respuesta
    public ProductoResponse toResponse(Producto producto) {
        Objects.requireNonNull(producto, "El producto no puede ser nulo");
        Categoria categoria = producto.getCategoria();

        return new ProductoResponse(
                producto.getId(),
                producto.getNombre(),
                producto.getMarca(),
                producto.getPresentacion(),
                producto.getPrecio(),
                categoria.getId(),
                categoria.getNombre()
        );
    }

    public List<ProductoResponse> toResponseList(List<Producto> productos) {
        return productos.stream().map(this::toResponse).toList();
    }
}