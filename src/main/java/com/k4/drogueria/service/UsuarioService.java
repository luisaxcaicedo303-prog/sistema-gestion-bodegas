package com.k4.drogueria.service;

import com.k4.drogueria.exception.ConflictoException;
import com.k4.drogueria.exception.RecursoNoEncontradoException;
import com.k4.drogueria.exception.ReglaNegocioException;
import com.k4.drogueria.dto.request.AsignarRolRequest;
import com.k4.drogueria.dto.request.CambiarEstadoUsuarioRequest;
import com.k4.drogueria.dto.request.RegisterRequest;
import com.k4.drogueria.dto.response.UsuarioResponse;
import com.k4.drogueria.mapper.UsuarioMapper;
import com.k4.drogueria.model.Bodega;
import com.k4.drogueria.model.Rol;
import com.k4.drogueria.model.SolicitudAcceso;
import com.k4.drogueria.model.Usuario;
import com.k4.drogueria.model.UsuarioBodegaRol;
import com.k4.drogueria.model.enums.EstadoSolicitud;
import com.k4.drogueria.model.enums.EstadoUsuario;
import com.k4.drogueria.repository.BodegaRepository;
import com.k4.drogueria.repository.RolRepository;
import com.k4.drogueria.repository.SolicitudAccesoRepository;
import com.k4.drogueria.repository.UsuarioBodegaRolRepository;
import com.k4.drogueria.repository.UsuarioRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// contiene la logica de negocio de los usuarios
@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final BodegaRepository bodegaRepository;
    private final SolicitudAccesoRepository solicitudAccesoRepository;
    private final RolRepository rolRepository;
    private final UsuarioBodegaRolRepository usuarioBodegaRolRepository;
    private final UsuarioMapper usuarioMapper;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            BodegaRepository bodegaRepository,
            SolicitudAccesoRepository solicitudAccesoRepository,
            RolRepository rolRepository,
            UsuarioBodegaRolRepository usuarioBodegaRolRepository,
            UsuarioMapper usuarioMapper,
            PasswordEncoder passwordEncoder
    ) {
        this.usuarioRepository = usuarioRepository;
        this.bodegaRepository = bodegaRepository;
        this.solicitudAccesoRepository = solicitudAccesoRepository;
        this.rolRepository = rolRepository;
        this.usuarioBodegaRolRepository = usuarioBodegaRolRepository;
        this.usuarioMapper = usuarioMapper;
        this.passwordEncoder = passwordEncoder;
    }

    // registra un usuario nuevo y crea su solicitud de acceso
    @Transactional
    public UsuarioResponse registrar(RegisterRequest request) {

        // normalizar el correo antes de comprobar si existe
        String correo = request.correo().strip().toLowerCase();

        if (usuarioRepository.existsByCorreo(correo)) {
            throw new ConflictoException(
                    "Ya existe un usuario registrado con ese correo"
            );
        }

        // buscar la bodega seleccionada
        Bodega bodega = bodegaRepository.findById(request.bodegaId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe la bodega seleccionada"
                ));

        // convertir los datos del request en una entidad
        Usuario usuario = usuarioMapper.toEntity(request);

        // cifrar la contrasena antes de guardar
        usuario.setContrasena(
                passwordEncoder.encode(request.contrasena())
        );

        // guardar el usuario
        Usuario usuarioGuardado = usuarioRepository.save(usuario);

        // crear la solicitud de acceso
        SolicitudAcceso solicitud = new SolicitudAcceso();
        solicitud.setUsuario(usuarioGuardado);
        solicitud.setBodega(bodega);
        solicitud.setEstado(EstadoSolicitud.PENDIENTE);

        // guardar la solicitud
        solicitudAccesoRepository.save(solicitud);

        // devolver la respuesta sin incluir la contrasena
        return usuarioMapper.toResponse(usuarioGuardado, List.of());
    }

    // consultar usuarios: todos o los de un estado, los mas antiguos primero
    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar(EstadoUsuario estado) {

        List<Usuario> usuarios = estado == null
                ? usuarioRepository.findAll(Sort.by("fechaRegistro"))
                : usuarioRepository.findByEstadoOrderByFechaRegistroAsc(estado);

        return usuarios.stream().map(this::aRespuesta).toList();
    }

    // consultar un usuario con sus roles
    @Transactional(readOnly = true)
    public UsuarioResponse buscarPorId(Long id) {
        return aRespuesta(obtenerUsuario(id));
    }

    // activar, inactivar o rechazar a un usuario
    @Transactional
    public UsuarioResponse cambiarEstado(
            Long id,
            CambiarEstadoUsuarioRequest request,
            Long administradorId
    ) {

        Usuario usuario = obtenerUsuario(id);

        if (usuario.getId().equals(administradorId)) {
            throw new ReglaNegocioException(
                    "No puedes cambiar tu propio estado"
            );
        }

        // pendiente solo es el estado de quien se acaba de registrar
        if (request.estado() == EstadoUsuario.PENDIENTE) {
            throw new ReglaNegocioException(
                    "Un usuario no puede volver al estado PENDIENTE"
            );
        }

        usuario.setEstado(request.estado());

        return aRespuesta(usuarioRepository.save(usuario));
    }

    // dar un rol a un usuario: en una bodega, o admin global si va sin bodega
    @Transactional
    public UsuarioResponse asignarRol(Long id, AsignarRolRequest request) {

        Usuario usuario = obtenerUsuario(id);

        Rol rol = rolRepository.findById(request.rolId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe un rol con el ID: " + request.rolId()
                ));

        Bodega bodega = null;
        boolean yaTieneRol;

        if (request.bodegaId() == null) {
            // sin bodega solo puede ser el administrador global
            if (!"ADMIN".equals(rol.getNombre())) {
                throw new ReglaNegocioException(
                        "El rol " + rol.getNombre() + " necesita una bodega"
                );
            }
            yaTieneRol = usuarioBodegaRolRepository
                    .existsByUsuarioIdAndRolNombreAndBodegaIsNull(id, rol.getNombre());
        } else {
            bodega = bodegaRepository.findById(request.bodegaId())
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "No existe una bodega con el ID: " + request.bodegaId()
                    ));
            yaTieneRol = usuarioBodegaRolRepository
                    .existsByUsuarioIdAndRolNombreAndBodegaId(id, rol.getNombre(), bodega.getId());
        }

        if (yaTieneRol) {
            throw new ConflictoException(
                    "El usuario ya tiene ese rol en esa bodega"
            );
        }

        UsuarioBodegaRol asignacion = new UsuarioBodegaRol();
        asignacion.setUsuario(usuario);
        asignacion.setRol(rol);
        asignacion.setBodega(bodega);
        usuarioBodegaRolRepository.save(asignacion);

        return aRespuesta(usuario);
    }

    // ---------- apoyo ----------

    // buscar un usuario y validar que exista
    private Usuario obtenerUsuario(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe un usuario con el ID: " + id
                ));
    }

    // usuario + sus roles -> response
    private UsuarioResponse aRespuesta(Usuario usuario) {
        return usuarioMapper.toResponse(
                usuario,
                usuarioBodegaRolRepository.findByUsuarioId(usuario.getId())
        );
    }
}
