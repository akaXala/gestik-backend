package com.ipn.mx.cliente.repository;

import com.ipn.mx.cliente.domain.Cliente;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClienteRepository extends JpaRepository<Cliente, Integer> {

    List<Cliente> findByActivoClienteTrue(Sort sort);

    /** El teléfono no es único, por eso devuelve una lista. */
    List<Cliente> findByTelefonoAndActivoClienteTrue(String telefono, Sort sort);
}
