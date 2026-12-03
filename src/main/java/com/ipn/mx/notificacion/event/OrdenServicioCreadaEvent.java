package com.ipn.mx.notificacion.event;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/** Orden recién creada. Lleva los datos ya resueltos: el listener corre fuera de la transacción. */
public record OrdenServicioCreadaEvent(String correoCliente, String nombreCliente, String folio, LocalDate fecha,
                                       LocalTime hora, String direccion, BigDecimal total) {
}
