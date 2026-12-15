package com.k4.drogueria.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import com.k4.drogueria.dto.request.CiudadRequest;
import com.k4.drogueria.dto.response.CatalogoResponse;
import com.k4.drogueria.dto.response.CiudadResponse;
import com.k4.drogueria.service.CatalogoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Recibe las peticiones de los catalogos
// /catalogos/ciudades y /catalogos/bodegas son publicos (formulario de registro)
@Tag(name = "Catalogos", description = "Listas para los formularios")
@RestController
@RequestMapping("/catalogos")
public class CatalogoController {

    private final CatalogoService catalogoService;

    public CatalogoController(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    // POST /catalogos/ciudades
    // guardar una ciudad nueva
    @PreAuthorize("hasAuthority('ADMIN_GLOBAL')")
    @Operation(
            summary = "Guardar una ciudad",
            description = "Solo el administrador global. Guarda la ciudad y su departamento. Si ya existe devuelve la que esta guardada."
    )
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping("/ciudades")
    public ResponseEntity<CiudadResponse> guardarCiudad(
            @Valid @RequestBody CiudadRequest request
    ) {
        return ResponseEntity.ok(catalogoService.guardarCiudad(request));
    }

    // GET /catalogos/ciudades
    // consultar todas las ciudades
    @Operation(
            summary = "Listar ciudades",
            description = "Lista de ciudades para los formularios. Es publico, no pide token."
    )
    @GetMapping("/ciudades")
    public ResponseEntity<List<CiudadResponse>> listarCiudades() {
        return ResponseEntity.ok(
                catalogoService.listarCiudades()
        );
    }

    // GET /catalogos/ciudades/departamento/1
    // consultar ciudades de un departamento
    @Operation(
            summary = "Ciudades de un departamento",
            description = "Muestra las ciudades del departamento indicado."
    )
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/ciudades/departamento/{departamentoId}")
    public ResponseEntity<List<CiudadResponse>> listarCiudadesPorDepartamento(
            @PathVariable Long departamentoId
    ) {
        return ResponseEntity.ok(
                catalogoService.listarCiudadesPorDepartamento(departamentoId)
        );
    }

    // GET /catalogos/ciudades/buscar?texto=buca
    // buscar ciudades por nombre
    @Operation(
            summary = "Buscar ciudades por nombre",
            description = "Busca con una parte del nombre. Ejemplo: texto=buca."
    )
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/ciudades/buscar")
    public ResponseEntity<List<CiudadResponse>> buscarCiudades(
            @RequestParam String texto
    ) {
        return ResponseEntity.ok(
                catalogoService.buscarCiudades(texto)
        );
    }

    // GET /catalogos/bodegas?ciudadId=1
    // bodegas de una ciudad, solo id y nombre
    @Operation(
            summary = "Bodegas de una ciudad para el registro",
            description = "Muestra id y nombre de las bodegas de una ciudad. Es publico porque lo usa el formulario de registro."
    )
    @GetMapping("/bodegas")
    public ResponseEntity<List<CatalogoResponse>> listarBodegasPorCiudad(
            @RequestParam Long ciudadId
    ) {
        return ResponseEntity.ok(
                catalogoService.listarBodegasPorCiudad(ciudadId)
        );
    }

    // GET /catalogos/categorias
    // categorias de productos
    @Operation(
            summary = "Listar categorias",
            description = "Muestra las categorias de los productos. Cualquier usuario con sesion."
    )
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/categorias")
    public ResponseEntity<List<CatalogoResponse>> listarCategorias() {
        return ResponseEntity.ok(catalogoService.listarCategorias());
    }

    // GET /catalogos/departamentos
    @Operation(
            summary = "Listar departamentos",
            description = "Muestra los departamentos registrados. Cualquier usuario con sesion."
    )
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/departamentos")
    public ResponseEntity<List<CatalogoResponse>> listarDepartamentos() {
        return ResponseEntity.ok(catalogoService.listarDepartamentos());
    }

    // GET /catalogos/roles
    @Operation(
            summary = "Listar roles",
            description = "Muestra los roles del sistema: ADMIN, ENCARGADO_BODEGA, AUDITOR y EMPLEADO."
    )
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/roles")
    public ResponseEntity<List<CatalogoResponse>> listarRoles() {
        return ResponseEntity.ok(catalogoService.listarRoles());
    }
}
