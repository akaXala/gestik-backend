package com.ipn.mx.ordenservicio.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Soporte de una orden")
public record SoporteDTO(

        @Schema(description = "Identificador", example = "1")
        Integer idSoporte,

        @Schema(description = "Tipo de soporte", example = "Fijo")
        String descripcion,

        @Schema(description = "Piezas", example = "1")
        Integer cantidad,

        @Schema(description = "Precio por pieza", example = "99.99")
        BigDecimal precioUnitario,

        @Schema(description = "Total de la fila (BD)", example = "99.99")
        BigDecimal total) {
}
