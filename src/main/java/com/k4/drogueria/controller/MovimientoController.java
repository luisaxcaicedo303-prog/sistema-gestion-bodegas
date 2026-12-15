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

// Recibe las peticiones de movimientos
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
    @Operation(
            summary = "Registrar un movimiento",
            description = "ENTRADA: solo bodega destino. SALIDA: solo bodega origen. TRANSFERENCIA: las dos. Actualiza el stock solo. Si no hay stock o espacio responde 400. El auditor no puede registrar."
    )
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
    // cada usuario ve solo los de su bodega; el admin global ve todos
    @Operation(
            summary = "Listar movimientos",
            description = "El admin global ve todos. Los demas solo ven los movimientos de su bodega."
    )
    @GetMapping
    public ResponseEntity<List<MovimientoResponse>> listarTodos() {

        return ResponseEntity.ok(
                movimientoService.listarTodos(usuarioActual.id())
        );
    }

    // GET /movimientos/5
    // consultar un movimiento por su id
    @Operation(
            summary = "Ver un movimiento",
            description = "Muestra un movimiento con sus productos y cantidades. Si no existe responde 404."
    )
    @GetMapping("/{id}")
    public ResponseEntity<MovimientoResponse> buscarPorId(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                movimientoService.buscarPorId(id, usuarioActual.id())
        );
    }

    // GET /movimientos/fechas?desde=2026-12-01&hasta=2026-12-09
    // consultar movimientos entre dos fechas
    @Operation(
            summary = "Movimientos entre dos fechas",
            description = "Filtra por rango de fechas (BETWEEN). Formato: 2026-12-01."
    )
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
                movimientoService.buscarPorRangoDeFechas(desde, hasta, usuarioActual.id())
        );
    }

    // GET /movimientos/tipo/ENTRADA
    // consultar movimientos segun su tipo
    @Operation(
            summary = "Movimientos por tipo",
            description = "Filtra por ENTRADA, SALIDA o TRANSFERENCIA."
    )
    @GetMapping("/tipo/{tipo}")
    public ResponseEntity<List<MovimientoResponse>> buscarPorTipo(
            @PathVariable TipoMovimiento tipo
    ) {
        return ResponseEntity.ok(
                movimientoService.buscarPorTipo(tipo, usuarioActual.id())
        );
    }

    // GET /movimientos/bodega/1
    // consultar movimientos donde una bodega sea origen o destino
    @Operation(
            summary = "Movimientos de una bodega",
            description = "Muestra los movimientos donde la bodega entrega o recibe."
    )
    @GetMapping("/bodega/{bodegaId}")
    public ResponseEntity<List<MovimientoResponse>> buscarPorBodega(
            @PathVariable Long bodegaId
    ) {
        return ResponseEntity.ok(
                movimientoService.buscarPorBodega(bodegaId, usuarioActual.id())
        );
    }

    // GET /movimientos/usuario/1
    // consultar movimientos realizados por un usuario
    @Operation(
            summary = "Movimientos de un usuario",
            description = "Muestra los movimientos que registro el usuario indicado."
    )
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<MovimientoResponse>> buscarPorUsuario(
            @PathVariable Long usuarioId
    ) {
        return ResponseEntity.ok(
                movimientoService.buscarPorUsuario(usuarioId, usuarioActual.id())
        );
    }

    // GET /movimientos/recientes -> los 10 ultimos
    @Operation(
            summary = "Ultimos 10 movimientos",
            description = "Muestra los 10 movimientos mas nuevos."
    )
    @GetMapping("/recientes")
    public ResponseEntity<List<MovimientoResponse>> listarRecientes() {
        return ResponseEntity.ok(movimientoService.listarRecientes(usuarioActual.id()));
    }

    // GET /movimientos/filtrar?tipo=ENTRADA&desde=2026-12-01&hasta=2026-12-31
    // movimientos de un tipo entre dos fechas
    @Operation(
            summary = "Movimientos por tipo y fechas",
            description = "Filtra por tipo y rango de fechas al mismo tiempo."
    )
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
                movimientoService.buscarPorTipoYFechas(tipo, desde, hasta, usuarioActual.id())
        );
    }
}