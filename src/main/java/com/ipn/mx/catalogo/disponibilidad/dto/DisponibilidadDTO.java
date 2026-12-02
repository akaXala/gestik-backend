package com.ipn.mx.catalogo.disponibilidad.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Disponibilidad")
public record DisponibilidadDTO(
        @Schema(description = "Identificador", example = "1")
        Integer idDisponibilidad,
        @Schema(description = "Nombre de la disponibilidad", example = "Soporte por definir")
        String nombre) {
}
