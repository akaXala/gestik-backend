package com.ipn.mx.catalogo.disponibilidad.repository;

import com.ipn.mx.catalogo.disponibilidad.domain.Disponibilidad;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DisponibilidadRepository extends JpaRepository<Disponibilidad, Integer> {
}
