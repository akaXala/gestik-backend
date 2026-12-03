package com.ipn.mx.entrega.repository;

import com.ipn.mx.entrega.domain.FormatoEntrega;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FormatoEntregaRepository extends JpaRepository<FormatoEntrega, Integer> {

    // El detalle se carga por lotes (default_batch_fetch_size)
    @EntityGraph(attributePaths = {"cliente", "vendedor", "medioContacto", "sucursalSalida", "sucursalEntrega",
            "direccion", "metodoPago", "estatusPago"})
    List<FormatoEntrega> findByActivoEntregaTrue(Sort sort);
}
