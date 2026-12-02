package com.ipn.mx.producto.mapper;

import com.ipn.mx.producto.domain.CategoriaProducto;
import com.ipn.mx.producto.dto.CreateOrUpdateCategoriaProductoDTO;
import com.ipn.mx.producto.dto.CategoriaProductoDTO;
import com.ipn.mx.utilerias.TextoUtil;

import java.util.List;

public final class CategoriaProductoMapper {

    private CategoriaProductoMapper() {
    }

    public static CategoriaProductoDTO convertirADTO(CategoriaProducto e) {
        if (e == null) {
            return null;
        }
        return new CategoriaProductoDTO(e.getIdCategoria(), e.getNombre());
    }

    public static CategoriaProducto convertirAEntity(CreateOrUpdateCategoriaProductoDTO dto) {
        if (dto == null) {
            return null;
        }
        return CategoriaProducto.builder()
                .nombre(TextoUtil.limpiar(dto.nombre()))
                .activoCategoria(true)
                .build();
    }

    public static void actualizarAPartirDeDTO(CategoriaProducto e, CreateOrUpdateCategoriaProductoDTO dto) {
        if (e == null || dto == null) {
            return;
        }
        e.setNombre(TextoUtil.limpiar(dto.nombre()));
    }

    public static List<CategoriaProductoDTO> convertirAListaDTO(List<CategoriaProducto> entidades) {
        if (entidades == null) {
            return List.of();
        }
        return entidades.stream().map(CategoriaProductoMapper::convertirADTO).toList();
    }
}
