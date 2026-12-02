package com.ipn.mx.utilerias.exception;

/**
 * Se lanza desde los servicios cuando una regla de negocio no se cumple. Se traduce a HTTP 400.
 */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
