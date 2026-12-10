package com.ipn.mx.historial.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(description = "Un campo del folio que cambió, con su valor anterior y el nuevo como texto legible")
public record CambioDTO(

        @Schema(description = "Campo, como se ve en el folio", example = "Fecha de instalación")
        String campo,

        @Schema(description = "Valor anterior; null si estaba vacío", example = "2026-12-20", nullable = true)
        String antes,

        @Schema(description = "Valor nuevo; null si quedó vacío", example = "2026-12-27", nullable = true)
        String despues) implements Serializable {
}
