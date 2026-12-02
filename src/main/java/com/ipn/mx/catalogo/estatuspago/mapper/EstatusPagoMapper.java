package com.ipn.mx.catalogo.estatuspago.mapper;

import com.ipn.mx.catalogo.estatuspago.domain.EstatusPago;
import com.ipn.mx.catalogo.estatuspago.dto.CreateOrUpdateEstatusPagoDTO;
import com.ipn.mx.catalogo.estatuspago.dto.EstatusPagoDTO;
import com.ipn.mx.utilerias.TextoUtil;

import java.util.List;

public final class EstatusPagoMapper {

    private EstatusPagoMapper() {
    }

    public static EstatusPagoDTO convertirADTO(EstatusPago e) {
        if (e == null) {
            return null;
        }
        return new EstatusPagoDTO(e.getIdEstatusPago(), e.getNombre());
    }

    public static EstatusPago convertirAEntity(CreateOrUpdateEstatusPagoDTO dto) {
        if (dto == null) {
            return null;
        }
        return EstatusPago.builder()
                .nombre(TextoUtil.limpiar(dto.nombre()))
                .build();
    }

    public static void actualizarAPartirDeDTO(EstatusPago e, CreateOrUpdateEstatusPagoDTO dto) {
        if (e == null || dto == null) {
            return;
        }
        e.setNombre(TextoUtil.limpiar(dto.nombre()));
    }

    public static List<EstatusPagoDTO> convertirAListaDTO(List<EstatusPago> entidades) {
        if (entidades == null) {
            return List.of();
        }
        return entidades.stream().map(EstatusPagoMapper::convertirADTO).toList();
    }
}
