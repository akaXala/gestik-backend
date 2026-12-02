package com.ipn.mx.catalogo.mediocontacto.service;

import com.ipn.mx.catalogo.mediocontacto.dto.CreateOrUpdateMedioContactoDTO;
import com.ipn.mx.catalogo.mediocontacto.dto.MedioContactoDTO;

import java.util.List;

/** Operaciones sobre el medio de contacto. */
public interface MedioContactoService {

    /** Lista los registros activos. */
    List<MedioContactoDTO> findAll();

    /** Busca por id; lanza {@code EntityNotFoundException} si no existe o está inactivo. */
    MedioContactoDTO findById(Integer id);

    /** Crea el registro y devuelve el resultado con su id. Un nombre repetido termina en 409. */
    MedioContactoDTO save(CreateOrUpdateMedioContactoDTO dto);

    /** Actualiza el registro. */
    MedioContactoDTO update(Integer id, CreateOrUpdateMedioContactoDTO dto);

    /** Borrado lógico: marca el registro como inactivo. */
    void delete(Integer id);
}
