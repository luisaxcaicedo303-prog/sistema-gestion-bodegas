package com.k4.drogueria.service;

import com.k4.drogueria.exception.RecursoNoEncontradoException;
import com.k4.drogueria.exception.ReglaNegocioException;
import com.k4.drogueria.dto.request.CiudadRequest;
import com.k4.drogueria.dto.response.CatalogoResponse;
import com.k4.drogueria.dto.response.CiudadResponse;
import com.k4.drogueria.mapper.CatalogoMapper;
import com.k4.drogueria.mapper.CiudadMapper;
import com.k4.drogueria.model.Bodega;
import com.k4.drogueria.model.Ciudad;
import com.k4.drogueria.model.Departamento;
import com.k4.drogueria.repository.BodegaRepository;
import com.k4.drogueria.repository.CategoriaRepository;
import com.k4.drogueria.repository.CiudadRepository;
import com.k4.drogueria.repository.DepartamentoRepository;
import com.k4.drogueria.repository.RolRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

// Consultas de catalogos del sistema
@Service
public class CatalogoService {

    private final CiudadRepository ciudadRepository;
    private final CategoriaRepository categoriaRepository;
    private final DepartamentoRepository departamentoRepository;
    private final RolRepository rolRepository;
    private final BodegaRepository bodegaRepository;
    private final CiudadMapper ciudadMapper;
    private final CatalogoMapper catalogoMapper;

    public CatalogoService(
            CiudadRepository ciudadRepository,
            CategoriaRepository categoriaRepository,
            DepartamentoRepository departamentoRepository,
            RolRepository rolRepository,
            BodegaRepository bodegaRepository,
            CiudadMapper ciudadMapper,
            CatalogoMapper catalogoMapper
    ) {
        this.ciudadRepository = ciudadRepository;
        this.categoriaRepository = categoriaRepository;
        this.departamentoRepository = departamentoRepository;
        this.rolRepository = rolRepository;
        this.bodegaRepository = bodegaRepository;
        this.ciudadMapper = ciudadMapper;
        this.catalogoMapper = catalogoMapper;
    }

    // guardar una ciudad; si ya existe, devuelve la que esta guardada
    @Transactional
    public CiudadResponse guardarCiudad(CiudadRequest request) {

        String nombreCiudad = request.nombre().strip();
        String nombreDepartamento = request.departamento().strip();

        // busca el departamento; si no existe, lo crea
        Departamento departamento = departamentoRepository.findByNombre(nombreDepartamento)
                .orElseGet(() -> {
                    Departamento nuevo = new Departamento();
                    nuevo.setNombre(nombreDepartamento);
                    return departamentoRepository.save(nuevo);
                });

        // busca la ciudad; si no existe, la crea
        Ciudad ciudad = ciudadRepository
                .findByNombreAndDepartamentoId(nombreCiudad, departamento.getId())
                .orElseGet(() -> {
                    Ciudad nueva = new Ciudad();
                    nueva.setNombre(nombreCiudad);
                    nueva.setDepartamento(departamento);
                    return ciudadRepository.save(nueva);
                });

        return ciudadMapper.toResponse(ciudad);
    }

    // consultar todas las ciudades
    @Transactional(readOnly = true)
    public List<CiudadResponse> listarCiudades() {

        List<Ciudad> ciudades = ciudadRepository.findAll();

        return ciudadMapper.toResponseList(ciudades);
    }

    // consultar ciudades de un departamento
    @Transactional(readOnly = true)
    public List<CiudadResponse> listarCiudadesPorDepartamento(
            Long departamentoId
    ) {

        if (departamentoId == null || departamentoId <= 0) {
            throw new ReglaNegocioException(
                    "El identificador del departamento no es valido"
            );
        }

        List<Ciudad> ciudades =
                ciudadRepository.findByDepartamentoId(departamentoId);

        return ciudadMapper.toResponseList(ciudades);
    }

    // buscar ciudades por nombre
    @Transactional(readOnly = true)
    public List<CiudadResponse> buscarCiudades(String texto) {

        if (texto == null || texto.isBlank()) {
            throw new ReglaNegocioException(
                    "Debes ingresar un texto para buscar"
            );
        }

        List<Ciudad> ciudades =
                ciudadRepository.findByNombreContainingIgnoreCase(
                        texto.strip()
                );

        return ciudadMapper.toResponseList(ciudades);
    }

    // consultar las categorias de productos, por nombre
    @Transactional(readOnly = true)
    public List<CatalogoResponse> listarCategorias() {
        return catalogoMapper.categoriasToResponse(
                categoriaRepository.findAll(Sort.by("nombre"))
        );
    }

    // consultar los departamentos, por nombre
    @Transactional(readOnly = true)
    public List<CatalogoResponse> listarDepartamentos() {
        return catalogoMapper.departamentosToResponse(
                departamentoRepository.findAll(Sort.by("nombre"))
        );
    }

    // consultar los roles del sistema
    @Transactional(readOnly = true)
    public List<CatalogoResponse> listarRoles() {
        return catalogoMapper.rolesToResponse(
                rolRepository.findAll(Sort.by("nombre"))
        );
    }

    // consultar las bodegas de una ciudad (solo id y nombre)
    // es publico: lo usa el formulario de registro
    @Transactional(readOnly = true)
    public List<CatalogoResponse> listarBodegasPorCiudad(Long ciudadId) {

        if (ciudadId == null || ciudadId <= 0) {
            throw new ReglaNegocioException(
                    "El identificador de la ciudad no es valido"
            );
        }

        if (!ciudadRepository.existsById(ciudadId)) {
            throw new RecursoNoEncontradoException(
                    "No existe una ciudad con el ID: " + ciudadId
            );
        }

        List<Bodega> bodegas = bodegaRepository.findByCiudadId(ciudadId).stream()
                .sorted(Comparator.comparing(Bodega::getNombre))
                .toList();

        return catalogoMapper.bodegasToResponse(bodegas);
    }
}
