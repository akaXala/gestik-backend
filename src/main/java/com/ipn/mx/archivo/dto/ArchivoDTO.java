package com.ipn.mx.archivo.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Metadatos de un archivo; el contenido se descarga en /archivos/{id}")
public record ArchivoDTO(

        @Schema(description = "Identificador", example = "1")
        Integer idArchivo,

        @Schema(description = "Nombre con el que se subió", example = "comprobante.pdf")
        String nombreOriginal,

        @Schema(description = "Tipo detectado por el contenido", example = "application/pdf")
        String tipoMime,

        @Schema(description = "Tamaño en bytes", example = "20480")
        Long tamanoBytes,

        @Schema(description = "SHA-256 del contenido",
                example = "9f86d081884c7d659a2feaa0c55ad015a3bf4f1b2b0b822cd15d6c15b0f00a08")
        String hashSha256,

        @Schema(description = "Momento de la subida", example = "2026-12-03T10:15:30")
        LocalDateTime fechaSubida,

        @Schema(description = "Orden a la que pertenece, si aplica", example = "1")
        Integer idOrden,

        @Schema(description = "Entrega a la que pertenece, si aplica")
        Integer idEntrega,

        @Schema(description = "Empleado que lo subió, si se indicó", example = "1")
        Integer idEmpleado,

        @Schema(description = "Nombre del empleado", example = "Juan Pérez")
        String nombreEmpleado) {
}
