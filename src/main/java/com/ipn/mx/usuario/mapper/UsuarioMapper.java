package com.ipn.mx.usuario.mapper;

import com.ipn.mx.catalogo.rol.domain.Rol;
import com.ipn.mx.usuario.domain.Usuario;
import com.ipn.mx.usuario.dto.UsuarioDTO;

import java.util.List;

public final class UsuarioMapper {

    private UsuarioMapper() {
    }

    /** Debe llamarse dentro de la transacción: lee el nombre del rol (relación LAZY). */
    public static UsuarioDTO convertirADTO(Usuario e) {
        if (e == null) {
            return null;
        }
        Rol rol = e.getRol();
        return new UsuarioDTO(e.getIdUsuario(), e.getNombreUsuario(),
                rol == null ? null : rol.getIdRol(),
                rol == null ? null : rol.getNombreRol());
    }

    /** Recibe la contraseña ya cifrada: el mapper no conoce la original. */
    public static Usuario convertirAEntity(String nombreUsuario, String passwordHash, Rol rol) {
        return Usuario.builder()
                .nombreUsuario(nombreUsuario)
                .passwordHash(passwordHash)
                .rol(rol)
                .activoUsuario(true)
                .build();
    }

    public static List<UsuarioDTO> convertirAListaDTO(List<Usuario> entidades) {
        if (entidades == null) {
            return List.of();
        }
        return entidades.stream().map(UsuarioMapper::convertirADTO).toList();
    }
}
