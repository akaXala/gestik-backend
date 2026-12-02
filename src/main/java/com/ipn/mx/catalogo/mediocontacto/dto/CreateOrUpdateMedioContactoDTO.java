package com.ipn.mx.catalogo.mediocontacto.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para crear o actualizar el medio de contacto")
public record CreateOrUpdateMedioContactoDTO(

        @Schema(description = "Nombre de el medio de contacto", example = "Instagram")
        @NotBlank(message = "no puede estar vacío")
        @Size(max = 50, message = "no puede tener más de 50 caracteres")
        String nombre) {
}
