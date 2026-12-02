package com.ipn.mx.catalogo.disponibilidad.mapper;

import com.ipn.mx.catalogo.disponibilidad.domain.Disponibilidad;
import com.ipn.mx.catalogo.disponibilidad.dto.CreateOrUpdateDisponibilidadDTO;
import com.ipn.mx.catalogo.disponibilidad.dto.DisponibilidadDTO;
import com.ipn.mx.utilerias.TextoUtil;

import java.util.List;

public final class DisponibilidadMapper {

    private DisponibilidadMapper() {
    }

    public static DisponibilidadDTO convertirADTO(Disponibilidad e) {
        if (e == null) {
            return null;
        }
        return new DisponibilidadDTO(e.getIdDisponibilidad(), e.getNombre());
    }

    public static Disponibilidad convertirAEntity(CreateOrUpdateDisponibilidadDTO dto) {
        if (dto == null) {
            return null;
        }
        return Disponibilidad.builder()
                .nombre(TextoUtil.limpiar(dto.nombre()))
                .build();
    }

    public static void actualizarAPartirDeDTO(Disponibilidad e, CreateOrUpdateDisponibilidadDTO dto) {
        if (e == null || dto == null) {
            return;
        }
        e.setNombre(TextoUtil.limpiar(dto.nombre()));
    }

    public static List<DisponibilidadDTO> convertirAListaDTO(List<Disponibilidad> entidades) {
        if (entidades == null) {
            return List.of();
        }
        return entidades.stream().map(DisponibilidadMapper::convertirADTO).toList();
    }
}
