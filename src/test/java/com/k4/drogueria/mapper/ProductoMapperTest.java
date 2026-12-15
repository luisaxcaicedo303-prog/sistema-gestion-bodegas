package com.k4.drogueria.mapper;

import com.k4.drogueria.dto.request.ProductoRequest;
import com.k4.drogueria.model.Categoria;
import com.k4.drogueria.model.Producto;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

// pruebas del mapper de productos: no necesitan base de datos
class ProductoMapperTest {

    private final ProductoMapper mapper = new ProductoMapper();

    @Test
    void toEntityQuitaLosEspaciosYGuardaElPrecio() {
        ProductoRequest request = new ProductoRequest(
                "  Ibuprofeno 400 mg ", " MK ", 2L, " Caja x 10 tabletas ",
                new BigDecimal("6000.00"), "motivo que no se guarda aqui");
        Categoria categoria = new Categoria();

        Producto producto = mapper.toEntity(request, categoria);

        assertEquals("Ibuprofeno 400 mg", producto.getNombre());
        assertEquals("MK", producto.getMarca());
        assertEquals("Caja x 10 tabletas", producto.getPresentacion());
        assertEquals(new BigDecimal("6000.00"), producto.getPrecio());
        assertSame(categoria, producto.getCategoria());
    }

    @Test
    void toEntitySinCategoriaFalla() {
        ProductoRequest request = new ProductoRequest(
                "Gasa esteril", "Sterilux", 6L, "Paquete x 5",
                new BigDecimal("3000.00"), null);

        assertThrows(NullPointerException.class,
                () -> mapper.toEntity(request, null));
    }
}
