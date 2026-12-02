package com.ipn.mx.cliente.service;

import com.ipn.mx.cliente.dto.ClienteDTO;
import com.ipn.mx.cliente.dto.CreateOrUpdateClienteDTO;

import java.util.List;

/** Administración de clientes. La baja es lógica. */
public interface ClienteService {

    /** Clientes activos; con {@code telefono} (10 dígitos) solo los que lo tienen. */
    List<ClienteDTO> findAll(String telefono);

    ClienteDTO findById(Integer id);

    ClienteDTO save(CreateOrUpdateClienteDTO dto);

    ClienteDTO update(Integer id, CreateOrUpdateClienteDTO dto);

    void delete(Integer id);
}
