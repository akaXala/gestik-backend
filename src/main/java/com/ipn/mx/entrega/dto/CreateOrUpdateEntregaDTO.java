package com.ipn.mx.entrega.dto;

import com.ipn.mx.entrega.domain.TipoEntrega;
import com.ipn.mx.utilerias.TextoUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Schema(description = "Datos para crear o actualizar una entrega; folio, subtotal, IVA, total y saldo se calculan solos")
public record CreateOrUpdateEntregaDTO(

        @Schema(description = "Domicilio y Envio requieren idDireccion; Sucursal requiere idSucursalEntrega",
                example = "Domicilio")
        @NotNull(message = "es obligatorio")
        TipoEntrega tipoEntrega,

        @Schema(description = "Día de la entrega; no anterior a la fecha del formato", example = "2027-01-15")
        @NotNull(message = "es obligatoria")
        LocalDate fechaEntrega,

        @Schema(description = "Observaciones (opcional)", example = "Entregar por la tarde")
        @Size(max = 500, message = "no puede tener más de 500 caracteres")
        String observaciones,

        @Schema(description = "Descuento; no puede superar el subtotal", example = "0.00")
        @DecimalMin(value = "0", message = "no puede ser negativo")
        @Digits(integer = 10, fraction = 2, message = "admite hasta 10 enteros y 2 decimales")
        BigDecimal descuento,

        @Schema(description = "Costo de envío", example = "150.00")
        @DecimalMin(value = "0", message = "no puede ser negativo")
        @Digits(integer = 10, fraction = 2, message = "admite hasta 10 enteros y 2 decimales")
        BigDecimal costoEnvio,

        @Schema(description = "Tasa de IVA, de 0 a 1", example = "0.16")
        @NotNull(message = "es obligatoria")
        @DecimalMin(value = "0", message = "no puede ser negativa")
        @DecimalMax(value = "1", message = "no puede ser mayor que 1")
        @Digits(integer = 1, fraction = 4, message = "admite hasta 4 decimales")
        BigDecimal tasaIva,

        @Schema(description = "Anticipo; no puede superar el total", example = "100.00")
        @DecimalMin(value = "0", message = "no puede ser negativo")
        @Digits(integer = 10, fraction = 2, message = "admite hasta 10 enteros y 2 decimales")
        BigDecimal anticipo,

        @Schema(description = "Cliente", example = "1")
        @NotNull(message = "es obligatorio")
        Integer idCliente,

        @Schema(description = "Vendedor; su sucursal decide el folio", example = "2")
        @NotNull(message = "es obligatorio")
        Integer idVendedor,

        @Schema(description = "Medio de contacto", example = "2")
        @NotNull(message = "es obligatorio")
        Integer idMedioContacto,

        @Schema(description = "Sucursal de donde sale la mercancía", example = "1")
        @NotNull(message = "es obligatorio")
        Integer idSucursalSalida,

        @Schema(description = "Sucursal donde se recoge; solo con tipo Sucursal", nullable = true)
        Integer idSucursalEntrega,

        @Schema(description = "Dirección del cliente; solo con Domicilio o Envio", example = "1")
        Integer idDireccion,

        @Schema(description = "Método de pago", example = "1")
        @NotNull(message = "es obligatorio")
        Integer idMetodo,

        @Schema(description = "Estatus de pago", example = "2")
        @NotNull(message = "es obligatorio")
        Integer idEstatusPago,

        @Schema(description = "Productos vendidos")
        @NotEmpty(message = "debe tener al menos un producto")
        List<@NotNull(message = "no puede ser nulo") @Valid CreateOrUpdateDetalleDTO> detalle) {

    public CreateOrUpdateEntregaDTO {
        observaciones = TextoUtil.limpiarOpcional(observaciones);
        descuento = Objects.requireNonNullElse(descuento, BigDecimal.ZERO);
        costoEnvio = Objects.requireNonNullElse(costoEnvio, BigDecimal.ZERO);
        anticipo = Objects.requireNonNullElse(anticipo, BigDecimal.ZERO);
    }
}
