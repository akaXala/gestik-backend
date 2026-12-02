package com.ipn.mx.catalogo.disponibilidad.service;

import com.ipn.mx.catalogo.disponibilidad.dto.CreateOrUpdateDisponibilidadDTO;
import com.ipn.mx.catalogo.disponibilidad.dto.DisponibilidadDTO;

import java.util.List;

/** Operaciones sobre la disponibilidad. */
public interface DisponibilidadService {

    /** Lista los registros existentes. */
    List<DisponibilidadDTO> findAll();

    /** Busca por id; lanza {@code EntityNotFoundException} si no existe. */
    DisponibilidadDTO findById(Integer id);

    /** Crea el registro y devuelve el resultado con su id. Un nombre repetido termina en 409. */
    DisponibilidadDTO save(CreateOrUpdateDisponibilidadDTO dto);

    /** Actualiza el registro. */
    DisponibilidadDTO update(Integer id, CreateOrUpdateDisponibilidadDTO dto);

    /** Borra la fila; si otra tabla la usa, la FK lo impide y el handler global responde 409. */
    void delete(Integer id);
}
