package com.k4.drogueria.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import com.k4.drogueria.dto.response.CatalogoResponse;
import com.k4.drogueria.dto.response.CiudadResponse;
import com.k4.drogueria.service.CatalogoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// recibe las peticiones HTTP de los catalogos
// /catalogos/ciudades y /catalogos/bodegas son publicos (formulario de registro)
@Tag(name = "Catalogos", description = "Listas para los formularios")
@RestController
@RequestMapping("/catalogos")
public class CatalogoController {

    private final CatalogoService catalogoService;

    public CatalogoController(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    // GET /catalogos/ciudades
    // consultar todas las ciudades
    @GetMapping("/ciudades")
    public ResponseEntity<List<CiudadResponse>> listarCiudades() {
        return ResponseEntity.ok(
                catalogoService.listarCiudades()
        );
    }

    // GET /catalogos/ciudades/departamento/1
    // consultar ciudades de un departamento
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
    @GetMapping("/categorias")
    public ResponseEntity<List<CatalogoResponse>> listarCategorias() {
        return ResponseEntity.ok(catalogoService.listarCategorias());
    }

    // GET /catalogos/departamentos
    @GetMapping("/departamentos")
    public ResponseEntity<List<CatalogoResponse>> listarDepartamentos() {
        return ResponseEntity.ok(catalogoService.listarDepartamentos());
    }

    // GET /catalogos/roles
    @GetMapping("/roles")
    public ResponseEntity<List<CatalogoResponse>> listarRoles() {
        return ResponseEntity.ok(catalogoService.listarRoles());
    }
}
