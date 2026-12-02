package com.ipn.mx.cliente.service;

import com.ipn.mx.cliente.dto.CreateOrUpdateDireccionDTO;
import com.ipn.mx.cliente.dto.DireccionDTO;

import java.util.List;

/**
 * Direcciones de un cliente. Todas las operaciones exigen un cliente activo y solo alcanzan
 * sus propias direcciones. La baja es lógica.
 */
public interface DireccionService {

    List<DireccionDTO> findAll(Integer idCliente);

    DireccionDTO findById(Integer idCliente, Integer idDireccion);

    DireccionDTO save(Integer idCliente, CreateOrUpdateDireccionDTO dto);

    DireccionDTO update(Integer idCliente, Integer idDireccion, CreateOrUpdateDireccionDTO dto);

    void delete(Integer idCliente, Integer idDireccion);
}
