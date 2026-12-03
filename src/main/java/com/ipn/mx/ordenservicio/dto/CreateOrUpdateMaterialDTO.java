package com.ipn.mx.ordenservicio.dto;

import com.ipn.mx.utilerias.TextoUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

@Schema(description = "Material de instalación u otro servicio")
public record CreateOrUpdateMaterialDTO(

        @Schema(description = "Producto del catálogo; omitir si la descripción es libre", example = "1")
        Integer idProducto,

        @Schema(description = "Descripción", example = "Cable HDMI 3 m")
        @NotBlank(message = "no puede estar vacía")
        @Size(max = 150, message = "no puede tener más de 150 caracteres")
        String descripcion,

        @Schema(description = "Piezas", example = "2")
        @NotNull(message = "es obligatoria")
        @Min(value = 1, message = "debe ser al menos 1")
        Integer cantidad,

        @Schema(description = "Precio por pieza", example = "120.00")
        @NotNull(message = "es obligatorio")
        @DecimalMin(value = "0", message = "no puede ser negativo")
        @Digits(integer = 8, fraction = 2, message = "admite hasta 8 enteros y 2 decimales")
        BigDecimal precioUnitario) {

    public CreateOrUpdateMaterialDTO {
        descripcion = TextoUtil.limpiar(descripcion);
    }
}
