package com.ipn.mx.entrega.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Fila del detalle de una entrega")
public record DetalleDTO(
        @Schema(description = "Identificador", example = "1")
        Integer idDetalle,

        @Schema(description = "Producto del catálogo, si lo hay", example = "1")
        Integer idProducto,

        @Schema(description = "Descripción", example = "NB-X200")
        String descripcion,

        @Schema(description = "Piezas", example = "1")
        Integer cantidad,

        @Schema(description = "Precio por pieza", example = "199.99")
        BigDecimal precioUnitario,

        @Schema(description = "Cantidad por precio (BD)", example = "199.99")
        BigDecimal importe) {
}
