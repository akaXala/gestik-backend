package com.ipn.mx.utilerias.exception;

import com.ipn.mx.utilerias.dto.ErrorResponse;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Traduce las excepciones de toda la API a un {@link ErrorResponse} uniforme.
 * Los controllers no capturan excepciones: todo llega aquí.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 401 y 403 nacen en los filtros de seguridad, que delegan aquí
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleNoAutenticado(AuthenticationException ex, HttpServletRequest request) {
        log.warn("Autenticación rechazada en {}", request.getRequestURI());
        return respuesta(HttpStatus.UNAUTHORIZED, null, "Credenciales ausentes o inválidas", List.of(), request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleSinPermiso(AccessDeniedException ex, HttpServletRequest request) {
        log.warn("Acceso denegado en {} {}", request.getMethod(), request.getRequestURI());
        return respuesta(HttpStatus.FORBIDDEN, null, "Tu rol no tiene permiso para esta operación", List.of(), request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidacion(MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<String> errores = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> "El campo " + e.getField() + " " + e.getDefaultMessage())
                .toList();
        log.warn("Validación fallida en {}: {}", request.getRequestURI(), errores);
        return respuesta(HttpStatus.BAD_REQUEST, null, "Datos inválidos", errores, request);
    }

    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<ErrorResponse> handleReglaNegocio(ReglaNegocioException ex, HttpServletRequest request) {
        log.warn("Regla de negocio incumplida en {}: {}", request.getRequestURI(), ex.getMessage());
        return respuesta(HttpStatus.BAD_REQUEST, null, ex.getMessage(), List.of(), request);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleJsonInvalido(HttpMessageNotReadableException ex, HttpServletRequest request) {
        log.warn("Cuerpo ilegible en {}", request.getRequestURI());
        // No se devuelve el detalle del parser para no exponer clases internas.
        return respuesta(HttpStatus.BAD_REQUEST, null,
                "El cuerpo de la petición no es un JSON válido o tiene un tipo incorrecto", List.of(), request);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTipoInvalido(MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        log.warn("Parámetro inválido '{}' en {}", ex.getName(), request.getRequestURI());
        return respuesta(HttpStatus.BAD_REQUEST, null,
                "El parámetro '" + ex.getName() + "' tiene un valor inválido", List.of(), request);
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoEncontrado(EntityNotFoundException ex, HttpServletRequest request) {
        log.warn("Recurso no encontrado en {}: {}", request.getRequestURI(), ex.getMessage());
        return respuesta(HttpStatus.NOT_FOUND, null, ex.getMessage(), List.of(), request);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleRutaInexistente(NoResourceFoundException ex, HttpServletRequest request) {
        log.warn("Ruta inexistente: {}", request.getRequestURI());
        return respuesta(HttpStatus.NOT_FOUND, null,
                "La ruta " + request.getRequestURI() + " no existe", List.of(), request);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMetodoNoPermitido(HttpRequestMethodNotSupportedException ex, HttpServletRequest request) {
        log.warn("Método {} no permitido en {}", ex.getMethod(), request.getRequestURI());
        return respuesta(HttpStatus.METHOD_NOT_ALLOWED, null,
                "El método " + ex.getMethod() + " no está permitido en esta ruta", List.of(), request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleIntegridad(DataIntegrityViolationException ex, HttpServletRequest request) {
        log.warn("Violación de integridad en {}: {}", request.getRequestURI(), causaEspecifica(ex));
        return respuesta(HttpStatus.CONFLICT, causaEspecifica(ex),
                "La operación viola una restricción de la base de datos", List.of(), request);
    }

    @ExceptionHandler(ConflictoException.class)
    public ResponseEntity<ErrorResponse> handleConflicto(ConflictoException ex, HttpServletRequest request) {
        log.warn("Conflicto en {}: {}", request.getRequestURI(), ex.getMessage());
        return respuesta(HttpStatus.CONFLICT, null, ex.getMessage(), List.of(), request);
    }

    // MaxUploadSizeExceededException hereda de MultipartException; Spring elige el manejador más específico
    @ExceptionHandler({MissingServletRequestPartException.class, MultipartException.class,
            HttpMediaTypeNotSupportedException.class})
    public ResponseEntity<ErrorResponse> handleSubidaInvalida(Exception ex, HttpServletRequest request) {
        log.warn("Petición sin el formato esperado en {}: {}", request.getRequestURI(), ex.getClass().getSimpleName());
        return respuesta(HttpStatus.BAD_REQUEST, null,
                "La petición no tiene el formato esperado; para subir un archivo usa multipart/form-data con el campo 'archivo'",
                List.of(), request);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> handleArchivoGrande(MaxUploadSizeExceededException ex, HttpServletRequest request) {
        log.warn("Archivo demasiado grande en {}", request.getRequestURI());
        return respuesta(HttpStatus.PAYLOAD_TOO_LARGE, null,
                "El archivo excede el tamaño máximo permitido", List.of(), request);
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ErrorResponse> handleAccesoDatos(DataAccessException ex, HttpServletRequest request) {
        log.error("Error de acceso a datos en {}", request.getRequestURI(), ex);
        return respuesta(HttpStatus.INTERNAL_SERVER_ERROR, causaEspecifica(ex),
                "Error al acceder a la base de datos", List.of(), request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleInesperado(Exception ex, HttpServletRequest request) {
        log.error("Error inesperado en {}", request.getRequestURI(), ex);
        return respuesta(HttpStatus.INTERNAL_SERVER_ERROR, null,
                "Ocurrió un error inesperado", List.of(), request);
    }

    /** Arma la respuesta; si {@code error} es nulo usa la frase estándar del código HTTP. */
    private ResponseEntity<ErrorResponse> respuesta(HttpStatus estatus, String error, String mensaje,
                                                    List<String> errores, HttpServletRequest request) {
        ErrorResponse cuerpo = new ErrorResponse(LocalDateTime.now(), estatus.value(),
                error != null ? error : estatus.getReasonPhrase(), mensaje, errores, request.getRequestURI());
        return ResponseEntity.status(estatus).body(cuerpo);
    }

    /**
     * Devuelve solo la primera línea del mensaje de la causa más específica. El driver de PostgreSQL
     * agrega líneas «DETALLE» con la fila completa (valores, hashes) que no deben llegar al cliente.
     */
    private String causaEspecifica(DataAccessException ex) {
        String mensaje = ex.getMostSpecificCause().getMessage();
        if (mensaje == null || mensaje.isBlank()) {
            return "Error de base de datos";
        }
        return mensaje.lines().findFirst().orElse("Error de base de datos").trim();
    }
}
