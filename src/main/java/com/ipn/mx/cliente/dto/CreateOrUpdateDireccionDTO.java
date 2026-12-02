package com.ipn.mx.cliente.dto;

import com.ipn.mx.utilerias.TextoUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para crear o actualizar una dirección; el cliente sale de la ruta")
public record CreateOrUpdateDireccionDTO(

        @Schema(description = "Calle y número", example = "Calle Juárez 15")
        @NotBlank(message = "no puede estar vacío")
        @Size(max = 150, message = "no puede tener más de 150 caracteres")
        String direccion,

        @Schema(description = "Colonia", example = "San Lorenzo")
        @NotBlank(message = "no puede estar vacío")
        @Size(max = 75, message = "no puede tener más de 75 caracteres")
        String colonia,

        @Schema(description = "Ciudad o alcaldía", example = "Texcoco")
        @NotBlank(message = "no puede estar vacío")
        @Size(max = 75, message = "no puede tener más de 75 caracteres")
        String ciudad,

        @Schema(description = "Código postal de 5 dígitos", example = "56140")
        @NotNull(message = "es obligatorio")
        @Pattern(regexp = "^[0-9]{5}$", message = "debe tener exactamente 5 dígitos")
        String cp,

        @Schema(description = "Referencias para llegar (opcional)", example = "Entre la farmacia y la papelería")
        @Size(max = 250, message = "no puede tener más de 250 caracteres")
        String referencias) {

    // RF-06-08: se limpia antes de validar
    public CreateOrUpdateDireccionDTO {
        direccion = TextoUtil.limpiar(direccion);
        colonia = TextoUtil.limpiar(colonia);
        ciudad = TextoUtil.limpiar(ciudad);
        cp = TextoUtil.limpiar(cp);
        referencias = TextoUtil.limpiarOpcional(referencias);
    }
}
