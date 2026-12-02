package com.ipn.mx.catalogo.sucursal.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para actualizar una sucursal (el prefijo del folio no se modifica)")
public record UpdateSucursalDTO(

        @Schema(description = "Nuevo nombre de la sucursal", example = "Sucursal Texcoco Centro")
        @NotBlank(message = "no puede estar vacío")
        @Size(max = 120, message = "no puede tener más de 120 caracteres")
        String nombre) {
}
