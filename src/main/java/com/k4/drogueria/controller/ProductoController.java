package com.k4.drogueria.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import com.k4.drogueria.config.UsuarioActual;
import com.k4.drogueria.dto.request.ProductoRequest;
import com.k4.drogueria.dto.response.HistorialPrecioResponse;
import com.k4.drogueria.dto.response.ProductoResponse;
import com.k4.drogueria.service.InventarioService;
import com.k4.drogueria.service.ProductoService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

// recibe las peticiones HTTP de productos y las pasa al service
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Productos", description = "Gestion de productos y precios")
@RestController
@RequestMapping("/productos")
public class ProductoController {

    private final ProductoService productoService;
    private final InventarioService inventarioService;
    private final UsuarioActual usuarioActual;

    public ProductoController(
            ProductoService productoService,
            InventarioService inventarioService,
            UsuarioActual usuarioActual
    ) {
        this.productoService = productoService;
        this.inventarioService = inventarioService;
        this.usuarioActual = usuarioActual;
    }

    // POST /productos -> crear
    @PreAuthorize("hasAuthority('ADMIN_GLOBAL')")
    @Operation(summary = "Registrar producto", description = "Registrar producto. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@PostMapping
    public ResponseEntity<ProductoResponse> registrar(
            @Valid @RequestBody ProductoRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(productoService.registrar(request));
    }

    // GET /productos -> listar todos
    @Operation(summary = "Listar productos", description = "Listar productos. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@GetMapping
    public ResponseEntity<List<ProductoResponse>> listarTodos() {
        return ResponseEntity.ok(productoService.listarTodos());
    }

    // GET /productos/3 -> un producto
    @Operation(summary = "Consultar producto por ID", description = "Consultar producto por ID. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@GetMapping("/{id}")
    public ResponseEntity<ProductoResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(productoService.buscarPorId(id));
    }

    // GET /productos/categoria/2 -> productos de una categoria
    @Operation(summary = "Consultar productos por categoria", description = "Consultar productos por categoria. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@GetMapping("/categoria/{categoriaId}")
    public ResponseEntity<List<ProductoResponse>> buscarPorCategoria(
            @PathVariable Long categoriaId
    ) {
        return ResponseEntity.ok(productoService.buscarPorCategoria(categoriaId));
    }

    // GET /productos/buscar?nombre=ibu -> por nombre
    @Operation(summary = "Buscar productos", description = "Buscar productos. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@GetMapping("/buscar")
    public ResponseEntity<List<ProductoResponse>> buscarPorNombre(
            @RequestParam String nombre
    ) {
        return ResponseEntity.ok(productoService.buscarPorNombre(nombre));
    }

    // GET /productos/precio?minimo=5000&maximo=10000 -> por rango de precio
    @Operation(summary = "Filtrar productos por precio", description = "Busca productos cuyo nombre contiene el texto enviado en el parametro nombre.")
@GetMapping("/precio")
    public ResponseEntity<List<ProductoResponse>> buscarPorRangoDePrecio(
            @RequestParam BigDecimal minimo,
            @RequestParam BigDecimal maximo
    ) {
        return ResponseEntity.ok(
                productoService.buscarPorRangoDePrecio(minimo, maximo)
        );
    }

    // GET /productos/mas-caros -> los 5 de mayor precio
    @Operation(summary = "Consultar productos de mayor precio", description = "Devuelve los cinco productos con el precio mas alto registrados en el catalogo.")
@GetMapping("/mas-caros")
    public ResponseEntity<List<ProductoResponse>> listarMasCaros() {
        return ResponseEntity.ok(productoService.listarMasCaros());
    }

    // GET /productos/stock-bajo -> productos con menos de 10 unidades (punto 6)
    // GET /productos/stock-bajo?limite=20 -> con otro limite
    @Operation(summary = "Consultar productos con stock bajo", description = "Devuelve productos cuyo stock disponible esta por debajo del limite indicado. Si no se envia limite, se utiliza 10 unidades.")
@GetMapping("/stock-bajo")
    public ResponseEntity<List<ProductoResponse>> listarStockBajo(
            @RequestParam(defaultValue = "10") Integer limite
    ) {
        return ResponseEntity.ok(inventarioService.listarProductosConStockBajo(limite));
    }

    // GET /productos/3/historial-precios -> cambios de precio de un producto
    @PreAuthorize("hasAnyRole('ADMIN','AUDITOR')")
    @Operation(summary = "Filtrar productos por precio", description = "Filtrar productos por precio. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@GetMapping("/{id}/historial-precios")
    public ResponseEntity<List<HistorialPrecioResponse>> historialDeProducto(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(productoService.historialDeProducto(id));
    }

    // GET /productos/historial-precios/fechas?desde=2026-12-01&hasta=2026-12-31
    // cambios de precio de todos los productos entre dos fechas
    @PreAuthorize("hasAnyRole('ADMIN','AUDITOR')")
    @Operation(summary = "Filtrar productos por precio", description = "Filtrar productos por precio. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@GetMapping("/historial-precios/fechas")
    public ResponseEntity<List<HistorialPrecioResponse>> historialPorFechas(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate desde,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate hasta
    ) {
        return ResponseEntity.ok(productoService.historialPorFechas(desde, hasta));
    }

    // PUT /productos/3 -> actualizar (si cambia el precio queda en el historial)
    @PreAuthorize("hasAuthority('ADMIN_GLOBAL')")
    @Operation(summary = "Actualizar producto", description = "Actualizar producto. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@PutMapping("/{id}")
    public ResponseEntity<ProductoResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ProductoRequest request
    ) {
        return ResponseEntity.ok(
                productoService.actualizar(id, request, usuarioActual.id())
        );
    }

    // DELETE /productos/3 -> eliminar
    @PreAuthorize("hasAuthority('ADMIN_GLOBAL')")
    @Operation(summary = "Eliminar producto", description = "Eliminar producto. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        productoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
