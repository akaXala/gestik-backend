package com.ipn.mx.historial.service;

import com.ipn.mx.historial.dto.CambioDTO;
import com.ipn.mx.historial.dto.HistorialDTO;

import java.util.List;

/** Registro y consulta del historial de cambios de los folios (spec 16). */
public interface HistorialService {

    /**
     * Anota una acción sobre una orden con el usuario de la petición. Salvo la creación,
     * no anota nada si no hubo cambios (RN-16-03). Usa la transacción de quien llama (RN-16-05).
     */
    void registrarOrden(Integer idOrden, String accion, List<CambioDTO> cambios);

    /** Igual que {@link #registrarOrden}, para una entrega. */
    void registrarEntrega(Integer idEntrega, String accion, List<CambioDTO> cambios);

    /** Anota la corrección de un cliente en cada uno de sus folios activos (RF-16-04). */
    void registrarCliente(Integer idCliente, List<CambioDTO> cambios);

    /** Anota el cambio de una dirección en cada folio activo que la usa (RF-16-05). */
    void registrarDireccion(Integer idDireccion, List<CambioDTO> cambios);

    /** Historial de una orden activa, de la entrada más reciente a la más antigua; 404 si no existe. */
    List<HistorialDTO> findByOrden(Integer idOrden);

    /** Historial de una entrega activa, de la entrada más reciente a la más antigua; 404 si no existe. */
    List<HistorialDTO> findByEntrega(Integer idEntrega);
}
