package com.ipn.mx.ordenservicio.dto;

import com.ipn.mx.utilerias.TextoUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;

@Schema(description = "Datos para crear o actualizar una orden; el folio y los totales los pone la base de datos")
public record CreateOrUpdateOrdenServicioDTO(

        @Schema(description = "Día de la instalación; al crear, hoy o posterior", example = "2027-01-15")
        @NotNull(message = "es obligatoria")
        LocalDate fechaInstalacion,

        @Schema(description = "Hora de la instalación", type = "string", example = "10:00")
        @NotNull(message = "es obligatoria")
        LocalTime horaInstalacion,

        @Schema(description = "Observaciones (opcional)", example = "Llamar 30 minutos antes")
        @Size(max = 500, message = "no puede tener más de 500 caracteres")
        String observaciones,

        @Schema(description = "Tasa de IVA de las pantallas, de 0 a 1", example = "0.16")
        @NotNull(message = "es obligatoria")
        @DecimalMin(value = "0", message = "no puede ser negativa")
        @DecimalMax(value = "1", message = "no puede ser mayor que 1")
        @Digits(integer = 1, fraction = 4, message = "admite hasta 4 decimales")
        BigDecimal ivaServicioTasa,

        @Schema(description = "Tasa de IVA de los materiales, de 0 a 1", example = "0.16")
        @NotNull(message = "es obligatoria")
        @DecimalMin(value = "0", message = "no puede ser negativa")
        @DecimalMax(value = "1", message = "no puede ser mayor que 1")
        @Digits(integer = 1, fraction = 4, message = "admite hasta 4 decimales")
        BigDecimal ivaMaterialTasa,

        @Schema(description = "Anticipo; no puede superar el total", example = "500.00")
        @DecimalMin(value = "0", message = "no puede ser negativo")
        @Digits(integer = 10, fraction = 2, message = "admite hasta 10 enteros y 2 decimales")
        BigDecimal anticipo,

        @Schema(description = "Cliente", example = "1")
        @NotNull(message = "es obligatorio")
        Integer idCliente,

        @Schema(description = "Dirección del cliente", example = "1")
        @NotNull(message = "es obligatorio")
        Integer idDireccion,

        @Schema(description = "Medio de contacto", example = "2")
        @NotNull(message = "es obligatorio")
        Integer idMedioContacto,

        @Schema(description = "Empleado responsable; su sucursal decide el folio", example = "2")
        @NotNull(message = "es obligatorio")
        Integer idEmpleado,

        @Schema(description = "Estatus de pago", example = "2")
        @NotNull(message = "es obligatorio")
        Integer idEstatusPago,

        @Schema(description = "Método de pago", example = "1")
        @NotNull(message = "es obligatorio")
        Integer idMetodo,

        @Schema(description = "Disponibilidad de soporte (opcional)", example = "1")
        Integer idDisponibilidad,

        @Schema(description = "Pantallas a instalar")
        List<@NotNull(message = "no puede ser nula") @Valid CreateOrUpdatePantallaDTO> pantallas,

        @Schema(description = "Materiales y otros servicios")
        List<@NotNull(message = "no puede ser nulo") @Valid CreateOrUpdateMaterialDTO> materiales,

        @Schema(description = "Soportes")
        List<@NotNull(message = "no puede ser nulo") @Valid CreateOrUpdateSoporteDTO> soportes) {

    public CreateOrUpdateOrdenServicioDTO {
        observaciones = TextoUtil.limpiarOpcional(observaciones);
        anticipo = Objects.requireNonNullElse(anticipo, BigDecimal.ZERO);
        pantallas = Objects.requireNonNullElse(pantallas, List.of());
        materiales = Objects.requireNonNullElse(materiales, List.of());
        soportes = Objects.requireNonNullElse(soportes, List.of());
    }
}
