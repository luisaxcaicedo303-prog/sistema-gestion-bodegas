package com.k4.drogueria.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import com.k4.drogueria.config.UsuarioActual;
import com.k4.drogueria.dto.request.SolicitudAprobacionRequest;
import com.k4.drogueria.dto.request.SolicitudRevisionRequest;
import com.k4.drogueria.dto.response.SolicitudAccesoResponse;
import com.k4.drogueria.service.SolicitudAccesoService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
    @GetMapping("/pendientes")
    public ResponseEntity<List<SolicitudAccesoResponse>> listarTodasPendientes() {
        Long administradorId = usuarioActual.id();

        List<SolicitudAccesoResponse> solicitudes =
                solicitudAccesoService.listarTodasPendientes(administradorId);

        return ResponseEntity.ok(solicitudes);
    }

    // Aprobar una solicitud y asignar un rol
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
