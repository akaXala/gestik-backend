package com.ipn.mx.notificacion;

import com.ipn.mx.notificacion.event.EntregaCreadaEvent;
import com.ipn.mx.notificacion.event.NotificacionPruebaEvent;
import com.ipn.mx.notificacion.event.OrdenServicioCreadaEvent;
import com.ipn.mx.notificacion.event.TecnicosAsignadosEvent;
import com.ipn.mx.utilerias.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * Recibe los eventos de notificación y envía el correo en otro hilo. Con transacción abierta espera al
 * commit; sin ella ({@code fallbackExecution}) corre de inmediato, como en el endpoint de prueba.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NotificacionListener {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final EmailService emailService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void alPedirCorreoDePrueba(NotificacionPruebaEvent evento) {
        String cuerpo = PlantillaCorreo.base("Correo de prueba", evento.mensaje());
        emailService.enviarHtml(evento.destinatario(), evento.asunto(), cuerpo);
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void alCrearOrdenServicio(OrdenServicioCreadaEvent evento) {
        String mensaje = """
                Hola %s, registramos tu orden de servicio.
                Folio: %s
                Instalación: %s a las %s
                Dirección: %s
                Total: $%s""".formatted(evento.nombreCliente(), evento.folio(), FECHA.format(evento.fecha()),
                evento.hora(), evento.direccion(), evento.total());
        enviar(evento.correoCliente(), "Orden de servicio " + evento.folio(), "Orden de servicio registrada", mensaje);
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void alAsignarTecnicos(TecnicosAsignadosEvent evento) {
        for (TecnicosAsignadosEvent.Tecnico tecnico : evento.tecnicos()) {
            String mensaje = """
                    Hola %s, se te asignó una instalación.
                    Folio: %s
                    Instalación: %s a las %s
                    Dirección: %s
                    Cliente: %s, tel. %s
                    Observaciones: %s""".formatted(tecnico.nombre(), evento.folio(), FECHA.format(evento.fecha()),
                    evento.hora(), evento.direccion(), evento.nombreCliente(), evento.telefonoCliente(),
                    Objects.requireNonNullElse(evento.observaciones(), "ninguna"));
            enviar(tecnico.correo(), "Instalación asignada " + evento.folio(), "Instalación asignada", mensaje);
        }
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void alCrearEntrega(EntregaCreadaEvent evento) {
        String mensaje = """
                Hola %s, registramos tu entrega.
                Folio: %s
                Tipo: %s
                Fecha de entrega: %s
                Destino: %s
                Productos:
                %s
                Total: $%s
                Saldo pendiente: $%s""".formatted(evento.nombreCliente(), evento.folio(), evento.tipo(),
                FECHA.format(evento.fechaEntrega()), evento.destino(), String.join("\n", evento.productos()),
                evento.total(), evento.saldo());
        enviar(evento.correoCliente(), "Entrega " + evento.folio(), "Entrega registrada", mensaje);
    }

    /** RN-08-07: sin correo registrado no hay nada que enviar. */
    private void enviar(String destinatario, String asunto, String titulo, String mensaje) {
        if (destinatario == null) {
            log.info("Se omite el correo «{}»: el destinatario no tiene correo registrado", asunto);
            return;
        }
        emailService.enviarHtml(destinatario, asunto, PlantillaCorreo.base(titulo, mensaje));
    }
}
