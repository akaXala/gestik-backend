package com.ipn.mx.cliente.dto;

import com.ipn.mx.utilerias.CorreoUtil;
import com.ipn.mx.utilerias.TextoUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para crear o actualizar un cliente")
public record CreateOrUpdateClienteDTO(

        @Schema(description = "Nombre completo", example = "María Fernanda Ruiz")
        @NotBlank(message = "no puede estar vacío")
        @Size(max = 150, message = "no puede tener más de 150 caracteres")
        String nombre,

        @Schema(description = "Empresa (opcional)", example = "Cafetería El Faro")
        @Size(max = 100, message = "no puede tener más de 100 caracteres")
        String empresa,

        @Schema(description = "Teléfono de 10 dígitos", example = "5598761234")
        @NotNull(message = "es obligatorio")
        @Pattern(regexp = "^[0-9]{10}$", message = "debe tener exactamente 10 dígitos")
        String telefono,

        @Schema(description = "Correo para notificaciones (opcional)", example = "maria.ruiz@example.com")
        @Size(max = 120, message = "no puede tener más de 120 caracteres")
        @Pattern(regexp = CorreoUtil.PATRON, message = "debe ser un correo válido")
        String correo) {

    // RF-06-08: se limpia antes de validar, así un opcional vacío no choca con su patrón
    public CreateOrUpdateClienteDTO {
        nombre = TextoUtil.limpiar(nombre);
        empresa = TextoUtil.limpiarOpcional(empresa);
        telefono = TextoUtil.limpiar(telefono);
        correo = TextoUtil.limpiarOpcional(correo);
    }
}
