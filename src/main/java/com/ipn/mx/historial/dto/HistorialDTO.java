package com.ipn.mx.historial.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "Entrada del historial de un folio: quién, cuándo, qué acción y qué cambió")
public record HistorialDTO(

        @Schema(description = "Identificador de la entrada", example = "12")
        Integer idHistorial,

        @Schema(description = "Fecha y hora del cambio", example = "2026-12-10T18:42:05")
        LocalDateTime fecha,

        @Schema(description = "Acción: Creación, Edición, Técnicos, Cliente o Dirección", example = "Edición")
        String accion,

        @Schema(description = "Usuario que hizo el cambio", example = "amartinezh")
        String nombreUsuario,

        @Schema(description = "Empleado del usuario, si tiene", example = "Ana Martínez", nullable = true)
        String nombreEmpleado,

        @Schema(description = "Campos que cambiaron; vacío en la creación")
        List<CambioDTO> cambios) {
}
