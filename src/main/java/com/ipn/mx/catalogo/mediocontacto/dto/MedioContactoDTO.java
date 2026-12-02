package com.ipn.mx.catalogo.mediocontacto.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Medio de contacto")
public record MedioContactoDTO(
        @Schema(description = "Identificador", example = "1")
        Integer idMedioContacto,
        @Schema(description = "Nombre de el medio de contacto", example = "Instagram")
        String nombre) {
}
