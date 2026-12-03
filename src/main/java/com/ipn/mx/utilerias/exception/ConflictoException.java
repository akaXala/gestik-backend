package com.ipn.mx.utilerias.exception;

/** La petición choca con algo que ya existe; se responde 409. */
public class ConflictoException extends RuntimeException {

    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}
