package com.ipn.mx.usuario.service;

import com.ipn.mx.usuario.dto.CreateUsuarioDTO;
import com.ipn.mx.usuario.dto.DisponibilidadDTO;
import com.ipn.mx.usuario.dto.UpdateUsuarioDTO;
import com.ipn.mx.usuario.dto.UsuarioDTO;

import java.util.List;

/** Cuentas de usuario. Las contraseñas se guardan como hash BCrypt y la baja es lógica. */
public interface UsuarioService {

    List<UsuarioDTO> findAll();

    UsuarioDTO findById(Integer id);

    /** Datos del usuario con sesión iniciada. */
    UsuarioDTO findByNombre(String nombreUsuario);

    /** Si el nombre no lo usa ningún usuario, activo o dado de baja. Vacío: {@code ReglaNegocioException}. */
    DisponibilidadDTO disponible(String nombreUsuario);

    UsuarioDTO save(CreateUsuarioDTO dto);

    /** Sin contraseña en {@code dto} se conserva la actual. */
    UsuarioDTO update(Integer id, UpdateUsuarioDTO dto);

    /** Da de baja al usuario y lo desliga de su empleado. */
    void delete(Integer id);
}
