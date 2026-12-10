package com.ipn.mx.cliente.mapper;

import com.ipn.mx.cliente.domain.Cliente;
import com.ipn.mx.cliente.domain.Direccion;
import com.ipn.mx.cliente.dto.CreateOrUpdateDireccionDTO;
import com.ipn.mx.cliente.dto.DireccionDTO;

import java.util.List;

public final class DireccionMapper {

    private DireccionMapper() {
    }

    /** Dirección en una sola línea, para las respuestas y los correos. */
    public static String textoDireccion(Direccion d) {
        return d.getDireccion() + ", Col. " + d.getColonia() + ", " + d.getCiudad() + ", C.P. " + d.getCp();
    }

    /** El mismo texto que {@link #textoDireccion(Direccion)}, a partir del DTO. */
    public static String textoDireccion(DireccionDTO d) {
        return d.direccion() + ", Col. " + d.colonia() + ", " + d.ciudad() + ", C.P. " + d.cp();
    }

    /** Debe llamarse dentro de la transacción: lee el id del cliente (relación LAZY). */
    public static DireccionDTO convertirADTO(Direccion e) {
        if (e == null) {
            return null;
        }
        Cliente cliente = e.getCliente();
        return new DireccionDTO(e.getIdDireccion(), e.getDireccion(), e.getColonia(), e.getCiudad(), e.getCp(),
                e.getReferencias(), cliente == null ? null : cliente.getIdCliente());
    }

    public static Direccion convertirAEntity(CreateOrUpdateDireccionDTO dto, Cliente cliente) {
        if (dto == null) {
            return null;
        }
        Direccion entidad = Direccion.builder().cliente(cliente).activoDireccion(true).build();
        actualizarAPartirDeDTO(entidad, dto);
        return entidad;
    }

    public static void actualizarAPartirDeDTO(Direccion e, CreateOrUpdateDireccionDTO dto) {
        if (e == null || dto == null) {
            return;
        }
        e.setDireccion(dto.direccion());
        e.setColonia(dto.colonia());
        e.setCiudad(dto.ciudad());
        e.setCp(dto.cp());
        e.setReferencias(dto.referencias());
    }

    public static List<DireccionDTO> convertirAListaDTO(List<Direccion> entidades) {
        if (entidades == null) {
            return List.of();
        }
        return entidades.stream().map(DireccionMapper::convertirADTO).toList();
    }
}
