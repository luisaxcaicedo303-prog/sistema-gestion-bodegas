package com.k4.drogueria.mapper;

import com.k4.drogueria.dto.response.CiudadResponse;
import com.k4.drogueria.model.Ciudad;

import org.springframework.stereotype.Component;

import java.util.List;

// convierte entidades Ciudad en respuestas para el frontend
@Component
public class CiudadMapper {

    public CiudadResponse toResponse(Ciudad ciudad) {
        if (ciudad == null) {
            return null;
        }

        return new CiudadResponse(
                ciudad.getId(),
                ciudad.getNombre(),
                ciudad.getDepartamento().getId(),
                ciudad.getDepartamento().getNombre()
        );
    }

    public List<CiudadResponse> toResponseList(List<Ciudad> ciudades) {
        return ciudades.stream()
                .map(this::toResponse)
                .toList();
    }
}
