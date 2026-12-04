package com.ipn.mx.utilerias.exception;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ErroresPruebaController.class)
@AutoConfigureMockMvc(addFilters = false)
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void validacionDevuelve400ConUnErrorPorCampo() throws Exception {
        mockMvc.perform(post("/prueba/validar").contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.estatus").value(400))
                .andExpect(jsonPath("$.errores[0]").value("El campo nombre no puede estar vacío"))
                .andExpect(jsonPath("$.ruta").value("/prueba/validar"))
                .andExpect(jsonPath("$.fecha").exists());
    }

    @Test
    void reglaDeNegocioDevuelve400() throws Exception {
        mockMvc.perform(get("/prueba/regla"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("La dirección no pertenece al cliente"))
                .andExpect(jsonPath("$.errores").isEmpty());
    }

    @Test
    void jsonMalFormadoDevuelve400() throws Exception {
        mockMvc.perform(post("/prueba/validar").contentType(MediaType.APPLICATION_JSON).content("{nombre"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.estatus").value(400));
    }

    @Test
    void idNoNumericoDevuelve400() throws Exception {
        mockMvc.perform(get("/prueba/tipo/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("El parámetro 'id' tiene un valor inválido"));
    }

    @Test
    void entidadNoEncontradaDevuelve404() throws Exception {
        mockMvc.perform(get("/prueba/no-encontrado"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("El cliente 5 no existe"));
    }

    @Test
    void rutaInexistenteDevuelve404() throws Exception {
        mockMvc.perform(get("/prueba/no-existe"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.estatus").value(404))
                .andExpect(jsonPath("$.mensaje").value("La ruta /prueba/no-existe no existe"));
    }

    @Test
    void metodoNoPermitidoDevuelve405() throws Exception {
        mockMvc.perform(post("/prueba/regla"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.estatus").value(405));
    }

    @Test
    void integridadDevuelve409SoloConLaPrimeraLineaDelDriver() throws Exception {
        mockMvc.perform(get("/prueba/integridad"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("duplicate key value violates unique constraint \"cliente_pkey\""))
                .andExpect(jsonPath("$.error", not(containsString("valor-secreto"))))
                .andExpect(jsonPath("$.mensaje", not(containsString("valor-secreto"))));
    }

    @Test
    void archivoGrandeDevuelve413() throws Exception {
        mockMvc.perform(get("/prueba/archivo-grande"))
                .andExpect(status().isContentTooLarge())
                .andExpect(jsonPath("$.mensaje").value("El archivo excede el tamaño máximo permitido"));
    }

    @Test
    void errorDeAccesoADatosDevuelve500ConLaCausa() throws Exception {
        mockMvc.perform(get("/prueba/datos"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("tiempo de consulta agotado"));
    }

    @Test
    void errorInesperadoDevuelve500GenericoSinDetalle() throws Exception {
        mockMvc.perform(get("/prueba/inesperado"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.mensaje").value("Ocurrió un error inesperado"))
                .andExpect(jsonPath("$.mensaje", not(containsString("detalle interno"))))
                .andExpect(jsonPath("$.error", not(containsString("detalle interno"))));
    }
}
