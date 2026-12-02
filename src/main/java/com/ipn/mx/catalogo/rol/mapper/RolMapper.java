package com.ipn.mx.catalogo.rol.mapper;

import com.ipn.mx.catalogo.rol.domain.Rol;
import com.ipn.mx.catalogo.rol.dto.CreateOrUpdateRolDTO;
import com.ipn.mx.catalogo.rol.dto.RolDTO;
import com.ipn.mx.utilerias.TextoUtil;

import java.util.List;

public final class RolMapper {

    private RolMapper() {
    }

    public static RolDTO convertirADTO(Rol e) {
        if (e == null) {
            return null;
        }
        return new RolDTO(e.getIdRol(), e.getNombreRol());
    }

    public static Rol convertirAEntity(CreateOrUpdateRolDTO dto) {
        if (dto == null) {
            return null;
        }
        return Rol.builder()
                .nombreRol(TextoUtil.limpiar(dto.nombreRol()))
                .activoRol(true)
                .build();
    }

    public static void actualizarAPartirDeDTO(Rol e, CreateOrUpdateRolDTO dto) {
        if (e == null || dto == null) {
            return;
        }
        e.setNombreRol(TextoUtil.limpiar(dto.nombreRol()));
    }

    public static List<RolDTO> convertirAListaDTO(List<Rol> entidades) {
        if (entidades == null) {
            return List.of();
        }
        return entidades.stream().map(RolMapper::convertirADTO).toList();
    }
}
