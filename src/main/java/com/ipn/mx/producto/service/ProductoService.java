package com.ipn.mx.producto.service;

import com.ipn.mx.producto.dto.CreateOrUpdateProductoDTO;
import com.ipn.mx.producto.dto.ProductoDTO;

import java.util.List;

/** Operaciones sobre el catálogo de productos. */
public interface ProductoService {

    /**
     * Lista los productos activos, ordenados por id.
     *
     * @param idCategoria si no es {@code null}, solo los de esa categoría; si la categoría no existe o está
     *                    inactiva lanza {@code EntityNotFoundException}
     */
    List<ProductoDTO> findAll(Integer idCategoria);

    /** Busca por id; lanza {@code EntityNotFoundException} si no existe o está inactivo. */
    ProductoDTO findById(Integer id);

    /** Crea el producto. La categoría debe estar activa ({@code ReglaNegocioException} si no) y el nombre no repetirse (409). */
    ProductoDTO save(CreateOrUpdateProductoDTO dto);

    /** Actualiza nombre, precio y categoría, con las mismas reglas que {@link #save}. */
    ProductoDTO update(Integer id, CreateOrUpdateProductoDTO dto);

    /** Borrado lógico: marca el producto como inactivo. */
    void delete(Integer id);

    /** Lista los productos dados de baja, ordenados por id. */
    List<ProductoDTO> findInactivos();

    /** Deshace la baja. Su categoría debe estar activa ({@code ReglaNegocioException} si no). */
    ProductoDTO reactivar(Integer id);
}
