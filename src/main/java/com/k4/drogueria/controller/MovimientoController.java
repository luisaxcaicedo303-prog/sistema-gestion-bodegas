package com.k4.drogueria.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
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
    @GetMapping
    public ResponseEntity<List<MovimientoResponse>> listarTodos() {

        return ResponseEntity.ok(
                movimientoService.listarTodos()
        );
    }

    // GET /movimientos/5
    // consultar un movimiento por su id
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
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<MovimientoResponse>> buscarPorUsuario(
            @PathVariable Long usuarioId
    ) {
        return ResponseEntity.ok(
                movimientoService.buscarPorUsuario(usuarioId)
        );
    }

    // GET /movimientos/recientes -> los 10 ultimos
    @GetMapping("/recientes")
    public ResponseEntity<List<MovimientoResponse>> listarRecientes() {
        return ResponseEntity.ok(movimientoService.listarRecientes());
    }

    // GET /movimientos/filtrar?tipo=ENTRADA&desde=2026-12-01&hasta=2026-12-31
    // movimientos de un tipo entre dos fechas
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