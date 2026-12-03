package com.ipn.mx.ordenservicio.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.Objects;

@Schema(description = "Pantallas de un tamaño y lo que se cobra por cada tipo de instalación")
public record CreateOrUpdatePantallaDTO(

        @Schema(description = "Tamaño: 32-43, 49-55, 65-75 u 85+", example = "49-55")
        @NotNull(message = "es obligatorio")
        @Pattern(regexp = "^(32-43|49-55|65-75|85\\+)$", message = "debe ser 32-43, 49-55, 65-75 u 85+")
        String tamanoPantallas,

        @Schema(description = "Importe en muro firme", example = "600.00")
        @DecimalMin(value = "0", message = "no puede ser negativo")
        @Digits(integer = 8, fraction = 2, message = "admite hasta 8 enteros y 2 decimales")
        BigDecimal muroFirme,

        @Schema(description = "Importe en plafón falso", example = "0.00")
        @DecimalMin(value = "0", message = "no puede ser negativo")
        @Digits(integer = 8, fraction = 2, message = "admite hasta 8 enteros y 2 decimales")
        BigDecimal plafonFalso,

        @Schema(description = "Importe en techo", example = "0.00")
        @DecimalMin(value = "0", message = "no puede ser negativo")
        @Digits(integer = 8, fraction = 2, message = "admite hasta 8 enteros y 2 decimales")
        BigDecimal techo,

        @Schema(description = "Importe por desmontaje", example = "300.00")
        @DecimalMin(value = "0", message = "no puede ser negativo")
        @Digits(integer = 8, fraction = 2, message = "admite hasta 8 enteros y 2 decimales")
        BigDecimal desmontaje) {

    // RF-08-07: los importes omitidos valen 0
    public CreateOrUpdatePantallaDTO {
        muroFirme = Objects.requireNonNullElse(muroFirme, BigDecimal.ZERO);
        plafonFalso = Objects.requireNonNullElse(plafonFalso, BigDecimal.ZERO);
        techo = Objects.requireNonNullElse(techo, BigDecimal.ZERO);
        desmontaje = Objects.requireNonNullElse(desmontaje, BigDecimal.ZERO);
    }
}
