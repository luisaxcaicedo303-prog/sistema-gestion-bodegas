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

// recibe las peticiones HTTP de solicitudes de transferencia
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
    @Operation(summary = "Crear solicitud de transferencia", description = "Crear solicitud de transferencia. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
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
    @Operation(summary = "Consultar solicitudes de una bodega", description = "Consultar solicitudes de una bodega. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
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
    @Operation(summary = "Consultar solicitudes de transferencia", description = "Consultar solicitudes de transferencia. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@GetMapping
    public ResponseEntity<List<SolicitudResponse>> listarTodas() {
        Long usuarioId = usuarioActual.id();

        return ResponseEntity.ok(
                solicitudService.listarTodas(usuarioId)
        );
    }

    // GET /solicitudes-transferencia/bodega/1/pendientes
    // consultar solicitudes pendientes que debe responder una bodega
    @Operation(summary = "Consultar solicitudes de transferencia pendientes", description = "Consultar solicitudes de transferencia pendientes. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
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
    @Operation(summary = "Consultar mis solicitudes de transferencia", description = "Consultar mis solicitudes de transferencia. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@GetMapping("/mis-solicitudes")
    public ResponseEntity<List<SolicitudResponse>> listarMisSolicitudes() {
        Long usuarioId = usuarioActual.id();

        return ResponseEntity.ok(
                solicitudService.listarMisSolicitudes(usuarioId)
        );
    }

    // PUT /solicitudes-transferencia/1/aprobar
    // aprobar una solicitud y generar el movimiento de transferencia
    @Operation(summary = "Aprobar una solicitud de transferencia", description = "Aprobar una solicitud de transferencia. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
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
    @Operation(summary = "Rechazar una solicitud de transferencia", description = "Rechazar una solicitud de transferencia. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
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
    @Operation(summary = "Consultar solicitudes por estado", description = "Consultar solicitudes por estado. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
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
