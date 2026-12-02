package com.ipn.mx.notificacion;

import com.ipn.mx.notificacion.event.NotificacionPruebaEvent;
import com.ipn.mx.utilerias.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Recibe los eventos de notificación y envía el correo en otro hilo. Con transacción abierta espera al
 * commit; sin ella ({@code fallbackExecution}) corre de inmediato, como en el endpoint de prueba.
 */
@Component
@RequiredArgsConstructor
public class NotificacionListener {

    private final EmailService emailService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void alPedirCorreoDePrueba(NotificacionPruebaEvent evento) {
        String cuerpo = PlantillaCorreo.base("Correo de prueba", evento.mensaje());
        emailService.enviarHtml(evento.destinatario(), evento.asunto(), cuerpo);
    }
}
