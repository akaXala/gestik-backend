package com.ipn.mx.catalogo.rol.repository;

import com.ipn.mx.catalogo.rol.domain.Rol;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RolRepository extends JpaRepository<Rol, Integer> {

    List<Rol> findByActivoRolTrue(Sort sort);
}
