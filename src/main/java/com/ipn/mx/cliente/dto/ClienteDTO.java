package com.ipn.mx.cliente.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Cliente")
public record ClienteDTO(

        @Schema(description = "Identificador del cliente", example = "1")
        Integer idCliente,

        @Schema(description = "Nombre completo", example = "Carlos Ramírez Soto")
        String nombre,

        @Schema(description = "Empresa; puede ser nula", example = "Restaurante La Palma", nullable = true)
        String empresa,

        @Schema(description = "Teléfono de 10 dígitos", example = "5512345678")
        String telefono,

        @Schema(description = "Correo para notificaciones; puede ser nulo", example = "carlos.ramirez@example.com",
                nullable = true)
        String correo) {
}
