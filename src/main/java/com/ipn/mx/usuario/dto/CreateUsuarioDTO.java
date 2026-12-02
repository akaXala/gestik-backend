package com.ipn.mx.usuario.dto;

import com.ipn.mx.utilerias.TextoUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para crear un usuario")
public record CreateUsuarioDTO(

        @Schema(description = "De 3 a 50 caracteres: letras sin acento, números, punto, guion y guion bajo; no se repite",
                example = "cgarcia")
        @NotNull(message = "es obligatorio")
        @Pattern(regexp = "^[A-Za-z0-9._-]{3,50}$",
                message = "debe tener de 3 a 50 letras sin acento, números, puntos o guiones")
        String nombreUsuario,

        @Schema(description = "Contraseña: mínimo 8 caracteres y máximo 72 bytes", example = "ClaveSegura2026",
                accessMode = Schema.AccessMode.WRITE_ONLY)
        @NotBlank(message = "no puede estar vacío")
        @Size(min = 8, max = 72, message = "debe tener entre 8 y 72 caracteres")
        String password,

        @Schema(description = "Identificador de un rol activo", example = "3")
        @NotNull(message = "es obligatorio")
        Integer idRol) {

    // La contraseña no se recorta (RN-07-01)
    public CreateUsuarioDTO {
        nombreUsuario = TextoUtil.limpiar(nombreUsuario);
    }
}
