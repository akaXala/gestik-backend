package com.ipn.mx.ordenservicio.service;

import com.ipn.mx.ordenservicio.dto.AsignarTecnicosDTO;
import com.ipn.mx.ordenservicio.dto.CreateOrUpdateOrdenServicioDTO;
import com.ipn.mx.ordenservicio.dto.OrdenServicioDTO;

import java.util.List;

/** Folios de instalación. Las pantallas, materiales y soportes se manejan siempre a través de la orden. */
public interface OrdenServicioService {

    /** Órdenes activas ordenadas por id. */
    List<OrdenServicioDTO> findAll();

    /** RF-17-02: folios dados de baja, del más reciente al más antiguo (por id). */
    List<OrdenServicioDTO> findCanceladas();

    OrdenServicioDTO findById(Integer id);

    /** Crea la orden; devuelve el folio y los totales que calculó la BD. */
    OrdenServicioDTO save(CreateOrUpdateOrdenServicioDTO dto);

    /** Reemplaza la cabecera y las tres listas; no toca folio, fecha de creación ni técnicos. */
    OrdenServicioDTO update(Integer id, CreateOrUpdateOrdenServicioDTO dto);

    /** Reemplaza la lista completa de técnicos; los ids repetidos cuentan una vez. */
    OrdenServicioDTO asignarTecnicos(Integer id, AsignarTecnicosDTO dto);

    /** Borrado lógico. */
    void delete(Integer id);
}
