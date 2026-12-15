package com.k4.drogueria.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import com.k4.drogueria.dto.response.ProductoMovidoResponse;
import com.k4.drogueria.dto.response.ResumenGeneralResponse;
import com.k4.drogueria.dto.response.StockBodegaResponse;
import com.k4.drogueria.service.ReporteService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// Recibe las peticiones de los reportes
@PreAuthorize("hasAnyRole('ADMIN','ENCARGADO_BODEGA','AUDITOR')")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Reportes", description = "Resumen general y reportes")
@RestController
@RequestMapping("/reportes")
public class ReporteController {

    private final ReporteService reporteService;

    public ReporteController(ReporteService reporteService) {
        this.reporteService = reporteService;
    }

    // GET /reportes/stock-por-bodega
    // consultar el stock total de todas las bodegas
    @Operation(
            summary = "Stock total por bodega",
            description = "Muestra cuantas unidades hay en cada bodega. No lo puede usar el empleado."
    )
    @GetMapping("/stock-por-bodega")
    public ResponseEntity<List<StockBodegaResponse>> obtenerStockPorBodega() {

        return ResponseEntity.ok(
                reporteService.obtenerStockPorBodega()
        );
    }

    // GET /reportes/productos-mas-movidos
    // consultar los productos con mayor movimiento
    // GET /reportes/productos-mas-movidos?cantidad=10
    @Operation(
            summary = "Productos mas movidos",
            description = "Muestra los productos con mas unidades movidas. Si no se envia cantidad muestra 5."
    )
    @GetMapping("/productos-mas-movidos")
    public ResponseEntity<List<ProductoMovidoResponse>> obtenerProductosMasMovidos(
            @RequestParam(defaultValue = "5") int cantidad
    ) {

        return ResponseEntity.ok(
                reporteService.obtenerProductosMasMovidos(cantidad)
        );
    }

    // GET /reportes/resumen-general
    // consultar el resumen general del sistema
    @Operation(
            summary = "Resumen general",
            description = "Junta en un solo JSON el stock por bodega y los productos mas movidos."
    )
    @GetMapping("/resumen-general")
    public ResponseEntity<ResumenGeneralResponse> obtenerResumenGeneral() {

        return ResponseEntity.ok(
                reporteService.obtenerResumenGeneral()
        );
    }

    // GET /reportes/movimientos-por-tipo
    // cuantos movimientos hay de cada tipo
    @Operation(
            summary = "Cantidad de movimientos por tipo",
            description = "Cuenta cuantas entradas, salidas y transferencias hay."
    )
    @GetMapping("/movimientos-por-tipo")
    public ResponseEntity<Map<String, Long>> contarMovimientosPorTipo() {
        return ResponseEntity.ok(
                reporteService.contarMovimientosPorTipo()
        );
    }
}
