package com.ipn.mx.ordenservicio.dto;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.util.List;

@Schema(description = "Lista completa de técnicos de la orden")
public record AsignarTecnicosDTO(

        @ArraySchema(schema = @Schema(example = "1"), arraySchema = @Schema(description = "Ids de empleados; vacía quita todos", example = "[1, 5]"))
        @NotNull(message = "es obligatoria")
        List<@NotNull(message = "no puede ser nulo") Integer> idEmpleados) {
}
