package com.ipn.mx.historial.domain;

/** Valores permitidos en {@code historial_folio.accion} (los mismos del CHECK de la BD). */
public final class AccionHistorial {

    public static final String CREACION = "Creación";
    public static final String EDICION = "Edición";
    public static final String TECNICOS = "Técnicos";
    public static final String CLIENTE = "Cliente";
    public static final String DIRECCION = "Dirección";

    private AccionHistorial() {
    }
}
