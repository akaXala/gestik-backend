package com.ipn.mx.cliente.repository;

import com.ipn.mx.cliente.domain.Direccion;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DireccionRepository extends JpaRepository<Direccion, Integer> {

    List<Direccion> findByClienteIdClienteAndActivoDireccionTrue(Integer idCliente, Sort sort);

    /** Busca la dirección solo entre las de su dueño. */
    Optional<Direccion> findByIdDireccionAndClienteIdCliente(Integer idDireccion, Integer idCliente);
}
