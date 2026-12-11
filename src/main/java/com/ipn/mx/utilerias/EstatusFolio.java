package com.ipn.mx.utilerias;

/** Estatus calculado de una orden o una entrega (RN-17-01); no se guarda en la BD. */
public final class EstatusFolio {

    public static final String PENDIENTE = "Pendiente";
    public static final String COMPLETADA = "Completada";
    public static final String CANCELADA = "Cancelada";

    private EstatusFolio() {
    }

    /** Dado de baja → Cancelada; con al menos un comprobante activo → Completada; si no, Pendiente. */
    public static String de(Boolean activo, boolean conComprobante) {
        if (!Boolean.TRUE.equals(activo)) {
            return CANCELADA;
        }
        return conComprobante ? COMPLETADA : PENDIENTE;
    }
}
