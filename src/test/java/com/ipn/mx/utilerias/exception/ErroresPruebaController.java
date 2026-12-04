package com.ipn.mx.utilerias.exception;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.QueryTimeoutException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

/** Controller solo de pruebas: lanza cada excepción para comprobar el GlobalExceptionHandler. */
@RestController
public class ErroresPruebaController {

    record SolicitudPrueba(@NotBlank(message = "no puede estar vacío") String nombre) {
    }

    @PostMapping("/prueba/validar")
    String validar(@Valid @RequestBody SolicitudPrueba solicitud) {
        return solicitud.nombre();
    }

    @GetMapping("/prueba/regla")
    String regla() {
        throw new ReglaNegocioException("La dirección no pertenece al cliente");
    }

    @GetMapping("/prueba/no-encontrado")
    String noEncontrado() {
        throw new EntityNotFoundException("El cliente 5 no existe");
    }

    @GetMapping("/prueba/integridad")
    String integridad() {
        // El driver real agrega líneas DETALLE con la fila completa: no deben llegar al cliente.
        throw new DataIntegrityViolationException("no se pudo ejecutar la sentencia",
                new RuntimeException("duplicate key value violates unique constraint \"cliente_pkey\"\n"
                        + "DETALLE: Key (nombre)=(valor-secreto) already exists."));
    }

    @GetMapping("/prueba/datos")
    String datos() {
        throw new QueryTimeoutException("tiempo de consulta agotado");
    }

    @GetMapping("/prueba/archivo-grande")
    String archivoGrande() {
        throw new MaxUploadSizeExceededException(5_242_880L);
    }

    @GetMapping("/prueba/inesperado")
    String inesperado() {
        throw new IllegalStateException("detalle interno que no debe salir");
    }

    @GetMapping("/prueba/tipo/{id}")
    String tipo(@PathVariable Integer id) {
        return "id=" + id;
    }
}
