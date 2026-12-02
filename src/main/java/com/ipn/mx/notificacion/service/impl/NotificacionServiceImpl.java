package com.ipn.mx.notificacion.service.impl;

import com.ipn.mx.notificacion.dto.NotificacionPruebaDTO;
import com.ipn.mx.notificacion.event.NotificacionPruebaEvent;
import com.ipn.mx.notificacion.service.NotificacionService;
import com.ipn.mx.utilerias.CorreoUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificacionServiceImpl implements NotificacionService {

    private final ApplicationEventPublisher publicador;

    @Override
    public String enviarPrueba(NotificacionPruebaDTO solicitud) {
        publicador.publishEvent(new NotificacionPruebaEvent(solicitud.destinatario(), solicitud.asunto(), solicitud.mensaje()));
        return "Correo de prueba en cola para " + CorreoUtil.enmascarar(solicitud.destinatario());
    }
}
