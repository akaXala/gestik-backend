package com.ipn.mx.archivo.dto;

/** Lo que el controller necesita para responder una descarga; no se serializa como JSON. */
@SuppressWarnings("java:S6218") // nunca se compara ni se registra
public record ArchivoDescargaDTO(String nombre, String tipoMime, byte[] contenido) {
}
