package com.ipn.mx.notificacion;

import org.springframework.core.io.ClassPathResource;
import org.springframework.web.util.HtmlUtils;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

/** Plantilla HTML base de los correos. El texto variable se escapa siempre: es dato, no HTML. */
public final class PlantillaCorreo {

    private static final String BASE = cargar("templates/correo/base.html");

    private PlantillaCorreo() {
    }

    /**
     * Rellena la plantilla base.
     *
     * @param titulo  encabezado del cuerpo
     * @param mensaje texto del correo; los saltos de línea se convierten en {@code <br>}
     */
    public static String base(String titulo, String mensaje) {
        String mensajeHtml = escapar(mensaje == null ? "" : mensaje)
                .replace("\r\n", "\n").replace("\n", "<br>");
        // El mensaje se inserta al final: así el texto del usuario nunca se vuelve a interpretar como marcador
        return BASE.replace("{{titulo}}", escapar(titulo)).replace("{{mensaje}}", mensajeHtml);
    }

    /** UTF-8 explícito: por defecto Spring escribe «í» como {@code &iacute;} (ISO-8859-1), innecesario en un correo UTF-8. */
    private static String escapar(String texto) {
        return HtmlUtils.htmlEscape(texto, StandardCharsets.UTF_8.name());
    }

    private static String cargar(String ruta) {
        try {
            return new ClassPathResource(ruta).getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo cargar la plantilla " + ruta, e);
        }
    }
}
