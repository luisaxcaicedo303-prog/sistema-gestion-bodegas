package com.k4.drogueria.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

// atrapa los errores de todos los controllers y los convierte en JSON
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    //errores propios

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ErrorResponse> noEncontrado(RecursoNoEncontradoException ex, HttpServletRequest request) {
        return responder(404, ex.getMessage(), request, List.of());
    }

    @ExceptionHandler(ConflictoException.class)
    public ResponseEntity<ErrorResponse> conflicto(ConflictoException ex, HttpServletRequest request) {
        return responder(409, ex.getMessage(), request, List.of());
    }

    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<ErrorResponse> reglaNegocio(ReglaNegocioException ex, HttpServletRequest request) {
        return responder(400, ex.getMessage(), request, List.of());
    }

    // ---------- los services de hoy lanzan IllegalArgumentException ----------
    // se clasifica por el inicio del mensaje

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> argumentoInvalido(IllegalArgumentException ex, HttpServletRequest request) {
        return responder(estadoSegunMensaje(ex.getMessage()), ex.getMessage(), request, List.of());
    }

    // ---------- validaciones de los DTO (@NotBlank, @Size, @Min...) ----------

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> validacion(MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<String> detalles = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .toList();
        return responder(400, "Hay datos inválidos en la petición", request, detalles);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> jsonInvalido(HttpMessageNotReadableException ex, HttpServletRequest request) {
        return responder(400,
                "El cuerpo de la petición no es un JSON válido o tiene un valor incorrecto (revisa tipos, fechas y enums)",
                request, List.of());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> tipoIncorrecto(MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        String mensaje = "El parámetro '" + ex.getName() + "' tiene un valor no válido: " + ex.getValue();
        Class<?> tipo = ex.getRequiredType();
        if (tipo != null && tipo.isEnum()) {
            mensaje += ". Valores permitidos: " + Arrays.toString(tipo.getEnumConstants());
        }
        return responder(400, mensaje, request, List.of());
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> falta(MissingServletRequestParameterException ex, HttpServletRequest request) {
        return responder(400, "Falta el parámetro obligatorio '" + ex.getParameterName() + "'", request, List.of());
    }

    // ---------- rutas y formatos ----------

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> rutaInexistente(NoResourceFoundException ex, HttpServletRequest request) {
        return responder(404, "La ruta no existe: " + request.getRequestURI(), request, List.of());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> metodoNoPermitido(HttpRequestMethodNotSupportedException ex, HttpServletRequest request) {
        return responder(405, "El método " + ex.getMethod() + " no está permitido en esta ruta", request, List.of());
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> contenidoNoSoportado(HttpMediaTypeNotSupportedException ex, HttpServletRequest request) {
        return responder(415, "Tipo de contenido no soportado: envía application/json", request, List.of());
    }

    // ---------- base de datos ----------

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> integridad(DataIntegrityViolationException ex, HttpServletRequest request) {
        log.warn("Violacion de integridad en {}: {}", request.getRequestURI(), ex.getMostSpecificCause().getMessage());
        return responder(409,
                "No se pudo completar la operación: el registro ya existe o está relacionado con otros datos",
                request, List.of());
    }

    // ---------- seguridad ----------

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> noAutenticado(AuthenticationException ex, HttpServletRequest request) {
        return responder(401, "Debes iniciar sesión con un token válido", request, List.of());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> accesoDenegado(AccessDeniedException ex, HttpServletRequest request) {
        return responder(403, "No tienes permiso para esta operación", request, List.of());
    }

    // el login lanza ResponseStatusException (401 y 403)
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> conEstado(ResponseStatusException ex, HttpServletRequest request) {
        String mensaje = ex.getReason() != null ? ex.getReason() : "Error en la petición";
        return responder(ex.getStatusCode().value(), mensaje, request, List.of());
    }

    // ---------- cualquier otro error: 500 ----------

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> inesperado(Exception ex, HttpServletRequest request) {
        log.error("Error inesperado en {}", request.getRequestURI(), ex);
        return responder(500, "Ocurrió un error interno. Intenta de nuevo más tarde", request, List.of());
    }

    // ---------- apoyo ----------

    private ResponseEntity<ErrorResponse> responder(int estado, String mensaje,
                                                    HttpServletRequest request, List<String> detalles) {
        ErrorResponse cuerpo = new ErrorResponse(
                LocalDateTime.now(), estado, nombreDelError(estado),
                mensaje, request.getRequestURI(), detalles);
        return ResponseEntity.status(estado).body(cuerpo);
    }

    private String nombreDelError(int estado) {
        return switch (estado) {
            case 400 -> "Solicitud incorrecta";
            case 401 -> "No autenticado";
            case 403 -> "Acceso denegado";
            case 404 -> "No encontrado";
            case 405 -> "Método no permitido";
            case 409 -> "Conflicto";
            case 415 -> "Tipo de contenido no soportado";
            default -> estado >= 500 ? "Error interno" : "Error";
        };
    }

    // decide el codigo HTTP mirando como empieza el mensaje del service
    private int estadoSegunMensaje(String mensaje) {
        String m = mensaje == null ? "" : mensaje.toLowerCase();
        if (m.startsWith("no tienes permiso") || m.startsWith("solo el administrador")
                || m.contains("no se encuentra activo")) {
            return 403;
        }
        if (m.startsWith("no existe")) {
            return 404;
        }
        if (m.startsWith("ya existe") || m.contains("ya fue revisada")
                || m.contains("ya tiene") || m.startsWith("no se puede eliminar")) {
            return 409;
        }
        return 400;
    }
}