package com.ipn.mx.utilerias.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Cuerpo de todas las respuestas de error de la API. {@code errores} nunca es nulo.
 */
@Schema(description = "Respuesta de error uniforme de la API")
public record ErrorResponse(
        @Schema(description = "Momento en que ocurrió el error", example = "2026-12-02T10:15:30")
        LocalDateTime fecha,
        @Schema(description = "Código HTTP", example = "404")
        int estatus,
        @Schema(description = "Tipo de error", example = "Not Found")
        String error,
        @Schema(description = "Descripción del error", example = "El cliente 5 no existe")
        String mensaje,
        @Schema(description = "Detalle por campo cuando falla la validación",
                example = "[\"El campo telefono debe tener 10 dígitos\"]")
        List<String> errores,
        @Schema(description = "Ruta que se invocó", example = "/api/v1/gestik/clientes/5")
        String ruta) {
}
