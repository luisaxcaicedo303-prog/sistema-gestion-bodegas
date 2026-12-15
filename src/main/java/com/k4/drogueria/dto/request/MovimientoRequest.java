package com.k4.drogueria.dto.request;

import com.k4.drogueria.model.enums.TipoMovimiento;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

// Datos para registrar un movimiento
public record MovimientoRequest(

        // NotNull: obligatorio en enums, ids y numeros
        @NotNull(message = "El tipo de movimiento es obligatorio")
        TipoMovimiento tipo,

        // opcionales: dependen del tipo, el service los valida
        Long bodegaOrigenId,
        Long bodegaDestinoId,

        @Size(max = 200, message = "La observación admite máximo 200 caracteres")
        String observacion,

        // NotEmpty: la lista no puede ir vacia | Valid: revisa cada DetalleRequest
        @NotEmpty(message = "Debes indicar al menos un producto")
        @Valid
        List<DetalleRequest> detalles
) {}

// No lleva fecha ni usuario, La fecha la pone el servidor y el usuario sale del token JWT