package com.ipn.mx.empleado.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Empleado")
public record EmpleadoDTO(

        @Schema(description = "Identificador del empleado", example = "1")
        Integer idEmpleado,

        @Schema(description = "Nombre completo", example = "Juan Pérez")
        String nombre,

        @Schema(description = "Correo para notificaciones; puede ser nulo", example = "juan.perez@example.com",
                nullable = true)
        String correo,

        @Schema(description = "Identificador de su sucursal", example = "1")
        Integer idSucursal,

        @Schema(description = "Nombre de su sucursal", example = "Sucursal Texcoco")
        String nombreSucursal,

        @Schema(description = "Identificador de su usuario; nulo si no tiene acceso", example = "1", nullable = true)
        Integer idUsuario,

        @Schema(description = "Nombre de su usuario; nulo si no tiene acceso", example = "jperezp", nullable = true)
        String nombreUsuario,

        @Schema(description = "Rol de su usuario; nulo si no tiene acceso", example = "2", nullable = true)
        Integer idRol,

        @Schema(description = "Nombre del rol de su usuario; nulo si no tiene acceso", example = "Vendedor",
                nullable = true)
        String nombreRol) {
}
