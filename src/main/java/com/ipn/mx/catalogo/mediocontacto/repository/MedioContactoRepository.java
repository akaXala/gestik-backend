package com.ipn.mx.catalogo.mediocontacto.repository;

import com.ipn.mx.catalogo.mediocontacto.domain.MedioContacto;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MedioContactoRepository extends JpaRepository<MedioContacto, Integer> {

    List<MedioContacto> findByActivoTrue(Sort sort);
}
