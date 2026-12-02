package com.ipn.mx.usuario.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Usuario; nunca incluye la contraseña ni su hash")
public record UsuarioDTO(

        @Schema(description = "Identificador del usuario", example = "1")
        Integer idUsuario,

        @Schema(description = "Nombre de usuario", example = "jperezp")
        String nombreUsuario,

        @Schema(description = "Identificador del rol", example = "2")
        Integer idRol,

        @Schema(description = "Nombre del rol", example = "Técnico")
        String nombreRol) {
}
