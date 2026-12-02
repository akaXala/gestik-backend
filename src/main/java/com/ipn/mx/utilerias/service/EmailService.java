package com.ipn.mx.utilerias.service;

/** Envío de correos por SMTP. */
public interface EmailService {

    /**
     * Envía un correo con cuerpo HTML. Nunca lanza excepciones: si el envío falla, lo registra
     * con {@code log.warn} para que un correo caído no tumbe la operación que lo originó.
     *
     * @param destinatario dirección a la que se envía
     * @param asunto       asunto del correo
     * @param cuerpoHtml   cuerpo en HTML (ya escapado por quien lo arma)
     */
    void enviarHtml(String destinatario, String asunto, String cuerpoHtml);
}
