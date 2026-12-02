package com.ipn.mx.catalogo.disponibilidad.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para crear o actualizar la disponibilidad")
public record CreateOrUpdateDisponibilidadDTO(

        @Schema(description = "Nombre de la disponibilidad", example = "Soporte por definir")
        @NotBlank(message = "no puede estar vacío")
        @Size(max = 30, message = "no puede tener más de 30 caracteres")
        String nombre) {
}
