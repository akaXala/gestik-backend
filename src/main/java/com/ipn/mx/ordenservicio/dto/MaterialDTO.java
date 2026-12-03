package com.ipn.mx.ordenservicio.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Material de una orden")
public record MaterialDTO(

        @Schema(description = "Identificador", example = "1")
        Integer idMaterial,

        @Schema(description = "Producto del catálogo, si lo hay", example = "8")
        Integer idProducto,

        @Schema(description = "Descripción", example = "Cable HDMI 3 m")
        String descripcion,

        @Schema(description = "Piezas", example = "2")
        Integer cantidad,

        @Schema(description = "Precio por pieza", example = "120.00")
        BigDecimal precioUnitario,

        @Schema(description = "Total de la fila (BD)", example = "240.00")
        BigDecimal total) {
}
