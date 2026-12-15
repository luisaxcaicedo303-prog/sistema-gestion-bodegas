package com.k4.drogueria.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import com.k4.drogueria.config.UsuarioActual;
import com.k4.drogueria.dto.request.MovimientoRequest;
import com.k4.drogueria.dto.response.MovimientoResponse;
import com.k4.drogueria.model.enums.TipoMovimiento;
import com.k4.drogueria.service.MovimientoService;

import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

// recibe las peticiones HTTP de movimientos
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Movimientos", description = "Entradas, salidas y transferencias")
@RestController
@RequestMapping("/movimientos")
public class MovimientoController {

    private final MovimientoService movimientoService;
    private final UsuarioActual usuarioActual;

    public MovimientoController(
            MovimientoService movimientoService,
            UsuarioActual usuarioActual
    ) {
        this.movimientoService = movimientoService;
        this.usuarioActual = usuarioActual;
    }

    // POST /movimientos
    // registrar una entrada, salida o transferencia
    @PreAuthorize("hasAnyRole('ADMIN','ENCARGADO_BODEGA','EMPLEADO')")
    @Operation(summary = "Registrar entrada, salida o transferencia", description = "Registrar entrada, salida o transferencia. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@PostMapping
    public ResponseEntity<MovimientoResponse> registrar(
            @Valid @RequestBody MovimientoRequest request
    ) {
        Long usuarioId = usuarioActual.id();

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(movimientoService.registrar(request, usuarioId));
    }

    // GET /movimientos
    // consultar todos los movimientos, del mas reciente al mas antiguo
    @Operation(summary = "Listar movimientos", description = "Listar movimientos. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@GetMapping
    public ResponseEntity<List<MovimientoResponse>> listarTodos() {

        return ResponseEntity.ok(
                movimientoService.listarTodos()
        );
    }

    // GET /movimientos/5
    // consultar un movimiento por su id
    @Operation(summary = "Consultar detalle de un movimiento", description = "Consultar detalle de un movimiento. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@GetMapping("/{id}")
    public ResponseEntity<MovimientoResponse> buscarPorId(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                movimientoService.buscarPorId(id)
        );
    }

    // GET /movimientos/fechas?desde=2026-12-01&hasta=2026-12-09
    // consultar movimientos entre dos fechas
    @Operation(summary = "Consultar movimientos por rango de fechas", description = "Consultar movimientos por rango de fechas. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@GetMapping("/fechas")
    public ResponseEntity<List<MovimientoResponse>> buscarPorRangoDeFechas(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate desde,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate hasta
    ) {
        return ResponseEntity.ok(
                movimientoService.buscarPorRangoDeFechas(desde, hasta)
        );
    }

    // GET /movimientos/tipo/ENTRADA
    // consultar movimientos segun su tipo
    @Operation(summary = "Consultar movimientos por tipo", description = "Consultar movimientos por tipo. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@GetMapping("/tipo/{tipo}")
    public ResponseEntity<List<MovimientoResponse>> buscarPorTipo(
            @PathVariable TipoMovimiento tipo
    ) {
        return ResponseEntity.ok(
                movimientoService.buscarPorTipo(tipo)
        );
    }

    // GET /movimientos/bodega/1
    // consultar movimientos donde una bodega sea origen o destino
    @Operation(summary = "Consultar movimientos por bodega", description = "Consultar movimientos por bodega. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@GetMapping("/bodega/{bodegaId}")
    public ResponseEntity<List<MovimientoResponse>> buscarPorBodega(
            @PathVariable Long bodegaId
    ) {
        return ResponseEntity.ok(
                movimientoService.buscarPorBodega(bodegaId)
        );
    }

    // GET /movimientos/usuario/1
    // consultar movimientos realizados por un usuario
    @Operation(summary = "Consultar movimientos por usuario", description = "Consultar movimientos por usuario. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<MovimientoResponse>> buscarPorUsuario(
            @PathVariable Long usuarioId
    ) {
        return ResponseEntity.ok(
                movimientoService.buscarPorUsuario(usuarioId)
        );
    }

    // GET /movimientos/recientes -> los 10 ultimos
    @Operation(summary = "Consultar movimientos recientes", description = "Consultar movimientos recientes. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@GetMapping("/recientes")
    public ResponseEntity<List<MovimientoResponse>> listarRecientes() {
        return ResponseEntity.ok(movimientoService.listarRecientes());
    }

    // GET /movimientos/filtrar?tipo=ENTRADA&desde=2026-12-01&hasta=2026-12-31
    // movimientos de un tipo entre dos fechas
    @Operation(summary = "Filtrar movimientos", description = "Filtrar movimientos. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@GetMapping("/filtrar")
    public ResponseEntity<List<MovimientoResponse>> filtrar(
            @RequestParam TipoMovimiento tipo,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate desde,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate hasta
    ) {
        return ResponseEntity.ok(
                movimientoService.buscarPorTipoYFechas(tipo, desde, hasta)
        );
    }
}