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

// recibe las peticiones HTTP de los reportes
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
    @Operation(summary = "Obtener stock total por bodega", description = "Obtener stock total por bodega. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@GetMapping("/stock-por-bodega")
    public ResponseEntity<List<StockBodegaResponse>> obtenerStockPorBodega() {

        return ResponseEntity.ok(
                reporteService.obtenerStockPorBodega()
        );
    }

    // GET /reportes/productos-mas-movidos
    // consultar los productos con mayor movimiento
    // GET /reportes/productos-mas-movidos?cantidad=10
    @Operation(summary = "Obtener productos mas movidos", description = "Obtener productos mas movidos. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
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
    @Operation(summary = "Obtener resumen general", description = "Obtener resumen general. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@GetMapping("/resumen-general")
    public ResponseEntity<ResumenGeneralResponse> obtenerResumenGeneral() {

        return ResponseEntity.ok(
                reporteService.obtenerResumenGeneral()
        );
    }

    // GET /reportes/movimientos-por-tipo
    // cuantos movimientos hay de cada tipo
    @Operation(summary = "Obtener movimientos agrupados por tipo", description = "Obtener movimientos agrupados por tipo. Consulte los parametros y el esquema de solicitud para conocer los datos requeridos; la respuesta contiene el resultado de la operacion sobre los recursos de LogiTrack.")
@GetMapping("/movimientos-por-tipo")
    public ResponseEntity<Map<String, Long>> contarMovimientosPorTipo() {
        return ResponseEntity.ok(
                reporteService.contarMovimientosPorTipo()
        );
    }
}
