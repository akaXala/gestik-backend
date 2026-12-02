package com.ipn.mx.producto.mapper;

import com.ipn.mx.producto.domain.CategoriaProducto;
import com.ipn.mx.producto.domain.Producto;
import com.ipn.mx.producto.dto.CreateOrUpdateProductoDTO;
import com.ipn.mx.producto.dto.ProductoDTO;
import com.ipn.mx.utilerias.TextoUtil;

import java.math.BigDecimal;
import java.util.List;

public final class ProductoMapper {

    private ProductoMapper() {
    }

    /** Debe llamarse dentro de la transacción: lee el nombre de la categoría (relación LAZY). */
    public static ProductoDTO convertirADTO(Producto e) {
        if (e == null) {
            return null;
        }
        CategoriaProducto categoria = e.getCategoria();
        return new ProductoDTO(e.getIdProducto(), e.getNombre(), e.getPrecio(),
                categoria == null ? null : categoria.getIdCategoria(),
                categoria == null ? null : categoria.getNombre());
    }

    public static Producto convertirAEntity(CreateOrUpdateProductoDTO dto, CategoriaProducto categoria) {
        if (dto == null) {
            return null;
        }
        return Producto.builder()
                .nombre(TextoUtil.limpiar(dto.nombre()))
                .precio(aDosDecimales(dto.precio()))
                .activoProducto(true)
                .categoria(categoria)
                .build();
    }

    public static void actualizarAPartirDeDTO(Producto e, CreateOrUpdateProductoDTO dto, CategoriaProducto categoria) {
        if (e == null || dto == null) {
            return;
        }
        e.setNombre(TextoUtil.limpiar(dto.nombre()));
        e.setPrecio(aDosDecimales(dto.precio()));
        e.setCategoria(categoria);
    }

    public static List<ProductoDTO> convertirAListaDTO(List<Producto> entidades) {
        if (entidades == null) {
            return List.of();
        }
        return entidades.stream().map(ProductoMapper::convertirADTO).toList();
    }

    // @Digits ya garantiza máximo 2 decimales, así que no se pierde ninguno; así 100 se devuelve como 100.00
    private static BigDecimal aDosDecimales(BigDecimal precio) {
        return precio == null ? null : precio.setScale(2);
    }
}
