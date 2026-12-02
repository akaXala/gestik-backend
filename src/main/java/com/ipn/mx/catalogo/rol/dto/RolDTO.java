package com.ipn.mx.catalogo.rol.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Rol")
public record RolDTO(
        @Schema(description = "Identificador", example = "1")
        Integer idRol,
        @Schema(description = "Nombre de el rol", example = "Supervisor")
        String nombreRol) {
}
