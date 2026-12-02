package com.ipn.mx.catalogo.mediocontacto.mapper;

import com.ipn.mx.catalogo.mediocontacto.domain.MedioContacto;
import com.ipn.mx.catalogo.mediocontacto.dto.CreateOrUpdateMedioContactoDTO;
import com.ipn.mx.catalogo.mediocontacto.dto.MedioContactoDTO;
import com.ipn.mx.utilerias.TextoUtil;

import java.util.List;

public final class MedioContactoMapper {

    private MedioContactoMapper() {
    }

    public static MedioContactoDTO convertirADTO(MedioContacto e) {
        if (e == null) {
            return null;
        }
        return new MedioContactoDTO(e.getIdMedioContacto(), e.getNombre());
    }

    public static MedioContacto convertirAEntity(CreateOrUpdateMedioContactoDTO dto) {
        if (dto == null) {
            return null;
        }
        return MedioContacto.builder()
                .nombre(TextoUtil.limpiar(dto.nombre()))
                .activo(true)
                .build();
    }

    public static void actualizarAPartirDeDTO(MedioContacto e, CreateOrUpdateMedioContactoDTO dto) {
        if (e == null || dto == null) {
            return;
        }
        e.setNombre(TextoUtil.limpiar(dto.nombre()));
    }

    public static List<MedioContactoDTO> convertirAListaDTO(List<MedioContacto> entidades) {
        if (entidades == null) {
            return List.of();
        }
        return entidades.stream().map(MedioContactoMapper::convertirADTO).toList();
    }
}
