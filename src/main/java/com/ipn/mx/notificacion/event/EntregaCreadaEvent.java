package com.ipn.mx.notificacion.event;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Entrega recién creada. Lleva los datos ya resueltos: el listener corre fuera de la transacción. */
public record EntregaCreadaEvent(String correoCliente, String nombreCliente, String folio, String tipo,
                                 LocalDate fechaEntrega, String destino, List<String> productos,
                                 BigDecimal total, BigDecimal saldo) {
}
