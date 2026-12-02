package com.ipn.mx.producto.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Producto del catálogo con su categoría")
public record ProductoDTO(
        @Schema(description = "Identificador", example = "1")
        Integer idProducto,
        @Schema(description = "Nombre o modelo del producto", example = "NB-X200")
        String nombre,
        @Schema(description = "Precio unitario en pesos, siempre con 2 decimales", example = "199.99")
        BigDecimal precio,
        @Schema(description = "Identificador de la categoría", example = "2")
        Integer idCategoria,
        @Schema(description = "Nombre de la categoría", example = "Soportes Movibles")
        String nombreCategoria) {
}
