package com.ipn.mx.archivo.mapper;

import com.ipn.mx.archivo.domain.Archivo;
import com.ipn.mx.archivo.dto.ArchivoDTO;
import com.ipn.mx.empleado.domain.Empleado;

public final class ArchivoMapper {

    private ArchivoMapper() {
    }

    /** Debe llamarse dentro de la transacción: lee relaciones LAZY. */
    public static ArchivoDTO convertirADTO(Archivo e) {
        if (e == null) {
            return null;
        }
        Empleado empleado = e.getEmpleado();
        return new ArchivoDTO(e.getIdArchivo(), e.getNombreOriginal(), e.getTipoMime(), e.getTamanoBytes(),
                e.getHashSha256(), e.getFechaSubida(),
                e.getOrden() == null ? null : e.getOrden().getIdOrden(),
                e.getEntrega() == null ? null : e.getEntrega().getIdEntrega(),
                empleado == null ? null : empleado.getIdEmpleado(),
                empleado == null ? null : empleado.getNombre());
    }
}
