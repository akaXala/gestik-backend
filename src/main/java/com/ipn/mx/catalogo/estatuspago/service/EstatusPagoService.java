package com.ipn.mx.catalogo.estatuspago.service;

import com.ipn.mx.catalogo.estatuspago.dto.CreateOrUpdateEstatusPagoDTO;
import com.ipn.mx.catalogo.estatuspago.dto.EstatusPagoDTO;

import java.util.List;

/** Operaciones sobre el estatus de pago. */
public interface EstatusPagoService {

    /** Lista los registros existentes. */
    List<EstatusPagoDTO> findAll();

    /** Busca por id; lanza {@code EntityNotFoundException} si no existe. */
    EstatusPagoDTO findById(Integer id);

    /** Crea el registro y devuelve el resultado con su id. Un nombre repetido termina en 409. */
    EstatusPagoDTO save(CreateOrUpdateEstatusPagoDTO dto);

    /** Actualiza el registro. */
    EstatusPagoDTO update(Integer id, CreateOrUpdateEstatusPagoDTO dto);

    /** Borra la fila; si otra tabla la usa, la FK lo impide y el handler global responde 409. */
    void delete(Integer id);
}
