
package com.k4.drogueria.service;

import com.k4.drogueria.exception.ConflictoException;
import com.k4.drogueria.exception.RecursoNoEncontradoException;
import com.k4.drogueria.dto.request.BodegaRequest;
import com.k4.drogueria.dto.response.BodegaResponse;
import com.k4.drogueria.mapper.BodegaMapper;
import com.k4.drogueria.model.Bodega;
import com.k4.drogueria.model.Ciudad;
import com.k4.drogueria.model.Usuario;
import com.k4.drogueria.repository.BodegaRepository;
import com.k4.drogueria.repository.CiudadRepository;
import com.k4.drogueria.repository.UsuarioRepository;
import com.k4.drogueria.repository.InventarioRepository;
import com.k4.drogueria.repository.MovimientoRepository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// contiene la logica de negocio de las bodegas
@Service
public class BodegaService {

    private final BodegaRepository bodegaRepository;
    private final CiudadRepository ciudadRepository;
    private final UsuarioRepository usuarioRepository;
    private final InventarioRepository inventarioRepository;
    private final MovimientoRepository movimientoRepository;
    private final BodegaMapper bodegaMapper;

    public BodegaService(
            BodegaRepository bodegaRepository,
            CiudadRepository ciudadRepository,
            UsuarioRepository usuarioRepository,
            InventarioRepository inventarioRepository,
            MovimientoRepository movimientoRepository,
            BodegaMapper bodegaMapper
    ) {
        this.bodegaRepository = bodegaRepository;
        this.ciudadRepository = ciudadRepository;
        this.usuarioRepository = usuarioRepository;
        this.inventarioRepository = inventarioRepository;
        this.movimientoRepository = movimientoRepository;
        this.bodegaMapper = bodegaMapper;
    }

    // registrar una bodega
    @Transactional
    public BodegaResponse registrar(BodegaRequest request) {

        if (bodegaRepository.existsByNombre(request.nombre().strip())) {
            throw new ConflictoException(
                    "Ya existe una bodega con ese nombre"
            );
        }

        Ciudad ciudad = buscarCiudad(request.ciudadId());
        Usuario encargado = buscarEncargado(request.encargadoId());

        Bodega bodega = bodegaMapper.toEntity(
                request,
                ciudad,
                encargado
        );

        Bodega bodegaGuardada = bodegaRepository.save(bodega);

        return bodegaMapper.toResponse(bodegaGuardada);
    }

    // consultar todas las bodegas
    @Transactional(readOnly = true)
    public List<BodegaResponse> listarTodas() {

        List<Bodega> bodegas = bodegaRepository.findAllByOrderByNombreAsc();

        return bodegaMapper.toResponseList(bodegas);
    }

    // consultar una bodega por su id
    @Transactional(readOnly = true)
    public BodegaResponse buscarPorId(Long id) {

        Bodega bodega = obtenerBodega(id);

        return bodegaMapper.toResponse(bodega);
    }

    // buscar bodegas por ciudad
    @Transactional(readOnly = true)
    public List<BodegaResponse> buscarPorCiudad(Long ciudadId) {

        List<Bodega> bodegas = bodegaRepository.findByCiudadId(ciudadId);

        return bodegaMapper.toResponseList(bodegas);
    }

    // buscar bodegas por encargado
    @Transactional(readOnly = true)
    public List<BodegaResponse> buscarPorEncargado(Long encargadoId) {

        List<Bodega> bodegas = bodegaRepository.findByEncargadoId(encargadoId);

        return bodegaMapper.toResponseList(bodegas);
    }

    // consultar bodegas sin encargado
    @Transactional(readOnly = true)
    public List<BodegaResponse> listarSinEncargado() {

        List<Bodega> bodegas = bodegaRepository.findByEncargadoIsNull();

        return bodegaMapper.toResponseList(bodegas);
    }

    // buscar bodegas por nombre
    @Transactional(readOnly = true)
    public List<BodegaResponse> buscarPorNombre(String nombre) {

        List<Bodega> bodegas =
                bodegaRepository.findByNombreContainingIgnoreCase(nombre.strip());

        return bodegaMapper.toResponseList(bodegas);
    }

    // buscar bodegas con capacidad mayor o igual
    @Transactional(readOnly = true)
    public List<BodegaResponse> buscarPorCapacidad(BigDecimal capacidad) {

        List<Bodega> bodegas =
                bodegaRepository.findByCapacidadGreaterThanEqual(capacidad);

        return bodegaMapper.toResponseList(bodegas);
    }

    // actualizar los datos de una bodega
    @Transactional
    public BodegaResponse actualizar(Long id, BodegaRequest request) {

        Bodega bodega = obtenerBodega(id);

        String nuevoNombre = request.nombre().strip();

        if (!bodega.getNombre().equalsIgnoreCase(nuevoNombre)
                && bodegaRepository.existsByNombre(nuevoNombre)) {

            throw new ConflictoException(
                    "Ya existe otra bodega con ese nombre"
            );
        }

        Ciudad ciudad = buscarCiudad(request.ciudadId());
        Usuario encargado = buscarEncargado(request.encargadoId());

        bodegaMapper.updateEntity(
                bodega,
                request,
                ciudad,
                encargado
        );

        Bodega bodegaActualizada = bodegaRepository.save(bodega);

        return bodegaMapper.toResponse(bodegaActualizada);
    }

    // eliminar una bodega solo si no tiene inventario ni movimientos
    @Transactional
    public void eliminar(Long id) {

        Bodega bodega = obtenerBodega(id);

        boolean tieneInventario =
                !inventarioRepository.findByBodegaId(id).isEmpty();

        if (tieneInventario) {
            throw new ConflictoException(
                    "No se puede eliminar la bodega porque tiene registros de inventario"
            );
        }

        boolean tieneMovimientos =
                !movimientoRepository.movimientosDeBodega(id).isEmpty();

        if (tieneMovimientos) {
            throw new ConflictoException(
                    "No se puede eliminar la bodega porque tiene movimientos asociados"
            );
        }

        bodegaRepository.delete(bodega);
    }

    // buscar una bodega y validar que exista
    private Bodega obtenerBodega(Long id) {

        return bodegaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe una bodega con el ID: " + id
                ));
    }

    // buscar una ciudad y validar que exista
    private Ciudad buscarCiudad(Long ciudadId) {

        return ciudadRepository.findById(ciudadId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe una ciudad con el ID: " + ciudadId
                ));
    }

    // buscar un encargado si fue asignado
    private Usuario buscarEncargado(Long encargadoId) {

        if (encargadoId == null) {
            return null;
        }

        return usuarioRepository.findById(encargadoId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe un usuario con el ID: " + encargadoId
                ));
    }
}
