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

// Recibe las peticiones de auditoria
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
    @Operation(
            summary = "Ver toda la auditoria",
            description = "Muestra los cambios hechos en el sistema, del mas reciente al mas antiguo. Pueden usarlo administradores y auditores; cada uno ve lo de su bodega y el admin global ve todo."
    )
    @GetMapping
    public ResponseEntity<List<AuditoriaResponse>> listarTodas() {
        return ResponseEntity.ok(
                auditoriaService.listarTodas(usuarioActual.id())
        );
    }

    // GET /auditoria/1
    // consultar una auditoria por su ID
    @Operation(
            summary = "Ver una auditoria",
            description = "Muestra un cambio con sus valores de antes y despues. Si no existe responde 404."
    )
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
    @Operation(
            summary = "Filtrar auditoria por usuario o tipo",
            description = "Filtra por usuario, por tipo de operacion (INSERTAR, ACTUALIZAR, BORRAR) o por los dos. Los filtros son opcionales."
    )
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
    @Operation(
            summary = "Ver el historial de un registro",
            description = "Muestra todos los cambios de un solo registro. Ejemplo: entidad=producto y entidadId=1."
    )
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
    @Operation(
            summary = "Filtrar auditoria por fechas",
            description = "Muestra los cambios hechos entre dos fechas. Formato: 2026-12-01."
    )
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