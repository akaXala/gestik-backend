package com.ipn.mx.utilerias.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Respuesta común de las operaciones de creación y actualización: un mensaje y los datos resultantes.
 *
 * @param <T> tipo de los datos devueltos (normalmente un DTO de salida)
 */
@Schema(description = "Respuesta de una operación exitosa de creación o actualización")
public record MensajeResponse<T>(
        @Schema(description = "Mensaje descriptivo del resultado", example = "Cliente creado correctamente")
        String mensaje,
        @Schema(description = "Recurso creado o actualizado")
        T datos) {
}
