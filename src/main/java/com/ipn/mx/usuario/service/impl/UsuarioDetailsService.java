package com.ipn.mx.usuario.service.impl;

import com.ipn.mx.usuario.domain.Usuario;
import com.ipn.mx.usuario.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Carga de la BD al usuario que intenta autenticarse; la autoridad es el nombre de su rol. */
@Service
@RequiredArgsConstructor
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository repository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String nombreUsuario) {
        Usuario usuario = repository.findByNombreUsuario(nombreUsuario)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
        return User.withUsername(usuario.getNombreUsuario())
                .password(usuario.getPasswordHash())
                .authorities(usuario.getRol().getNombreRol())
                // RN-11-01: ni el usuario ni su rol pueden estar dados de baja
                .disabled(!usuario.getActivoUsuario() || !usuario.getRol().getActivoRol())
                .build();
    }
}
