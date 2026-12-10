package com.ipn.mx.historial.repository;

import com.ipn.mx.historial.domain.HistorialFolio;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HistorialFolioRepository extends JpaRepository<HistorialFolio, Integer> {

    /** Historial de una orden, de la entrada más reciente a la más antigua. */
    @EntityGraph(attributePaths = "usuario")
    List<HistorialFolio> findByIdOrdenOrderByFechaDescIdHistorialDesc(Integer idOrden);

    /** Historial de una entrega, de la entrada más reciente a la más antigua. */
    @EntityGraph(attributePaths = "usuario")
    List<HistorialFolio> findByIdEntregaOrderByFechaDescIdHistorialDesc(Integer idEntrega);
}
