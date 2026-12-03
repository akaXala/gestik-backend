package com.ipn.mx.archivo.service;

import com.ipn.mx.utilerias.exception.ReglaNegocioException;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.regex.Pattern;

/** Procesamiento de un archivo subido: tipo real, nombre seguro y huella. */
public final class ProcesadorArchivo {

    private static final int MAX_NOMBRE = 255;
    private static final Pattern NO_PERMITIDOS = Pattern.compile("[\\p{Cc}\"]");

    /** Formatos admitidos, reconocidos por sus primeros bytes. */
    public enum Tipo {
        JPEG("image/jpeg", "jpg", 0xFF, 0xD8, 0xFF),
        PNG("image/png", "png", 0x89, 0x50, 0x4E, 0x47),
        PDF("application/pdf", "pdf", 0x25, 0x50, 0x44, 0x46);

        private final String mime;
        private final String extension;
        private final byte[] firma;

        Tipo(String mime, String extension, int... bytes) {
            this.mime = mime;
            this.extension = extension;
            this.firma = new byte[bytes.length];
            for (int i = 0; i < bytes.length; i++) {
                firma[i] = (byte) bytes[i];
            }
        }

        public String mime() {
            return mime;
        }
    }

    private ProcesadorArchivo() {
    }

    /** RN-10-01: manda el contenido, no la extensión ni el Content-Type que declare el cliente. */
    public static Tipo detectarTipo(byte[] contenido) {
        for (Tipo tipo : Tipo.values()) {
            if (contenido.length >= tipo.firma.length
                    && Arrays.equals(contenido, 0, tipo.firma.length, tipo.firma, 0, tipo.firma.length)) {
                return tipo;
            }
        }
        throw new ReglaNegocioException("Solo se admiten archivos JPEG, PNG o PDF");
    }

    /** RN-10-06: sin rutas, caracteres de control ni comillas, y de máximo 255 caracteres. */
    public static String limpiarNombre(String nombre, Tipo tipo) {
        String base = nombre == null ? "" : nombre.substring(Math.max(nombre.lastIndexOf('/'), nombre.lastIndexOf('\\')) + 1);
        base = NO_PERMITIDOS.matcher(base).replaceAll("").strip();
        if (base.codePointCount(0, base.length()) > MAX_NOMBRE) {
            base = base.substring(0, base.offsetByCodePoints(0, MAX_NOMBRE));
        }
        return base.isEmpty() || base.equals(".") || base.equals("..") ? "archivo." + tipo.extension : base;
    }

    public static String sha256(byte[] contenido) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(contenido));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("La JVM no tiene SHA-256", e);
        }
    }
}
