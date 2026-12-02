package com.ipn.mx.notificacion.event;

/** Se publica al pedir un correo de prueba; el destinatario viene de la petición, nunca del código. */
public record NotificacionPruebaEvent(String destinatario, String asunto, String mensaje) {
}
