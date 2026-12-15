package com.k4.drogueria.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import com.k4.drogueria.config.UsuarioActual;
import com.k4.drogueria.dto.response.AuditoriaResponse;
import com.k4.drogueria.model.enums.TipoOperacion;
import com.k4.drogueria.service.AuditoriaService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

// recibe las peticiones HTTP de auditoria
@PreAuthorize("hasAnyRole('ADMIN','AUDITOR')")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Auditoria", description = "Consulta del historial de cambios")
@RestController
@RequestMapping("/auditoria")
public class AuditoriaController {

    private final AuditoriaService auditoriaService;
    private final UsuarioActual usuarioActual;

    public AuditoriaController(
            AuditoriaService auditoriaService,
            UsuarioActual usuarioActual
    ) {
        this.auditoriaService = auditoriaService;
        this.usuarioActual = usuarioActual;
    }

    // GET /auditoria
    // consultar las auditorias de su alcance
    @Operation(summary = "Consultar registros de auditoria", description = "Consultar registros de auditoria. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@GetMapping
    public ResponseEntity<List<AuditoriaResponse>> listarTodas() {
        return ResponseEntity.ok(
                auditoriaService.listarTodas(usuarioActual.id())
        );
    }

    // GET /auditoria/1
    // consultar una auditoria por su ID
    @Operation(summary = "Consultar un registro de auditoria", description = "Consultar un registro de auditoria. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@GetMapping("/{id}")
    public ResponseEntity<AuditoriaResponse> buscarPorId(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                auditoriaService.buscarPorId(id, usuarioActual.id())
        );
    }

    // GET /auditoria/filtrar?usuarioId=1&tipo=INSERTAR
    // filtrar por usuario, tipo de operacion o ambos
    @Operation(summary = "Filtrar registros de auditoria", description = "Filtrar registros de auditoria. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@GetMapping("/filtrar")
    public ResponseEntity<List<AuditoriaResponse>> filtrar(
            @RequestParam(required = false) Long usuarioId,
            @RequestParam(required = false) TipoOperacion tipo
    ) {
        return ResponseEntity.ok(
                auditoriaService.filtrar(usuarioId, tipo, usuarioActual.id())
        );
    }

    // GET /auditoria/registro?entidad=producto&entidadId=1
    // consultar el historial de cambios de un registro
    @Operation(summary = "Consultar auditoria por registro", description = "Consultar auditoria por registro. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@GetMapping("/registro")
    public ResponseEntity<List<AuditoriaResponse>> historialDeRegistro(
            @RequestParam String entidad,
            @RequestParam Long entidadId
    ) {
        return ResponseEntity.ok(
                auditoriaService.historialDeRegistro(entidad, entidadId, usuarioActual.id())
        );
    }

    // GET /auditoria/fechas?desde=2026-12-01&hasta=2026-12-09
    // consultar auditorias entre dos fechas
    @Operation(summary = "Consultar auditoria por fechas", description = "Consultar auditoria por fechas. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@GetMapping("/fechas")
    public ResponseEntity<List<AuditoriaResponse>> buscarPorRangoDeFechas(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate desde,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate hasta
    ) {
        return ResponseEntity.ok(
                auditoriaService.buscarPorRangoDeFechas(desde, hasta, usuarioActual.id())
        );
    }
}