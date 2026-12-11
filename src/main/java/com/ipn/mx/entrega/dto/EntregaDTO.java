package com.ipn.mx.entrega.dto;

import com.ipn.mx.entrega.domain.TipoEntrega;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Schema(description = "Formato de entrega con su detalle")
public record EntregaDTO(
        @Schema(description = "Identificador", example = "1")
        Integer idEntrega,

        @Schema(description = "Folio asignado por la BD", example = "TX-0003")
        String folio,

        @Schema(description = "Fecha del formato", example = "2026-12-01")
        LocalDate fecha,

        @Schema(description = "Tipo de entrega", example = "Domicilio")
        TipoEntrega tipoEntrega,

        @Schema(description = "Día de la entrega", example = "2026-12-03")
        LocalDate fechaEntrega,

        @Schema(description = "Observaciones", example = "Entregar por la tarde")
        String observaciones,

        @Schema(description = "Suma del detalle (BD)", example = "399.97")
        BigDecimal subtotal,

        @Schema(description = "Descuento", example = "0.00")
        BigDecimal descuento,

        @Schema(description = "Costo de envío", example = "150.00")
        BigDecimal costoEnvio,

        @Schema(description = "Tasa de IVA", example = "0.16")
        BigDecimal tasaIva,

        @Schema(description = "IVA", example = "88.00")
        BigDecimal iva,

        @Schema(description = "Total", example = "637.97")
        BigDecimal total,

        @Schema(description = "Anticipo", example = "637.97")
        BigDecimal anticipo,

        @Schema(description = "Total menos anticipo (BD)", example = "0.00")
        BigDecimal saldo,

        @Schema(description = "Cliente", example = "1")
        Integer idCliente,

        @Schema(description = "Nombre del cliente", example = "Carlos Ramírez Soto")
        String nombreCliente,

        @Schema(description = "Vendedor", example = "2")
        Integer idVendedor,

        @Schema(description = "Nombre del vendedor", example = "Ana Martínez")
        String nombreVendedor,

        @Schema(description = "Medio de contacto", example = "2")
        Integer idMedioContacto,

        @Schema(description = "Nombre del medio", example = "WhatsApp")
        String medioContacto,

        @Schema(description = "Sucursal de salida", example = "1")
        Integer idSucursalSalida,

        @Schema(description = "Nombre de la sucursal de salida", example = "Sucursal Texcoco")
        String sucursalSalida,

        @Schema(description = "Sucursal de entrega, si aplica", example = "2")
        Integer idSucursalEntrega,

        @Schema(description = "Nombre de la sucursal de entrega", example = "Sucursal Plutarco")
        String sucursalEntrega,

        @Schema(description = "Dirección, si aplica", example = "1")
        Integer idDireccion,

        @Schema(description = "Dirección completa", example = "Av. Hidalgo 120, Col. Centro, Texcoco, C.P. 56100")
        String direccion,

        @Schema(description = "Método de pago", example = "2")
        Integer idMetodo,

        @Schema(description = "Nombre del método", example = "Transferencia")
        String metodoPago,

        @Schema(description = "Estatus de pago", example = "1")
        Integer idEstatusPago,

        @Schema(description = "Nombre del estatus", example = "Pagado")
        String estatusPago,

        List<DetalleDTO> detalle,

        @Schema(description = "Calculado: Pendiente, Completada (tiene comprobante) o Cancelada (dado de baja)",
                example = "Pendiente", allowableValues = {"Pendiente", "Completada", "Cancelada"})
        String estatus) {
}
