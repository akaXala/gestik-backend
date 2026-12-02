package com.ipn.mx.catalogo.sucursal.repository;

import com.ipn.mx.catalogo.sucursal.domain.Sucursal;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SucursalRepository extends JpaRepository<Sucursal, Integer> {

    List<Sucursal> findByActivoSucursalTrue(Sort sort);
}
