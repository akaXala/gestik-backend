package com.ipn.mx.cliente.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Dirección de un cliente")
public record DireccionDTO(

        @Schema(description = "Identificador de la dirección", example = "1")
        Integer idDireccion,

        @Schema(description = "Calle y número", example = "Av. Hidalgo 120")
        String direccion,

        @Schema(description = "Colonia", example = "Centro")
        String colonia,

        @Schema(description = "Ciudad o alcaldía", example = "Texcoco")
        String ciudad,

        @Schema(description = "Código postal de 5 dígitos", example = "56100")
        String cp,

        @Schema(description = "Referencias; puede ser nula", example = "Casa azul, portón negro", nullable = true)
        String referencias,

        @Schema(description = "Identificador del cliente dueño", example = "1")
        Integer idCliente) {
}
