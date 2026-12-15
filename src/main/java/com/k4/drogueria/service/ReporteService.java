
package com.k4.drogueria.service;

import com.k4.drogueria.exception.ReglaNegocioException;
import com.k4.drogueria.dto.response.ProductoMovidoResponse;
import com.k4.drogueria.dto.response.ResumenGeneralResponse;
import com.k4.drogueria.dto.response.StockBodegaResponse;
import com.k4.drogueria.model.enums.TipoMovimiento;
import com.k4.drogueria.repository.InventarioRepository;
import com.k4.drogueria.repository.MovimientoRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// contiene la logica de generacion de reportes
@Service
public class ReporteService {

    private final InventarioRepository inventarioRepository;
    private final MovimientoRepository movimientoRepository;

    public ReporteService(
            InventarioRepository inventarioRepository,
            MovimientoRepository movimientoRepository
    ) {
        this.inventarioRepository = inventarioRepository;
        this.movimientoRepository = movimientoRepository;
    }

    // consultar el stock total de todas las bodegas
    @Transactional(readOnly = true)
    public List<StockBodegaResponse> obtenerStockPorBodega() {

        return inventarioRepository.stockTotalPorBodega();
    }

    // consultar los productos con mayor movimiento
    @Transactional(readOnly = true)
    public List<ProductoMovidoResponse> obtenerProductosMasMovidos(
            int cantidad
    ) {
        if (cantidad <= 0) {
            throw new ReglaNegocioException(
                    "La cantidad debe ser mayor que cero"
            );
        }

        return movimientoRepository.productosMasMovidos(
                PageRequest.of(0, cantidad)
        );
    }

    // generar el resumen general del sistema
    @Transactional(readOnly = true)
    public ResumenGeneralResponse obtenerResumenGeneral() {

        List<StockBodegaResponse> stockPorBodega =
                inventarioRepository.stockTotalPorBodega();

        List<ProductoMovidoResponse> productosMasMovidos =
                movimientoRepository.productosMasMovidos(
                        PageRequest.of(0, 5)
                );

        return new ResumenGeneralResponse(
                stockPorBodega,
                productosMasMovidos
        );
    }

    // cuantos movimientos hay de cada tipo
    @Transactional(readOnly = true)
    public Map<String, Long> contarMovimientosPorTipo() {

        Map<String, Long> conteo = new LinkedHashMap<>();

        for (TipoMovimiento tipo : TipoMovimiento.values()) {
            conteo.put(tipo.name(), movimientoRepository.countByTipo(tipo));
        }

        return conteo;
    }
}
