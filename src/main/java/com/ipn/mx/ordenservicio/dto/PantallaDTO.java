package com.ipn.mx.ordenservicio.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Fila de pantallas de una orden")
public record PantallaDTO(

        @Schema(description = "Identificador", example = "1")
        Integer idPantalla,

        @Schema(description = "Tamaño", example = "49-55")
        String tamanoPantallas,

        @Schema(description = "Muro firme", example = "600.00")
        BigDecimal muroFirme,

        @Schema(description = "Plafón falso", example = "0.00")
        BigDecimal plafonFalso,

        @Schema(description = "Techo", example = "0.00")
        BigDecimal techo,

        @Schema(description = "Desmontaje", example = "0.00")
        BigDecimal desmontaje,

        @Schema(description = "Total de la fila (BD)", example = "600.00")
        BigDecimal total) {
}
