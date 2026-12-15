package com.k4.drogueria.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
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
    @PostMapping
    public ResponseEntity<BodegaResponse> registrar(
            @Valid @RequestBody BodegaRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(bodegaService.registrar(request));
    }

    // GET /bodegas listar todas
    @GetMapping
    public ResponseEntity<List<BodegaResponse>> listarTodas() {
        return ResponseEntity.ok(bodegaService.listarTodas());
    }

    // GET /bodegas/3  una bodega (@PathVariable lee el 3 de la URL)
    @GetMapping("/{id}")
    public ResponseEntity<BodegaResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(bodegaService.buscarPorId(id));
    }

    // GET /bodegas/ciudad/1 bodegas de una ciudad
    @GetMapping("/ciudad/{ciudadId}")
    public ResponseEntity<List<BodegaResponse>> buscarPorCiudad(
            @PathVariable Long ciudadId
    ) {
        return ResponseEntity.ok(bodegaService.buscarPorCiudad(ciudadId));
    }

    // GET /bodegas/sin-encargado  bodegas sin encargado
    @GetMapping("/sin-encargado")
    public ResponseEntity<List<BodegaResponse>> listarSinEncargado() {
        return ResponseEntity.ok(bodegaService.listarSinEncargado());
    }

    // GET /bodegas/buscar?nombre=bog - por nombre (@RequestParam lee lo que va despues del ?)
    @GetMapping("/buscar")
    public ResponseEntity<List<BodegaResponse>> buscarPorNombre(
            @RequestParam String nombre
    ) {
        return ResponseEntity.ok(bodegaService.buscarPorNombre(nombre));
    }

    // PUT /bodegas/3  actualizar
    @PreAuthorize("hasAuthority('ADMIN_GLOBAL')")
    @PutMapping("/{id}")
    public ResponseEntity<BodegaResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody BodegaRequest request
    ) {
        return ResponseEntity.ok(bodegaService.actualizar(id, request));
    }

    // DELETE /bodegas/3  eliminar (204: salio bien y no hay nada que devolver)
    @PreAuthorize("hasAuthority('ADMIN_GLOBAL')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        bodegaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    // GET /bodegas/encargado/5 bodegas de un encargado
    @GetMapping("/encargado/{encargadoId}")
    public ResponseEntity<List<BodegaResponse>> buscarPorEncargado(
            @PathVariable Long encargadoId
    ) {
        return ResponseEntity.ok(bodegaService.buscarPorEncargado(encargadoId));
    }

    // GET /bodegas/capacidad?minima=5000 bodegas con esa capacidad o mas
    @GetMapping("/capacidad")
    public ResponseEntity<List<BodegaResponse>> buscarPorCapacidad(
            @RequestParam BigDecimal minima
    ) {
        return ResponseEntity.ok(bodegaService.buscarPorCapacidad(minima));
    }
}