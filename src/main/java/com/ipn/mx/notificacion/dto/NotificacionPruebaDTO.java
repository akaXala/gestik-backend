package com.ipn.mx.notificacion.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos del correo de prueba")
public record NotificacionPruebaDTO(

        @Schema(description = "Correo al que se envía la prueba; cámbialo por el tuyo", example = "alumno@example.com")
        @NotBlank(message = "no puede estar vacío")
        @Email(message = "debe ser un correo válido")
        @Size(max = 120, message = "no puede tener más de 120 caracteres")
        String destinatario,

        @Schema(description = "Asunto del correo, en una sola línea", example = "Prueba de correo GESTIK")
        @NotBlank(message = "no puede estar vacío")
        @Size(max = 150, message = "no puede tener más de 150 caracteres")
        @Pattern(regexp = "^[^\r\n]*$", message = "no puede tener saltos de línea")
        String asunto,

        @Schema(description = "Texto del correo; se muestra tal cual, sin interpretar HTML", example = "Hola, este es un correo de prueba del sistema GESTIK.")
        @NotBlank(message = "no puede estar vacío")
        @Size(max = 1000, message = "no puede tener más de 1000 caracteres")
        String mensaje) {
}
