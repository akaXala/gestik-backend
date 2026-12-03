package com.ipn.mx.ordenservicio.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Técnico asignado")
public record TecnicoDTO(

        @Schema(description = "Empleado", example = "1")
        Integer idEmpleado,

        @Schema(description = "Nombre", example = "Juan Pérez")
        String nombre) {
}
