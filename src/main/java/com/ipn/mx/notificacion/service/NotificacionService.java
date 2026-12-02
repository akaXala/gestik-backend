package com.ipn.mx.notificacion.service;

import com.ipn.mx.notificacion.dto.NotificacionPruebaDTO;

/** Notificaciones por correo. */
public interface NotificacionService {

    /**
     * Pone en cola un correo de prueba: publica el evento y regresa sin esperar al SMTP.
     *
     * @return texto de confirmación con el destinatario enmascarado
     */
    String enviarPrueba(NotificacionPruebaDTO solicitud);
}
