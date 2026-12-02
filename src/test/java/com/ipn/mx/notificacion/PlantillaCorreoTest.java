package com.ipn.mx.notificacion;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlantillaCorreoTest {

    @Test
    void escapaElHtmlDelMensajeYDelTitulo() {
        String html = PlantillaCorreo.base("<b>Título</b>", "<script>alert(1)</script>");

        assertFalse(html.contains("<script>"));
        assertTrue(html.contains("&lt;script&gt;alert(1)&lt;/script&gt;"));
        assertTrue(html.contains("&lt;b&gt;Título&lt;/b&gt;"));
    }

    @Test
    void convierteSaltosDeLineaYNoReinterpretaMarcadores() {
        String html = PlantillaCorreo.base("Prueba", "Línea 1\nLínea 2 {{titulo}}");

        assertTrue(html.contains("Línea 1<br>Línea 2 {{titulo}}"));
        assertFalse(html.contains("{{mensaje}}"));
    }
}
