package com.k4.drogueria.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import com.k4.drogueria.config.UsuarioActual;
import com.k4.drogueria.dto.request.SolicitudAprobacionRequest;
import com.k4.drogueria.dto.request.SolicitudRevisionRequest;
import com.k4.drogueria.dto.response.SolicitudAccesoResponse;
import com.k4.drogueria.service.SolicitudAccesoService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Aprueba o rechaza a las personas que se registran
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Solicitudes de acceso", description = "Aprobacion de usuarios nuevos")
@RestController
@RequestMapping("/solicitudes-acceso")
public class SolicitudAccesoController {

    private final SolicitudAccesoService solicitudAccesoService;
    private final UsuarioActual usuarioActual;

    public SolicitudAccesoController(
            SolicitudAccesoService solicitudAccesoService,
            UsuarioActual usuarioActual
    ) {
        this.solicitudAccesoService = solicitudAccesoService;
        this.usuarioActual = usuarioActual;
    }

    // Consultar solicitudes pendientes de una bodega
    @Operation(
            summary = "Accesos pendientes de una bodega",
            description = "Muestra las personas que esperan aprobacion en la bodega. Solo el admin de esa bodega o el admin global."
    )
    @GetMapping("/bodega/{bodegaId}/pendientes")
    public ResponseEntity<List<SolicitudAccesoResponse>> listarPendientesDeBodega(
            @PathVariable Long bodegaId
    ) {
        Long administradorId = usuarioActual.id();

        List<SolicitudAccesoResponse> solicitudes =
                solicitudAccesoService.listarPendientesDeBodega(
                        bodegaId,
                        administradorId
                );

        return ResponseEntity.ok(solicitudes);
    }

    // Consultar todas las solicitudes pendientes (admin global)
    @Operation(
            summary = "Todos los accesos pendientes",
            description = "Solo el administrador global. Muestra las solicitudes de todas las bodegas."
    )
    @GetMapping("/pendientes")
    public ResponseEntity<List<SolicitudAccesoResponse>> listarTodasPendientes() {
        Long administradorId = usuarioActual.id();

        List<SolicitudAccesoResponse> solicitudes =
                solicitudAccesoService.listarTodasPendientes(administradorId);

        return ResponseEntity.ok(solicitudes);
    }

    // Aprobar una solicitud y asignar un rol
    @Operation(
            summary = "Aprobar un acceso",
            description = "Activa al usuario y le da el rol elegido. Solo el admin global puede dar el rol ADMIN."
    )
    @PutMapping("/{solicitudId}/aprobar")
    public ResponseEntity<SolicitudAccesoResponse> aprobar(
            @PathVariable Long solicitudId,
            @Valid @RequestBody SolicitudAprobacionRequest request
    ) {
        Long administradorId = usuarioActual.id();

        SolicitudAccesoResponse respuesta =
                solicitudAccesoService.aprobar(
                        solicitudId,
                        administradorId,
                        request
                );

        return ResponseEntity.ok(respuesta);
    }

    // Rechazar una solicitud
    @Operation(
            summary = "Rechazar un acceso",
            description = "Rechaza la solicitud. Se puede escribir el motivo."
    )
    @PutMapping("/{solicitudId}/rechazar")
    public ResponseEntity<SolicitudAccesoResponse> rechazar(
            @PathVariable Long solicitudId,
            @RequestBody(required = false) @Valid SolicitudRevisionRequest request
    ) {
        Long administradorId = usuarioActual.id();

        SolicitudAccesoResponse respuesta =
                solicitudAccesoService.rechazar(
                        solicitudId,
                        administradorId,
                        request
                );

        return ResponseEntity.ok(respuesta);
    }
}
