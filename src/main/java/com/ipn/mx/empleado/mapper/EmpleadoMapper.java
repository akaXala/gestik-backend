package com.ipn.mx.empleado.mapper;

import com.ipn.mx.catalogo.sucursal.domain.Sucursal;
import com.ipn.mx.empleado.domain.Empleado;
import com.ipn.mx.empleado.dto.CreateOrUpdateEmpleadoDTO;
import com.ipn.mx.empleado.dto.EmpleadoDTO;
import com.ipn.mx.usuario.domain.Usuario;

import java.util.List;

public final class EmpleadoMapper {

    private EmpleadoMapper() {
    }

    /** Debe llamarse dentro de la transacción: lee la sucursal, el usuario y su rol (relaciones LAZY). */
    public static EmpleadoDTO convertirADTO(Empleado e) {
        if (e == null) {
            return null;
        }
        Sucursal sucursal = e.getSucursal();
        Usuario usuario = e.getUsuario();
        return new EmpleadoDTO(e.getIdEmpleado(), e.getNombre(), e.getCorreo(),
                sucursal == null ? null : sucursal.getIdSucursal(),
                sucursal == null ? null : sucursal.getNombre(),
                usuario == null ? null : usuario.getIdUsuario(),
                usuario == null ? null : usuario.getNombreUsuario(),
                usuario == null ? null : usuario.getRol().getIdRol(),
                usuario == null ? null : usuario.getRol().getNombreRol());
    }

    public static Empleado convertirAEntity(CreateOrUpdateEmpleadoDTO dto, Sucursal sucursal, Usuario usuario) {
        if (dto == null) {
            return null;
        }
        Empleado entidad = Empleado.builder().activoEmpleado(true).build();
        actualizarAPartirDeDTO(entidad, dto, sucursal, usuario);
        return entidad;
    }

    public static void actualizarAPartirDeDTO(Empleado e, CreateOrUpdateEmpleadoDTO dto, Sucursal sucursal,
                                              Usuario usuario) {
        if (e == null || dto == null) {
            return;
        }
        e.setNombre(dto.nombre());
        e.setCorreo(dto.correo());
        e.setSucursal(sucursal);
        e.setUsuario(usuario);
    }

    public static List<EmpleadoDTO> convertirAListaDTO(List<Empleado> entidades) {
        if (entidades == null) {
            return List.of();
        }
        return entidades.stream().map(EmpleadoMapper::convertirADTO).toList();
    }
}
