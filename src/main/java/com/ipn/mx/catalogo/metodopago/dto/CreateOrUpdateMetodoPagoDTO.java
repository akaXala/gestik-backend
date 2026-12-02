package com.ipn.mx.catalogo.metodopago.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para crear o actualizar el método de pago")
public record CreateOrUpdateMetodoPagoDTO(

        @Schema(description = "Tipo de pago", example = "Tarjeta de regalo")
        @NotBlank(message = "no puede estar vacío")
        @Size(max = 50, message = "no puede tener más de 50 caracteres")
        String tipo) {
}
