package com.ipn.mx.producto.repository;

import com.ipn.mx.producto.domain.CategoriaProducto;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoriaProductoRepository extends JpaRepository<CategoriaProducto, Integer> {

    List<CategoriaProducto> findByActivoCategoriaTrue(Sort sort);
}
