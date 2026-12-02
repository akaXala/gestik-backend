package com.ipn.mx.catalogo.metodopago.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Método de pago")
public record MetodoPagoDTO(
        @Schema(description = "Identificador", example = "1")
        Integer idMetodo,
        @Schema(description = "Tipo de pago", example = "Tarjeta de regalo")
        String tipo) {
}
