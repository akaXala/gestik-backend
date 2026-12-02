package com.ipn.mx.utilerias.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Cuerpo de todas las respuestas de error de la API. {@code errores} nunca es nulo.
 * Los ejemplos de Swagger los pone {@code EjemplosErrorCustomizer}, según el código de cada respuesta.
 */
@Schema(description = "Respuesta de error uniforme de la API")
public record ErrorResponse(
        @Schema(description = "Momento en que ocurrió el error")
        LocalDateTime fecha,
        @Schema(description = "Código HTTP")
        int estatus,
        @Schema(description = "Tipo de error")
        String error,
        @Schema(description = "Descripción del error")
        String mensaje,
        @Schema(description = "Detalle por campo cuando falla la validación")
        List<String> errores,
        @Schema(description = "Ruta que se invocó")
        String ruta) {
}
