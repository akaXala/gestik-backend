package com.ipn.mx.catalogo.metodopago.service;

import com.ipn.mx.catalogo.metodopago.dto.CreateOrUpdateMetodoPagoDTO;
import com.ipn.mx.catalogo.metodopago.dto.MetodoPagoDTO;

import java.util.List;

/** Operaciones sobre el método de pago. */
public interface MetodoPagoService {

    /** Lista los registros activos. */
    List<MetodoPagoDTO> findAll();

    /** Busca por id; lanza {@code EntityNotFoundException} si no existe o está inactivo. */
    MetodoPagoDTO findById(Integer id);

    /** Crea el registro y devuelve el resultado con su id. Un nombre repetido termina en 409. */
    MetodoPagoDTO save(CreateOrUpdateMetodoPagoDTO dto);

    /** Actualiza el registro. */
    MetodoPagoDTO update(Integer id, CreateOrUpdateMetodoPagoDTO dto);

    /** Borrado lógico: marca el registro como inactivo. */
    void delete(Integer id);
}
