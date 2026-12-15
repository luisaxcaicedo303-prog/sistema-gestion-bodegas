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
    @Operation(summary = "Consultar solicitudes de acceso pendientes", description = "Consultar solicitudes de acceso pendientes. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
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
    @Operation(summary = "Consultar solicitudes de acceso pendientes", description = "Consultar solicitudes de acceso pendientes. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@GetMapping("/pendientes")
    public ResponseEntity<List<SolicitudAccesoResponse>> listarTodasPendientes() {
        Long administradorId = usuarioActual.id();

        List<SolicitudAccesoResponse> solicitudes =
                solicitudAccesoService.listarTodasPendientes(administradorId);

        return ResponseEntity.ok(solicitudes);
    }

    // Aprobar una solicitud y asignar un rol
    @Operation(summary = "Aprobar solicitud de acceso", description = "Aprobar solicitud de acceso. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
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
    @Operation(summary = "Rechazar solicitud de acceso", description = "Rechazar solicitud de acceso. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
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
