package com.ipn.mx.empleado.repository;

import com.ipn.mx.empleado.domain.Empleado;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmpleadoRepository extends JpaRepository<Empleado, Integer> {

    @EntityGraph(attributePaths = {"sucursal", "usuario", "usuario.rol"})
    List<Empleado> findByActivoEmpleadoTrue(Sort sort);

    @EntityGraph(attributePaths = {"sucursal", "usuario", "usuario.rol"})
    List<Empleado> findByActivoEmpleadoFalse(Sort sort);

    /** El empleado (activo o no) ligado a ese usuario; la columna es única. */
    Optional<Empleado> findByUsuarioIdUsuario(Integer idUsuario);
}
