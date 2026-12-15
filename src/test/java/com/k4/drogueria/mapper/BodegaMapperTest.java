package com.k4.drogueria.mapper;

import com.k4.drogueria.dto.request.BodegaRequest;
import com.k4.drogueria.model.Bodega;
import com.k4.drogueria.model.Ciudad;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

// pruebas del mapper de bodegas: no necesitan base de datos
class BodegaMapperTest {

    private final BodegaMapper mapper = new BodegaMapper();

    @Test
    void toEntityQuitaLosEspaciosDelNombreYLaDireccion() {
        BodegaRequest request = new BodegaRequest(
                "  Bodega Norte  ", "  Calle 1 # 2-3  ", 1L, new BigDecimal("5000"), null);
        Ciudad ciudad = new Ciudad();

        Bodega bodega = mapper.toEntity(request, ciudad, null);

        assertEquals("Bodega Norte", bodega.getNombre());
        assertEquals("Calle 1 # 2-3", bodega.getDireccion());
        assertSame(ciudad, bodega.getCiudad());
    }

    @Test
    void toEntitySinEncargadoDejaElEncargadoVacio() {
        BodegaRequest request = new BodegaRequest(
                "Bodega Sur", "Calle 4 # 5-6", 1L, new BigDecimal("3000"), null);

        Bodega bodega = mapper.toEntity(request, new Ciudad(), null);

        assertNull(bodega.getEncargado());
    }

    @Test
    void toEntitySinCiudadFalla() {
        BodegaRequest request = new BodegaRequest(
                "Bodega Sur", "Calle 4 # 5-6", 1L, new BigDecimal("3000"), null);

        assertThrows(NullPointerException.class,
                () -> mapper.toEntity(request, null, null));
    }
}
