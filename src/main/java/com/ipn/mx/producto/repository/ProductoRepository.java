package com.ipn.mx.producto.repository;

import com.ipn.mx.producto.domain.Producto;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    // La categoría se trae en la misma consulta: open-in-view está apagado y el DTO lleva su nombre
    @EntityGraph(attributePaths = "categoria")
    List<Producto> findByActivoProductoTrue(Sort sort);

    @EntityGraph(attributePaths = "categoria")
    List<Producto> findByActivoProductoFalse(Sort sort);

    @EntityGraph(attributePaths = "categoria")
    List<Producto> findByCategoriaIdCategoriaAndActivoProductoTrue(Integer idCategoria, Sort sort);

    /** Productos activos de una categoría; sirve para impedir su baja mientras tenga alguno. */
    long countByCategoriaIdCategoriaAndActivoProductoTrue(Integer idCategoria);
}
