package com.ipn.mx.empleado.dto;

import com.ipn.mx.utilerias.CorreoUtil;
import com.ipn.mx.utilerias.TextoUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// El ejemplo completo omite idUsuario: así «Try it out» no manda un id inventado
@Schema(description = "Datos para crear o actualizar un empleado",
        example = "{\"nombre\":\"Carla García\",\"correo\":\"carla.garcia@example.com\",\"idSucursal\":1}")
public record CreateOrUpdateEmpleadoDTO(

        @Schema(description = "Nombre completo", example = "Carla García")
        @NotBlank(message = "no puede estar vacío")
        @Size(max = 75, message = "no puede tener más de 75 caracteres")
        String nombre,

        @Schema(description = "Correo para notificaciones (opcional)", example = "carla.garcia@example.com")
        @Size(max = 120, message = "no puede tener más de 120 caracteres")
        @Pattern(regexp = CorreoUtil.PATRON, message = "debe ser un correo válido")
        String correo,

        @Schema(description = "Identificador de una sucursal activa; define el prefijo de sus folios", example = "1")
        @NotNull(message = "es obligatorio")
        Integer idSucursal,

        @Schema(description = "Identificador de un usuario activo sin otro empleado (opcional); si se omite queda sin usuario",
                nullable = true)
        Integer idUsuario) {

    // Se limpia antes de validar, así un correo vacío no choca con su patrón
    public CreateOrUpdateEmpleadoDTO {
        nombre = TextoUtil.limpiar(nombre);
        correo = TextoUtil.limpiarOpcional(correo);
    }
}
