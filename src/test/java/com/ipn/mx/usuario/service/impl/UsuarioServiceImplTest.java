package com.ipn.mx.usuario.service.impl;

import com.ipn.mx.catalogo.rol.domain.Rol;
import com.ipn.mx.catalogo.rol.repository.RolRepository;
import com.ipn.mx.empleado.repository.EmpleadoRepository;
import com.ipn.mx.usuario.domain.Usuario;
import com.ipn.mx.usuario.dto.CreateUsuarioDTO;
import com.ipn.mx.usuario.dto.UpdateUsuarioDTO;
import com.ipn.mx.usuario.repository.UsuarioRepository;
import com.ipn.mx.utilerias.exception.ReglaNegocioException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UsuarioServiceImplTest {

    private final PasswordEncoder encoder = new BCryptPasswordEncoder();
    private UsuarioRepository repository;
    private UsuarioServiceImpl servicio;
    private final Rol rol = Rol.builder().idRol(3).nombreRol("Vendedor").activoRol(true).build();

    @BeforeEach
    void preparar() {
        repository = mock(UsuarioRepository.class);
        RolRepository roles = mock(RolRepository.class);
        when(roles.findById(3)).thenReturn(Optional.of(rol));
        when(repository.saveAndFlush(any(Usuario.class))).thenAnswer(i -> i.getArgument(0));
        servicio = new UsuarioServiceImpl(repository, roles, mock(EmpleadoRepository.class), encoder);
    }

    @Test
    void guardaLaContrasenaCifrada() {
        servicio.save(new CreateUsuarioDTO("cgarcia", " con espacios ", 3));

        ArgumentCaptor<Usuario> guardado = ArgumentCaptor.forClass(Usuario.class);
        verify(repository).saveAndFlush(guardado.capture());
        assertTrue(encoder.matches(" con espacios ", guardado.getValue().getPasswordHash()));
    }

    @Test
    void actualizarSinContrasenaConservaElHash() {
        Usuario actual = Usuario.builder().idUsuario(1).nombreUsuario("a").passwordHash("hash-previo")
                .rol(rol).activoUsuario(true).build();
        when(repository.findById(1)).thenReturn(Optional.of(actual));

        servicio.update(1, new UpdateUsuarioDTO("cgarcia", null, 3));
        assertEquals("hash-previo", actual.getPasswordHash());

        servicio.update(1, new UpdateUsuarioDTO("cgarcia", "ClaveNueva2026", 3));
        assertTrue(encoder.matches("ClaveNueva2026", actual.getPasswordHash()));
    }

    @Test
    void rechazaUnaContrasenaDeMasDe72Bytes() {
        // 40 caracteres, pero 80 bytes en UTF-8
        CreateUsuarioDTO dto = new CreateUsuarioDTO("cgarcia", "ñ".repeat(40), 3);

        assertThrows(ReglaNegocioException.class, () -> servicio.save(dto));
        verify(repository, never()).saveAndFlush(any(Usuario.class));
    }

    @Test
    void unNombreUsadoNoEstaDisponibleYUnoVacioSeRechaza() {
        when(repository.existsByNombreUsuario("jperezp")).thenReturn(true);

        assertFalse(servicio.disponible("jperezp").disponible());
        assertTrue(servicio.disponible("nuevo").disponible());
        assertThrows(ReglaNegocioException.class, () -> servicio.disponible(" "));
        assertThrows(ReglaNegocioException.class, () -> servicio.disponible(null));
    }
}
