package com.ipn.mx.catalogo.estatuspago.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Estatus de pago")
public record EstatusPagoDTO(
        @Schema(description = "Identificador", example = "1")
        Integer idEstatusPago,
        @Schema(description = "Nombre de el estatus de pago", example = "Reembolsado")
        String nombre) {
}
