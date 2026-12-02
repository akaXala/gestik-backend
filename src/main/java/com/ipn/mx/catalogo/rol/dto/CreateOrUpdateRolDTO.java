package com.ipn.mx.catalogo.rol.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para crear o actualizar el rol")
public record CreateOrUpdateRolDTO(

        @Schema(description = "Nombre de el rol", example = "Supervisor")
        @NotBlank(message = "no puede estar vacío")
        @Size(max = 50, message = "no puede tener más de 50 caracteres")
        String nombreRol) {
}
