package com.ipn.mx.usuario.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Si un nombre de usuario se puede usar en un alta")
public record DisponibilidadDTO(

        @Schema(description = "false si ya lo usa un usuario, activo o dado de baja", example = "true")
        boolean disponible) {
}
