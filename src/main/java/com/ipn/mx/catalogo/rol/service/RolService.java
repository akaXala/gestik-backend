package com.ipn.mx.catalogo.rol.service;

import com.ipn.mx.catalogo.rol.dto.CreateOrUpdateRolDTO;
import com.ipn.mx.catalogo.rol.dto.RolDTO;

import java.util.List;

/** Operaciones sobre el rol. */
public interface RolService {

    /** Lista los registros activos. */
    List<RolDTO> findAll();

    /** Busca por id; lanza {@code EntityNotFoundException} si no existe o está inactivo. */
    RolDTO findById(Integer id);

    /** Crea el registro y devuelve el resultado con su id. Un nombre repetido termina en 409. */
    RolDTO save(CreateOrUpdateRolDTO dto);

    /** Actualiza el registro. */
    RolDTO update(Integer id, CreateOrUpdateRolDTO dto);

    /** Borrado lógico: marca el registro como inactivo. */
    void delete(Integer id);
}
