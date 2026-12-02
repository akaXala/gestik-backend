package com.ipn.mx.utilerias;

/** Utilidades para tratar texto que llega en las peticiones. */
public final class TextoUtil {

    private TextoUtil() {
    }

    /** Quita los espacios del inicio y del final; tolera {@code null}. */
    public static String limpiar(String texto) {
        return texto == null ? null : texto.strip();
    }
}
