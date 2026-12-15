package com.k4.drogueria.mapper;

import com.k4.drogueria.dto.request.BodegaRequest;
import com.k4.drogueria.dto.response.BodegaResponse;
import com.k4.drogueria.model.Bodega;
import com.k4.drogueria.model.Ciudad;
import com.k4.drogueria.model.Usuario;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

// traduce entre Bodega (entidad) y sus DTO
// no consulta la base: ciudad y encargado llegan ya buscados
@Component
public class BodegaMapper {

    // request -> entidad nueva (crear)
    public Bodega toEntity(BodegaRequest request, Ciudad ciudad, Usuario encargado) {
        Bodega bodega = new Bodega();
        updateEntity(bodega, request, ciudad, encargado);
        return bodega;
    }

    // request -> entidad existente (editar)
    // el id no se toca
    // si no llega encargado la bodega queda sin encargado
    public void updateEntity(Bodega bodega, BodegaRequest request, Ciudad ciudad, Usuario encargado) {
        Objects.requireNonNull(bodega, "La bodega no puede ser nula");
        Objects.requireNonNull(request, "Los datos de la bodega no pueden ser nulos");
        Objects.requireNonNull(ciudad, "La ciudad no puede ser nula");

        bodega.setNombre(request.nombre().strip());
        bodega.setDireccion(request.direccion().strip());
        bodega.setCiudad(ciudad);
        bodega.setCapacidad(request.capacidad());
        bodega.setEncargado(encargado);   // puede ser null
    }

    // entidad -> response
    // lee ciudad, departamento y encargado que son LAZY
    // usarlo dentro del service con la sesion abierta
    public BodegaResponse toResponse(Bodega bodega) {
        Objects.requireNonNull(bodega, "La bodega no puede ser nula");
        Ciudad ciudad = bodega.getCiudad();
        Usuario encargado = bodega.getEncargado();

        return new BodegaResponse(
                bodega.getId(),
                bodega.getNombre(),
                bodega.getDireccion(),
                ciudad.getId(),
                ciudad.getNombre(),
                ciudad.getDepartamento().getNombre(),
                bodega.getCapacidad(),
                encargado == null ? null : encargado.getId(),
                encargado == null ? null : nombreCompleto(encargado)
        );
    }

    public List<BodegaResponse> toResponseList(List<Bodega> bodegas) {
        return bodegas.stream().map(this::toResponse).toList();
    }

    // se mueve a UsuarioMapper cuando exista
    private String nombreCompleto(Usuario usuario) {
        return usuario.getNombre() + " " + usuario.getApellido();
    }
}