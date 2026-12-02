package com.ipn.mx.producto.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para crear o actualizar la categoría")
public record CreateOrUpdateCategoriaProductoDTO(

        @Schema(description = "Nombre de la categoría", example = "Soportes Especiales")
        @NotBlank(message = "no puede estar vacío")
        @Size(max = 100, message = "no puede tener más de 100 caracteres")
        String nombre) {
}
