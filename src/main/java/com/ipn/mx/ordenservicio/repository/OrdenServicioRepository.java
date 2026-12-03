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
}
