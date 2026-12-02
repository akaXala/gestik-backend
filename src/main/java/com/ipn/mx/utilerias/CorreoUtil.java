package com.ipn.mx.utilerias;

/** Utilidades para tratar direcciones de correo en logs y respuestas. */
public final class CorreoUtil {

    /**
     * Formato básico de correo, igual al {@code CHECK} de la BD: algo, una arroba y un dominio con un punto intermedio.
     * Los cuantificadores posesivos evitan el retroceso, que con entradas largas tardaba de forma cuadrática.
     */
    public static final String PATRON = "^[^@\\s]++@[^@\\s][^@\\s.]*+\\.[^@\\s]++$";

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
