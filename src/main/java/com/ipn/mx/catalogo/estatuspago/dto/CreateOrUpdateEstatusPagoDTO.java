package com.ipn.mx.catalogo.estatuspago.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para crear o actualizar el estatus de pago")
public record CreateOrUpdateEstatusPagoDTO(

        @Schema(description = "Nombre de el estatus de pago", example = "Reembolsado")
        @NotBlank(message = "no puede estar vacío")
        @Size(max = 30, message = "no puede tener más de 30 caracteres")
        String nombre) {
}
