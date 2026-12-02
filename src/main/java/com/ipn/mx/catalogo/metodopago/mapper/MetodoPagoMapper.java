package com.ipn.mx.catalogo.metodopago.mapper;

import com.ipn.mx.catalogo.metodopago.domain.MetodoPago;
import com.ipn.mx.catalogo.metodopago.dto.CreateOrUpdateMetodoPagoDTO;
import com.ipn.mx.catalogo.metodopago.dto.MetodoPagoDTO;
import com.ipn.mx.utilerias.TextoUtil;

import java.util.List;

public final class MetodoPagoMapper {

    private MetodoPagoMapper() {
    }

    public static MetodoPagoDTO convertirADTO(MetodoPago e) {
        if (e == null) {
            return null;
        }
        return new MetodoPagoDTO(e.getIdMetodo(), e.getTipo());
    }

    public static MetodoPago convertirAEntity(CreateOrUpdateMetodoPagoDTO dto) {
        if (dto == null) {
            return null;
        }
        return MetodoPago.builder()
                .tipo(TextoUtil.limpiar(dto.tipo()))
                .activoMetodo(true)
                .build();
    }

    public static void actualizarAPartirDeDTO(MetodoPago e, CreateOrUpdateMetodoPagoDTO dto) {
        if (e == null || dto == null) {
            return;
        }
        e.setTipo(TextoUtil.limpiar(dto.tipo()));
    }

    public static List<MetodoPagoDTO> convertirAListaDTO(List<MetodoPago> entidades) {
        if (entidades == null) {
            return List.of();
        }
        return entidades.stream().map(MetodoPagoMapper::convertirADTO).toList();
    }
}
