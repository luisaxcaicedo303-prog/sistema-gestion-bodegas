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

// recibe las peticiones HTTP de bodegas y las pasa al service
// el controller no tiene logica: solo recibe y responde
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
    @Operation(summary = "Registrar una bodega", description = "Registrar una bodega. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@PostMapping
    public ResponseEntity<BodegaResponse> registrar(
            @Valid @RequestBody BodegaRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(bodegaService.registrar(request));
    }

    // GET /bodegas listar todas
    @Operation(summary = "Consultar bodegas", description = "Consultar bodegas. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@GetMapping
    public ResponseEntity<List<BodegaResponse>> listarTodas() {
        return ResponseEntity.ok(bodegaService.listarTodas());
    }

    // GET /bodegas/3  una bodega (@PathVariable lee el 3 de la URL)
    @Operation(summary = "Consultar una bodega por ID", description = "Consultar una bodega por ID. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@GetMapping("/{id}")
    public ResponseEntity<BodegaResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(bodegaService.buscarPorId(id));
    }

    // GET /bodegas/ciudad/1 bodegas de una ciudad
    @Operation(summary = "Consultar bodegas por ciudad", description = "Consultar bodegas por ciudad. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@GetMapping("/ciudad/{ciudadId}")
    public ResponseEntity<List<BodegaResponse>> buscarPorCiudad(
            @PathVariable Long ciudadId
    ) {
        return ResponseEntity.ok(bodegaService.buscarPorCiudad(ciudadId));
    }

    // GET /bodegas/sin-encargado  bodegas sin encargado
    @Operation(summary = "Consultar bodegas sin encargado", description = "Consultar bodegas sin encargado. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@GetMapping("/sin-encargado")
    public ResponseEntity<List<BodegaResponse>> listarSinEncargado() {
        return ResponseEntity.ok(bodegaService.listarSinEncargado());
    }

    // GET /bodegas/buscar?nombre=bog - por nombre (@RequestParam lee lo que va despues del ?)
    @Operation(summary = "Buscar bodegas por criterios", description = "Buscar bodegas por criterios. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@GetMapping("/buscar")
    public ResponseEntity<List<BodegaResponse>> buscarPorNombre(
            @RequestParam String nombre
    ) {
        return ResponseEntity.ok(bodegaService.buscarPorNombre(nombre));
    }

    // PUT /bodegas/3  actualizar
    @PreAuthorize("hasAuthority('ADMIN_GLOBAL')")
    @Operation(summary = "Actualizar una bodega", description = "Actualizar una bodega. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@PutMapping("/{id}")
    public ResponseEntity<BodegaResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody BodegaRequest request
    ) {
        return ResponseEntity.ok(bodegaService.actualizar(id, request));
    }

    // DELETE /bodegas/3  eliminar (204: salio bien y no hay nada que devolver)
    @PreAuthorize("hasAuthority('ADMIN_GLOBAL')")
    @Operation(summary = "Eliminar una bodega", description = "Eliminar una bodega. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        bodegaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    // GET /bodegas/encargado/5 bodegas de un encargado
    @Operation(summary = "Consultar bodegas por encargado", description = "Consultar bodegas por encargado. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@GetMapping("/encargado/{encargadoId}")
    public ResponseEntity<List<BodegaResponse>> buscarPorEncargado(
            @PathVariable Long encargadoId
    ) {
        return ResponseEntity.ok(bodegaService.buscarPorEncargado(encargadoId));
    }

    // GET /bodegas/capacidad?minima=5000 bodegas con esa capacidad o mas
    @Operation(summary = "Consultar capacidad de bodegas", description = "Consultar capacidad de bodegas. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@GetMapping("/capacidad")
    public ResponseEntity<List<BodegaResponse>> buscarPorCapacidad(
            @RequestParam BigDecimal minima
    ) {
        return ResponseEntity.ok(bodegaService.buscarPorCapacidad(minima));
    }
}