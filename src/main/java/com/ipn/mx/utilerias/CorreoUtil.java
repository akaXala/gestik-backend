package com.ipn.mx.utilerias;

/** Utilidades para tratar direcciones de correo en logs y respuestas. */
public final class CorreoUtil {

    private CorreoUtil() {
    }

    /** Oculta la parte local de la dirección para no registrar datos personales: {@code tito@gmail.com} → {@code t***@gmail.com}. */
    public static String enmascarar(String correo) {
        if (correo == null || correo.isBlank()) {
            return "(sin correo)";
        }
        int arroba = correo.indexOf('@');
        if (arroba < 1) {
            return "***";
        }
        return correo.charAt(0) + "***" + correo.substring(arroba);
    }
}
