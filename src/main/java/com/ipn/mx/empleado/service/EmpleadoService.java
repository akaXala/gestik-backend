package com.ipn.mx.empleado.service;

import com.ipn.mx.empleado.dto.CreateOrUpdateEmpleadoDTO;
import com.ipn.mx.empleado.dto.EmpleadoDTO;

import java.util.List;

/** Administración de empleados. La baja es lógica. */
public interface EmpleadoService {

    List<EmpleadoDTO> findAll();

    EmpleadoDTO findById(Integer id);

    EmpleadoDTO save(CreateOrUpdateEmpleadoDTO dto);

    EmpleadoDTO update(Integer id, CreateOrUpdateEmpleadoDTO dto);

    /** Da de baja al empleado y, si tiene, también a su usuario. */
    void delete(Integer id);

    /** Lista los empleados dados de baja, ordenados por id. */
    List<EmpleadoDTO> findInactivos();

    /** Deshace la baja del empleado y de su usuario. Su sucursal debe estar activa. */
    EmpleadoDTO reactivar(Integer id);
}
