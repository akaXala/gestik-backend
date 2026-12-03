package com.ipn.mx.notificacion;

import com.ipn.mx.notificacion.event.EntregaCreadaEvent;
import com.ipn.mx.notificacion.event.TecnicosAsignadosEvent;
import com.ipn.mx.utilerias.service.EmailService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

class NotificacionListenerTest {

    private final EmailService emailService = mock(EmailService.class);
    private final NotificacionListener listener = new NotificacionListener(emailService);

    @Test
    void enviaAlClienteElResumenDeSuEntrega() {
        listener.alCrearEntrega(new EntregaCreadaEvent("carlos@example.com", "Carlos", "TX-0003", "Domicilio",
                LocalDate.of(2027, 1, 15), "Calle 1", List.of("1 x NB-X200", "2 x MK-1442"),
                new BigDecimal("637.97"), new BigDecimal("537.97")));

        ArgumentCaptor<String> cuerpo = ArgumentCaptor.forClass(String.class);
        verify(emailService).enviarHtml(eq("carlos@example.com"), eq("Entrega TX-0003"), cuerpo.capture());
        assertThat(cuerpo.getValue()).contains("15/01/2027", "2 x MK-1442", "637.97", "537.97");
    }

    @Test
    void enviaUnCorreoPorTecnicoYOmiteAlQueNoTiene() {
        listener.alAsignarTecnicos(new TecnicosAsignadosEvent(
                List.of(new TecnicosAsignadosEvent.Tecnico("Juan", "juan@example.com"),
                        new TecnicosAsignadosEvent.Tecnico("Sin correo", null)),
                "TX-0001", LocalDate.of(2027, 1, 15), LocalTime.of(10, 0), "Calle 1", "Carlos", "5512345678", null));

        ArgumentCaptor<String> cuerpo = ArgumentCaptor.forClass(String.class);
        verify(emailService).enviarHtml(eq("juan@example.com"), eq("Instalación asignada TX-0001"), cuerpo.capture());
        assertThat(cuerpo.getValue()).contains("15/01/2027 a las 10:00", "5512345678", "ninguna");
        verifyNoMoreInteractions(emailService);
    }
}
