package com.ipn.mx.ordenservicio.repository;

import com.ipn.mx.ordenservicio.domain.OrdenServicio;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrdenServicioRepository extends JpaRepository<OrdenServicio, Integer> {

    // Solo las relaciones a uno: las listas se cargan por lotes (default_batch_fetch_size)
    @EntityGraph(attributePaths = {"cliente", "direccion", "medioContacto", "empleado", "estatusPago",
            "metodoPago", "disponibilidad"})
    List<OrdenServicio> findByActivoOrdenTrue(Sort sort);

    /** RF-17-02: folios dados de baja, con las mismas relaciones que el listado. */
    @EntityGraph(attributePaths = {"cliente", "direccion", "medioContacto", "empleado", "estatusPago",
            "metodoPago", "disponibilidad"})
    List<OrdenServicio> findByActivoOrdenFalse(Sort sort);

    /** Folios activos de un cliente (historial, RF-16-04). */
    List<OrdenServicio> findByClienteIdClienteAndActivoOrdenTrue(Integer idCliente);

    /** Folios activos que usan una dirección (historial, RF-16-05). */
    List<OrdenServicio> findByDireccionIdDireccionAndActivoOrdenTrue(Integer idDireccion);
}
