package com.ipn.mx.historial.mapper;

import com.ipn.mx.historial.domain.HistorialFolio;
import com.ipn.mx.historial.dto.HistorialDTO;

public final class HistorialMapper {

    private HistorialMapper() {
    }

    /** Debe llamarse dentro de la transacción: lee el usuario (relación LAZY). */
    public static HistorialDTO convertirADTO(HistorialFolio e, String nombreEmpleado) {
        if (e == null) {
            return null;
        }
        return new HistorialDTO(e.getIdHistorial(), e.getFecha(), e.getAccion(),
                e.getUsuario() == null ? null : e.getUsuario().getNombreUsuario(), nombreEmpleado, e.getCambios());
    }
}
