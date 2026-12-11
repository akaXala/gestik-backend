package com.ipn.mx.entrega.service;

import com.ipn.mx.entrega.dto.CreateOrUpdateEntregaDTO;
import com.ipn.mx.entrega.dto.EntregaDTO;

import java.util.List;

/** Formatos de entrega. El detalle se maneja siempre a través de la entrega. */
public interface EntregaService {

    /** Entregas activas ordenadas por id. */
    List<EntregaDTO> findAll();

    /** RF-17-02: folios dados de baja, del más reciente al más antiguo (por id). */
    List<EntregaDTO> findCanceladas();

    EntregaDTO findById(Integer id);

    /** Crea la entrega: calcula IVA y total; la BD pone folio y subtotal. */
    EntregaDTO save(CreateOrUpdateEntregaDTO dto);

    /** Reemplaza cabecera y detalle; folio y fecha no cambian. */
    EntregaDTO update(Integer id, CreateOrUpdateEntregaDTO dto);

    /** Borrado lógico. */
    void delete(Integer id);
}
