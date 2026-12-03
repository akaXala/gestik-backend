package com.ipn.mx.ordenservicio.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

@Schema(description = "Soportes o pedestales para pantallas")
public record CreateOrUpdateSoporteDTO(

        @Schema(description = "Fijo, Inclinable, Articulado, Pedestal o Techo", example = "Fijo")
        @NotNull(message = "es obligatoria")
        @Pattern(regexp = "^(Fijo|Inclinable|Articulado|Pedestal|Techo)$",
                message = "debe ser Fijo, Inclinable, Articulado, Pedestal o Techo")
        String descripcion,

        @Schema(description = "Piezas", example = "2")
        @NotNull(message = "es obligatoria")
        @Min(value = 1, message = "debe ser al menos 1")
        Integer cantidad,

        @Schema(description = "Precio por pieza", example = "120.00")
        @NotNull(message = "es obligatorio")
        @DecimalMin(value = "0", message = "no puede ser negativo")
        @Digits(integer = 8, fraction = 2, message = "admite hasta 8 enteros y 2 decimales")
        BigDecimal precioUnitario) {
}
