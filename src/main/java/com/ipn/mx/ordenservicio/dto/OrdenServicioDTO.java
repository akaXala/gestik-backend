package com.ipn.mx.ordenservicio.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Schema(description = "Orden de servicio con sus pantallas, materiales, soportes y técnicos")
public record OrdenServicioDTO(

        @Schema(description = "Identificador", example = "1")
        Integer idOrden,

        @Schema(description = "Folio asignado por la BD", example = "TX-0001")
        String folio,

        @Schema(description = "Fecha de creación", example = "2026-12-01")
        LocalDate fechaCreacion,

        @Schema(description = "Día de la instalación", example = "2026-12-08")
        LocalDate fechaInstalacion,

        @Schema(description = "Hora de la instalación", type = "string", example = "10:00")
        @JsonFormat(pattern = "HH:mm")
        LocalTime horaInstalacion,

        @Schema(description = "Observaciones", example = "Llamar 30 minutos antes")
        String observaciones,

        @Schema(description = "Tasa de IVA de pantallas", example = "0.16")
        BigDecimal ivaServicioTasa,

        @Schema(description = "Tasa de IVA de materiales", example = "0.16")
        BigDecimal ivaMaterialTasa,

        @Schema(description = "Suma de las filas (BD)", example = "2589.97")
        BigDecimal subtotal,

        @Schema(description = "IVA (BD)", example = "366.40")
        BigDecimal iva,

        @Schema(description = "Total (BD)", example = "2956.37")
        BigDecimal total,

        @Schema(description = "Anticipo", example = "2956.37")
        BigDecimal anticipo,

        @Schema(description = "Total menos anticipo (BD)", example = "0.00")
        BigDecimal saldo,

        @Schema(description = "Cliente", example = "1")
        Integer idCliente,

        @Schema(description = "Nombre del cliente", example = "Carlos Ramírez Soto")
        String nombreCliente,

        @Schema(description = "Dirección", example = "1")
        Integer idDireccion,

        @Schema(description = "Dirección completa", example = "Av. Hidalgo 120, Col. Centro, Texcoco, C.P. 56100")
        String direccion,

        @Schema(description = "Medio de contacto", example = "2")
        Integer idMedioContacto,

        @Schema(description = "Nombre del medio", example = "WhatsApp")
        String medioContacto,

        @Schema(description = "Responsable", example = "2")
        Integer idEmpleado,

        @Schema(description = "Nombre del responsable", example = "Ana Martínez")
        String nombreEmpleado,

        @Schema(description = "Estatus de pago", example = "1")
        Integer idEstatusPago,

        @Schema(description = "Nombre del estatus", example = "Pagado")
        String estatusPago,

        @Schema(description = "Método de pago", example = "2")
        Integer idMetodo,

        @Schema(description = "Nombre del método", example = "Transferencia")
        String metodoPago,

        @Schema(description = "Disponibilidad de soporte", example = "1")
        Integer idDisponibilidad,

        @Schema(description = "Nombre de la disponibilidad", example = "Llevar y cobrar soporte")
        String disponibilidad,

        List<PantallaDTO> pantallas,
        List<MaterialDTO> materiales,
        List<SoporteDTO> soportes,
        List<TecnicoDTO> tecnicos,

        @Schema(description = "Calculado: Pendiente, Completada (tiene comprobante) o Cancelada (dado de baja)",
                example = "Pendiente", allowableValues = {"Pendiente", "Completada", "Cancelada"})
        String estatus) {
}
