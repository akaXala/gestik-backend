package com.ipn.mx.utilerias;

/** Utilidades para tratar texto que llega en las peticiones. */
public final class TextoUtil {

    private TextoUtil() {
    }

    /** Quita los espacios del inicio y del final; tolera {@code null}. */
    public static String limpiar(String texto) {
        return texto == null ? null : texto.strip();
    }

    /** Igual que {@link #limpiar}, para campos opcionales: un texto en blanco se convierte en {@code null}. */
    public static String limpiarOpcional(String texto) {
        return texto == null || texto.isBlank() ? null : texto.strip();
    }
}
