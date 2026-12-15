package com.k4.drogueria.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import com.k4.drogueria.config.UsuarioActual;
import com.k4.drogueria.dto.request.SolicitudRequest;
import com.k4.drogueria.dto.request.SolicitudRevisionRequest;
import com.k4.drogueria.dto.response.SolicitudResponse;
import com.k4.drogueria.model.enums.EstadoSolicitud;
import com.k4.drogueria.service.SolicitudService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Recibe las peticiones de solicitudes de transferencia
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Solicitudes de transferencia", description = "Pedir productos a otra bodega")
@RestController
@RequestMapping("/solicitudes-transferencia")
public class SolicitudController {

    private final SolicitudService solicitudService;
    private final UsuarioActual usuarioActual;

    public SolicitudController(
            SolicitudService solicitudService,
            UsuarioActual usuarioActual
    ) {
        this.solicitudService = solicitudService;
        this.usuarioActual = usuarioActual;
    }

    // POST /solicitudes-transferencia
    // crear una solicitud de transferencia
    @Operation(
            summary = "Pedir productos a otra bodega",
            description = "Crea una solicitud PENDIENTE. El stock no cambia hasta que la aprueben."
    )
    @PostMapping
    public ResponseEntity<SolicitudResponse> crear(
            @Valid @RequestBody SolicitudRequest request
    ) {
        Long usuarioId = usuarioActual.id();

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(solicitudService.crear(request, usuarioId));
    }

    // GET /solicitudes-transferencia/bodega/1
    // consultar solicitudes enviadas y recibidas por una bodega
    @Operation(
            summary = "Solicitudes de una bodega",
            description = "Muestra las solicitudes enviadas y recibidas por la bodega."
    )
    @GetMapping("/bodega/{bodegaId}")
    public ResponseEntity<List<SolicitudResponse>> listarPorBodega(
            @PathVariable Long bodegaId
    ) {
        Long usuarioId = usuarioActual.id();

        return ResponseEntity.ok(
                solicitudService.listarPorBodega(bodegaId, usuarioId)
        );
    }

    // GET /solicitudes-transferencia
    // consultar todas las solicitudes (administrador global)
    @Operation(
            summary = "Listar todas las solicitudes",
            description = "Solo el administrador global."
    )
    @GetMapping
    public ResponseEntity<List<SolicitudResponse>> listarTodas() {
        Long usuarioId = usuarioActual.id();

        return ResponseEntity.ok(
                solicitudService.listarTodas(usuarioId)
        );
    }

    // GET /solicitudes-transferencia/bodega/1/pendientes
    // consultar solicitudes pendientes que debe responder una bodega
    @Operation(
            summary = "Solicitudes por responder",
            description = "Muestra lo que otras bodegas le pidieron a esta y falta responder. Solo su admin o encargado."
    )
    @GetMapping("/bodega/{bodegaId}/pendientes")
    public ResponseEntity<List<SolicitudResponse>> listarPendientesPorBodega(
            @PathVariable Long bodegaId
    ) {
        Long usuarioId = usuarioActual.id();

        return ResponseEntity.ok(
                solicitudService.listarPendientesPorBodega(
                        bodegaId,
                        usuarioId
                )
        );
    }

    // GET /solicitudes-transferencia/mis-solicitudes
    // consultar las solicitudes creadas por el usuario logueado
    @Operation(
            summary = "Mis solicitudes",
            description = "Muestra las solicitudes que creo el usuario del token."
    )
    @GetMapping("/mis-solicitudes")
    public ResponseEntity<List<SolicitudResponse>> listarMisSolicitudes() {
        Long usuarioId = usuarioActual.id();

        return ResponseEntity.ok(
                solicitudService.listarMisSolicitudes(usuarioId)
        );
    }

    // PUT /solicitudes-transferencia/1/aprobar
    // aprobar una solicitud y generar el movimiento de transferencia
    @Operation(
            summary = "Aprobar una solicitud",
            description = "La aprueba la bodega que entrega. Crea la transferencia y mueve el stock."
    )
    @PutMapping("/{solicitudId}/aprobar")
    public ResponseEntity<SolicitudResponse> aprobar(
            @PathVariable Long solicitudId,
            @Valid @RequestBody(required = false)
            SolicitudRevisionRequest request
    ) {
        Long usuarioId = usuarioActual.id();

        return ResponseEntity.ok(
                solicitudService.aprobar(
                        solicitudId,
                        request,
                        usuarioId
                )
        );
    }

    // PUT /solicitudes-transferencia/1/rechazar
    // rechazar una solicitud
    @Operation(
            summary = "Rechazar una solicitud",
            description = "Rechaza la solicitud sin mover el stock. Se puede escribir el motivo."
    )
    @PutMapping("/{solicitudId}/rechazar")
    public ResponseEntity<SolicitudResponse> rechazar(
            @PathVariable Long solicitudId,
            @Valid @RequestBody(required = false)
            SolicitudRevisionRequest request
    ) {
        Long usuarioId = usuarioActual.id();

        return ResponseEntity.ok(
                solicitudService.rechazar(
                        solicitudId,
                        request,
                        usuarioId
                )
        );
    }

    // GET /solicitudes-transferencia/estado/PENDIENTE
    // solicitudes de un estado (solo el admin global)
    @Operation(
            summary = "Solicitudes por estado",
            description = "Solo el administrador global. Filtra por PENDIENTE, APROBADA o RECHAZADA."
    )
    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<SolicitudResponse>> listarPorEstado(
            @PathVariable EstadoSolicitud estado
    ) {
        Long usuarioId = usuarioActual.id();
        return ResponseEntity.ok(
                solicitudService.listarPorEstado(usuarioId, estado)
        );
    }
}
