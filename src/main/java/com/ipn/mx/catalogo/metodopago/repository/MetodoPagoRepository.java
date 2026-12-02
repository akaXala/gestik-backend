package com.ipn.mx.catalogo.metodopago.repository;

import com.ipn.mx.catalogo.metodopago.domain.MetodoPago;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MetodoPagoRepository extends JpaRepository<MetodoPago, Integer> {

    List<MetodoPago> findByActivoMetodoTrue(Sort sort);
}
