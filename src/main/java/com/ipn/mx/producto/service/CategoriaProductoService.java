package com.ipn.mx.producto.service;

import com.ipn.mx.producto.dto.CreateOrUpdateCategoriaProductoDTO;
import com.ipn.mx.producto.dto.CategoriaProductoDTO;

import java.util.List;

/** Operaciones sobre la categoría. */
public interface CategoriaProductoService {

    /** Lista los registros activos. */
    List<CategoriaProductoDTO> findAll();

    /** Busca por id; lanza {@code EntityNotFoundException} si no existe o está inactivo. */
    CategoriaProductoDTO findById(Integer id);

    /** Crea el registro y devuelve el resultado con su id. Un nombre repetido termina en 409. */
    CategoriaProductoDTO save(CreateOrUpdateCategoriaProductoDTO dto);

    /** Actualiza el registro. */
    CategoriaProductoDTO update(Integer id, CreateOrUpdateCategoriaProductoDTO dto);

    /** Borrado lógico: marca el registro como inactivo. */
    void delete(Integer id);
}
