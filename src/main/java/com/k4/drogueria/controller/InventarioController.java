package com.k4.drogueria.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import com.k4.drogueria.dto.response.InventarioResponse;
import com.k4.drogueria.dto.response.ProductoResponse;
import com.k4.drogueria.service.InventarioService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// recibe las peticiones HTTP de inventario
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Inventario", description = "Stock por bodega")
@RestController
@RequestMapping("/inventarios")
public class InventarioController {

    private final InventarioService inventarioService;

    public InventarioController(InventarioService inventarioService) {
        this.inventarioService = inventarioService;
    }

    // GET /inventarios/bodega/1 consultar todo el inventario de la bodega

    @Operation(summary = "Consultar inventario por bodega", description = "Consultar inventario por bodega. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@GetMapping("/bodega/{bodegaId}")
    public ResponseEntity<List<InventarioResponse>> listarPorBodega(
            @PathVariable Long bodegaId
    ) {
        return ResponseEntity.ok(
                inventarioService.listarPorBodega(bodegaId)
        );
    }

    // GET /inventarios/producto/1
    // consultar el stock de un producto en todas las bodegas
    @Operation(summary = "Consultar inventario por producto", description = "Consultar inventario por producto. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@GetMapping("/producto/{productoId}")
    public ResponseEntity<List<InventarioResponse>> listarPorProducto(
            @PathVariable Long productoId
    ) {
        return ResponseEntity.ok(
                inventarioService.listarPorProducto(productoId)
        );
    }

    // GET /inventarios/producto/1/bodega/2
    // consultar la cantidad de un producto en una bodega
    @Operation(summary = "Consultar stock de un producto en una bodega", description = "Consultar stock de un producto en una bodega. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@GetMapping("/producto/{productoId}/bodega/{bodegaId}")
    public ResponseEntity<InventarioResponse> consultar(
            @PathVariable Long productoId,
            @PathVariable Long bodegaId
    ) {
        return ResponseEntity.ok(
                inventarioService.consultar(productoId, bodegaId)
        );
    }

    // GET /inventarios/stock-bajo?limite=10
    // consultar registros de inventario con stock inferior al limite
    @Operation(summary = "Consultar inventario con stock bajo", description = "Consultar inventario con stock bajo. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@GetMapping("/stock-bajo")
    public ResponseEntity<List<InventarioResponse>> listarStockBajo(
            @RequestParam(defaultValue = "10") Integer limite
    ) {
        return ResponseEntity.ok(
                inventarioService.listarStockBajo(limite)
        );
    }

    // GET /inventarios/bodega/1/stock-bajo?limite=10
    // consultar productos con stock bajo en una bodega especifica
    @Operation(summary = "Consultar inventario con stock bajo", description = "Consultar inventario con stock bajo. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@GetMapping("/bodega/{bodegaId}/stock-bajo")
    public ResponseEntity<List<InventarioResponse>> listarStockBajoPorBodega(
            @PathVariable Long bodegaId,
            @RequestParam(defaultValue = "10") Integer limite
    ) {
        return ResponseEntity.ok(
                inventarioService.listarStockBajoPorBodega(
                        bodegaId,
                        limite
                )
        );
    }

    // GET /inventarios/productos-stock-bajo?limite=10
    // consultar productos cuyo stock total entre todas las bodegas
    // sea inferior al limite
    @Operation(summary = "Consultar inventario con stock bajo", description = "Consultar inventario con stock bajo. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@GetMapping("/productos-stock-bajo")
    public ResponseEntity<List<ProductoResponse>> listarProductosConStockBajo(
            @RequestParam(defaultValue = "10") Integer limite
    ) {
        return ResponseEntity.ok(
                inventarioService.listarProductosConStockBajo(limite)
        );
    }

    // GET /inventarios/producto/1/stock-total
    // consultar el stock total de un producto en todas las bodegas
    @Operation(summary = "Consultar stock total de un producto", description = "Consultar stock total de un producto. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@GetMapping("/producto/{productoId}/stock-total")
    public ResponseEntity<Long> stockTotalDeProducto(
            @PathVariable Long productoId
    ) {
        return ResponseEntity.ok(
                inventarioService.stockTotalDeProducto(productoId)
        );
    }
}
