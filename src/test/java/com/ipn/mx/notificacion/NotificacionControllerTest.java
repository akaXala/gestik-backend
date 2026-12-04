package com.ipn.mx.notificacion;

import com.ipn.mx.notificacion.controller.NotificacionController;
import com.ipn.mx.notificacion.service.NotificacionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(NotificacionController.class)
@AutoConfigureMockMvc(addFilters = false)
class NotificacionControllerTest {

    private static final String RUTA = "/api/v1/gestik/notificaciones/prueba";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NotificacionService notificacionService;

    @Test
    void datosValidosDevuelven202() throws Exception {
        when(notificacionService.enviarPrueba(any())).thenReturn("Correo de prueba en cola para a***@example.com");

        mockMvc.perform(post(RUTA).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"destinatario\":\"alumno@example.com\",\"asunto\":\"Prueba\",\"mensaje\":\"Hola\"}"))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.mensaje").value("Correo de prueba en cola para a***@example.com"));
    }

    @Test
    void datosInvalidosDevuelven400YNoEnvian() throws Exception {
        mockMvc.perform(post(RUTA).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"destinatario\":\"no-es-correo\",\"asunto\":\"\",\"mensaje\":\"Hola\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores[?(@ == 'El campo destinatario debe ser un correo válido')]").exists())
                .andExpect(jsonPath("$.errores[?(@ == 'El campo asunto no puede estar vacío')]").exists());

        verify(notificacionService, never()).enviarPrueba(any());
    }
}
