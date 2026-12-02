package com.ipn.mx.usuario.dto;

import com.ipn.mx.utilerias.TextoUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para actualizar un usuario")
public record UpdateUsuarioDTO(

        @Schema(description = "De 3 a 50 caracteres: letras sin acento, números, punto, guion y guion bajo; no se repite",
                example = "cgarcia")
        @NotNull(message = "es obligatorio")
        @Pattern(regexp = "^[A-Za-z0-9._-]{3,50}$",
                message = "debe tener de 3 a 50 letras sin acento, números, puntos o guiones")
        String nombreUsuario,

        @Schema(description = "Contraseña nueva (opcional): si se omite se conserva la actual",
                example = "OtraClave2026", accessMode = Schema.AccessMode.WRITE_ONLY, nullable = true)
        @Size(min = 8, max = 72, message = "debe tener entre 8 y 72 caracteres")
        @Pattern(regexp = "(?s).*\\S.*", message = "no puede ser solo espacios")
        String password,

        @Schema(description = "Identificador de un rol activo", example = "3")
        @NotNull(message = "es obligatorio")
        Integer idRol) {

    // La contraseña no se recorta (RN-07-01)
    public UpdateUsuarioDTO {
        nombreUsuario = TextoUtil.limpiar(nombreUsuario);
    }
}
