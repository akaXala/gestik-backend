package com.ipn.mx.catalogo.sucursal.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Sucursal")
public record SucursalDTO(
        @Schema(description = "Identificador", example = "1")
        Integer idSucursal,
        @Schema(description = "Nombre de la sucursal", example = "Sucursal Texcoco")
        String nombre,
        @Schema(description = "Prefijo del folio (dos letras mayúsculas)", example = "TX")
        String prefijoFolio,
        @Schema(description = "Último número de folio asignado (lo maneja la BD)", example = "4")
        Integer folioUltimo) {
}
