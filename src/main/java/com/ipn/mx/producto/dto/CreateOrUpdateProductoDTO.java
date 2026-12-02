package com.ipn.mx.producto.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Schema(description = "Datos para crear o actualizar un producto")
public record CreateOrUpdateProductoDTO(

        @Schema(description = "Nombre o modelo del producto; no se puede repetir", example = "MK-5000")
        @NotBlank(message = "no puede estar vacío")
        @Size(max = 100, message = "no puede tener más de 100 caracteres")
        String nombre,

        @Schema(description = "Precio unitario en pesos: mayor que 0, hasta 8 enteros y 2 decimales", example = "299.99")
        @NotNull(message = "es obligatorio")
        @DecimalMin(value = "0.01", message = "debe ser mayor que 0")
        @Digits(integer = 8, fraction = 2, message = "debe tener máximo 8 enteros y 2 decimales")
        BigDecimal precio,

        @Schema(description = "Identificador de una categoría activa", example = "1")
        @NotNull(message = "es obligatorio")
        Integer idCategoria) {
}
