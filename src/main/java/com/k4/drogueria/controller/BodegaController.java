package com.k4.drogueria.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import com.k4.drogueria.dto.request.BodegaRequest;
import com.k4.drogueria.dto.response.BodegaResponse;
import com.k4.drogueria.service.BodegaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
@Validated

// Recibe las peticiones de bodegas y llama al service
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Bodegas", description = "Gestion de bodegas")
@RestController
@RequestMapping("/bodegas")
public class BodegaController {

    private final BodegaService bodegaService;

    public BodegaController(BodegaService bodegaService) {
        this.bodegaService = bodegaService;
    }

    // POST /bodegas  crear (@Valid activa las validaciones del request)
    @PreAuthorize("hasAuthority('ADMIN_GLOBAL')")
    @Operation(
            summary = "Crear una bodega",
            description = "Solo el administrador global. No se puede repetir el nombre. Responde 201 si se crea y 409 si ya existe."
    )
    @PostMapping
    public ResponseEntity<BodegaResponse> registrar(
            @Valid @RequestBody BodegaRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(bodegaService.registrar(request));
    }

    // GET /bodegas listar todas
    @Operation(
            summary = "Listar bodegas",
            description = "Muestra todas las bodegas ordenadas por nombre. Cualquier usuario con sesion."
    )
    @GetMapping
    public ResponseEntity<List<BodegaResponse>> listarTodas() {
        return ResponseEntity.ok(bodegaService.listarTodas());
    }

    // GET /bodegas/3  una bodega (@PathVariable lee el 3 de la URL)
    @Operation(
            summary = "Ver una bodega",
            description = "Busca una bodega por su id. Si no existe responde 404."
    )
    @GetMapping("/{id}")
    public ResponseEntity<BodegaResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(bodegaService.buscarPorId(id));
    }

    // GET /bodegas/ciudad/1 bodegas de una ciudad
    @Operation(
            summary = "Bodegas de una ciudad",
            description = "Muestra las bodegas que estan en la ciudad indicada."
    )
    @GetMapping("/ciudad/{ciudadId}")
    public ResponseEntity<List<BodegaResponse>> buscarPorCiudad(
            @PathVariable Long ciudadId
    ) {
        return ResponseEntity.ok(bodegaService.buscarPorCiudad(ciudadId));
    }

    // GET /bodegas/sin-encargado  bodegas sin encargado
    @Operation(
            summary = "Bodegas sin encargado",
            description = "Muestra las bodegas que todavia no tienen encargado."
    )
    @GetMapping("/sin-encargado")
    public ResponseEntity<List<BodegaResponse>> listarSinEncargado() {
        return ResponseEntity.ok(bodegaService.listarSinEncargado());
    }

    // GET /bodegas/buscar?nombre=bog - por nombre (@RequestParam lee lo que va despues del ?)
    @Operation(
            summary = "Buscar bodegas por nombre",
            description = "Busca con una parte del nombre. Ejemplo: nombre=bog."
    )
    @GetMapping("/buscar")
    public ResponseEntity<List<BodegaResponse>> buscarPorNombre(
            @RequestParam String nombre
    ) {
        return ResponseEntity.ok(bodegaService.buscarPorNombre(nombre));
    }

    // PUT /bodegas/3  actualizar
    @PreAuthorize("hasAuthority('ADMIN_GLOBAL')")
    @Operation(
            summary = "Actualizar una bodega",
            description = "Solo el administrador global. Cambia los datos de la bodega indicada."
    )
    @PutMapping("/{id}")
    public ResponseEntity<BodegaResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody BodegaRequest request
    ) {
        return ResponseEntity.ok(bodegaService.actualizar(id, request));
    }

    // DELETE /bodegas/3  eliminar (204: salio bien y no hay nada que devolver)
    @PreAuthorize("hasAuthority('ADMIN_GLOBAL')")
    @Operation(
            summary = "Eliminar una bodega",
            description = "Solo el administrador global. Solo se elimina si no tiene inventario ni movimientos; si tiene, responde 409."
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        bodegaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    // GET /bodegas/encargado/5 bodegas de un encargado
    @Operation(
            summary = "Bodegas de un encargado",
            description = "Muestra las bodegas que maneja el usuario indicado."
    )
    @GetMapping("/encargado/{encargadoId}")
    public ResponseEntity<List<BodegaResponse>> buscarPorEncargado(
            @PathVariable Long encargadoId
    ) {
        return ResponseEntity.ok(bodegaService.buscarPorEncargado(encargadoId));
    }

    // GET /bodegas/capacidad?minima=5000 bodegas con esa capacidad o mas
    @Operation(
            summary = "Bodegas por capacidad minima",
            description = "Muestra las bodegas con esa capacidad o mas. Ejemplo: minima=5000."
    )
    @GetMapping("/capacidad")
    public ResponseEntity<List<BodegaResponse>> buscarPorCapacidad(
            @RequestParam BigDecimal minima
    ) {
        return ResponseEntity.ok(bodegaService.buscarPorCapacidad(minima));
    }
}