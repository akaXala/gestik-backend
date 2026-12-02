package com.ipn.mx.cliente.mapper;

import com.ipn.mx.cliente.domain.Cliente;
import com.ipn.mx.cliente.dto.ClienteDTO;
import com.ipn.mx.cliente.dto.CreateOrUpdateClienteDTO;

import java.util.List;

public final class ClienteMapper {

    private ClienteMapper() {
    }

    public static ClienteDTO convertirADTO(Cliente e) {
        if (e == null) {
            return null;
        }
        return new ClienteDTO(e.getIdCliente(), e.getNombre(), e.getEmpresa(), e.getTelefono(), e.getCorreo());
    }

    public static Cliente convertirAEntity(CreateOrUpdateClienteDTO dto) {
        if (dto == null) {
            return null;
        }
        Cliente entidad = Cliente.builder().activoCliente(true).build();
        actualizarAPartirDeDTO(entidad, dto);
        return entidad;
    }

    public static void actualizarAPartirDeDTO(Cliente e, CreateOrUpdateClienteDTO dto) {
        if (e == null || dto == null) {
            return;
        }
        e.setNombre(dto.nombre());
        e.setEmpresa(dto.empresa());
        e.setTelefono(dto.telefono());
        e.setCorreo(dto.correo());
    }

    public static List<ClienteDTO> convertirAListaDTO(List<Cliente> entidades) {
        if (entidades == null) {
            return List.of();
        }
        return entidades.stream().map(ClienteMapper::convertirADTO).toList();
    }
}
