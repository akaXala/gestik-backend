package com.ipn.mx.catalogo.sucursal.service;

import com.ipn.mx.catalogo.sucursal.dto.CreateSucursalDTO;
import com.ipn.mx.catalogo.sucursal.dto.UpdateSucursalDTO;
import com.ipn.mx.catalogo.sucursal.dto.SucursalDTO;

import java.util.List;

/** Operaciones sobre la sucursal. */
public interface SucursalService {

    /** Lista los registros activos. */
    List<SucursalDTO> findAll();

    /** Busca por id; lanza {@code EntityNotFoundException} si no existe o está inactivo. */
    SucursalDTO findById(Integer id);

    /** Crea el registro y devuelve el resultado con su id. Un nombre repetido termina en 409. */
    SucursalDTO save(CreateSucursalDTO dto);

    /** Actualiza el registro. */
    SucursalDTO update(Integer id, UpdateSucursalDTO dto);

    /** Borrado lógico: marca el registro como inactivo. */
    void delete(Integer id);
}
