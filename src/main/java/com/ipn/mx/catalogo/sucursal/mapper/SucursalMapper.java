package com.ipn.mx.catalogo.sucursal.mapper;

import com.ipn.mx.catalogo.sucursal.domain.Sucursal;
import com.ipn.mx.catalogo.sucursal.dto.CreateSucursalDTO;
import com.ipn.mx.catalogo.sucursal.dto.UpdateSucursalDTO;
import com.ipn.mx.catalogo.sucursal.dto.SucursalDTO;
import com.ipn.mx.utilerias.TextoUtil;

import java.util.List;

public final class SucursalMapper {

    private SucursalMapper() {
    }

    public static SucursalDTO convertirADTO(Sucursal e) {
        if (e == null) {
            return null;
        }
        return new SucursalDTO(e.getIdSucursal(), e.getNombre(), e.getPrefijoFolio(), e.getFolioUltimo());
    }

    public static Sucursal convertirAEntity(CreateSucursalDTO dto) {
        if (dto == null) {
            return null;
        }
        return Sucursal.builder()
                .nombre(TextoUtil.limpiar(dto.nombre()))
                .prefijoFolio(TextoUtil.limpiar(dto.prefijoFolio()))
                .activoSucursal(true)
                .build();
    }

    public static void actualizarAPartirDeDTO(Sucursal e, UpdateSucursalDTO dto) {
        if (e == null || dto == null) {
            return;
        }
        e.setNombre(TextoUtil.limpiar(dto.nombre()));
    }

    public static List<SucursalDTO> convertirAListaDTO(List<Sucursal> entidades) {
        if (entidades == null) {
            return List.of();
        }
        return entidades.stream().map(SucursalMapper::convertirADTO).toList();
    }
}
