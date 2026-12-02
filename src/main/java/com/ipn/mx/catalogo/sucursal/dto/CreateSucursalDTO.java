package com.ipn.mx.catalogo.sucursal.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para crear una sucursal")
public record CreateSucursalDTO(

        @Schema(description = "Nombre de la sucursal", example = "ZZ Sucursal Ejemplo")
        @NotBlank(message = "no puede estar vacío")
        @Size(max = 120, message = "no puede tener más de 120 caracteres")
        String nombre,

        @Schema(description = "Prefijo del folio: dos letras mayúsculas, único y no se puede cambiar después", example = "ZZ")
        @NotBlank(message = "no puede estar vacío")
        @Pattern(regexp = "^[A-Z]{2}$", message = "debe tener exactamente 2 letras mayúsculas")
        String prefijoFolio) {
}
