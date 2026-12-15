package com.k4.drogueria.mapper;

import com.k4.drogueria.dto.response.CatalogoResponse;
import com.k4.drogueria.model.Bodega;
import com.k4.drogueria.model.Categoria;
import com.k4.drogueria.model.Departamento;
import com.k4.drogueria.model.Rol;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

// convierte catalogos simples en respuestas de id y nombre
// no consulta ni modifica la base de datos
@Component
public class CatalogoMapper {

    // categoria -> respuesta
    public CatalogoResponse categoriaToResponse(Categoria categoria) {
        Objects.requireNonNull(categoria, "La categoria no puede ser nula");
        return new CatalogoResponse(categoria.getId(), categoria.getNombre());
    }

    // departamento -> respuesta
    public CatalogoResponse departamentoToResponse(Departamento departamento) {
        Objects.requireNonNull(departamento, "El departamento no puede ser nulo");
        return new CatalogoResponse(departamento.getId(), departamento.getNombre());
    }

    // rol -> respuesta
    public CatalogoResponse rolToResponse(Rol rol) {
        Objects.requireNonNull(rol, "El rol no puede ser nulo");
        return new CatalogoResponse(rol.getId(), rol.getNombre());
    }

    // bodega -> respuesta (solo id y nombre, para el registro)
    public CatalogoResponse bodegaToResponse(Bodega bodega) {
        Objects.requireNonNull(bodega, "La bodega no puede ser nula");
        return new CatalogoResponse(bodega.getId(), bodega.getNombre());
    }

    // listas
    public List<CatalogoResponse> categoriasToResponse(List<Categoria> categorias) {
        return categorias.stream().map(this::categoriaToResponse).toList();
    }

    public List<CatalogoResponse> departamentosToResponse(List<Departamento> departamentos) {
        return departamentos.stream().map(this::departamentoToResponse).toList();
    }

    public List<CatalogoResponse> rolesToResponse(List<Rol> roles) {
        return roles.stream().map(this::rolToResponse).toList();
    }

    public List<CatalogoResponse> bodegasToResponse(List<Bodega> bodegas) {
        return bodegas.stream().map(this::bodegaToResponse).toList();
    }
}
