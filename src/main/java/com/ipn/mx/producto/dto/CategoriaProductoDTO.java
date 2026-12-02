package com.ipn.mx.producto.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Categoría")
public record CategoriaProductoDTO(
        @Schema(description = "Identificador", example = "1")
        Integer idCategoria,
        @Schema(description = "Nombre de la categoría", example = "Soportes Especiales")
        String nombre) {
}
