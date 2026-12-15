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

// Recibe las peticiones de inventario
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

    @Operation(
            summary = "Inventario de una bodega",
            description = "Muestra todos los productos de la bodega y cuanto hay de cada uno."
    )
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
    @Operation(
            summary = "Un producto en todas las bodegas",
            description = "Muestra cuanto hay de un producto en cada bodega."
    )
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
    @Operation(
            summary = "Stock de un producto en una bodega",
            description = "Muestra la cantidad exacta. Si nunca ha tenido stock devuelve 0."
    )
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
    @Operation(
            summary = "Stock bajo en todas las bodegas",
            description = "Muestra los productos con pocas unidades y en que bodega estan. Si no se envia limite usa 10."
    )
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
    @Operation(
            summary = "Stock bajo de una bodega",
            description = "Muestra los productos con pocas unidades en la bodega indicada. Si no se envia limite usa 10."
    )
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
    // productos con stock bajo en al menos una bodega
    @Operation(
            summary = "Productos con stock bajo en alguna bodega",
            description = "Muestra cada producto una sola vez si tiene pocas unidades en al menos una bodega."
    )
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
    @Operation(
            summary = "Stock total de un producto",
            description = "Suma lo que hay del producto en todas las bodegas."
    )
    @GetMapping("/producto/{productoId}/stock-total")
    public ResponseEntity<Long> stockTotalDeProducto(
            @PathVariable Long productoId
    ) {
        return ResponseEntity.ok(
                inventarioService.stockTotalDeProducto(productoId)
        );
    }
}
