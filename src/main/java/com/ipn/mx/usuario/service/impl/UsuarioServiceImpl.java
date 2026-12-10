package com.ipn.mx.usuario.service.impl;

import com.ipn.mx.catalogo.rol.domain.Rol;
import com.ipn.mx.catalogo.rol.repository.RolRepository;
import com.ipn.mx.empleado.repository.EmpleadoRepository;
import com.ipn.mx.usuario.domain.Usuario;
import com.ipn.mx.usuario.dto.CreateUsuarioDTO;
import com.ipn.mx.usuario.dto.DisponibilidadDTO;
import com.ipn.mx.usuario.dto.UpdateUsuarioDTO;
import com.ipn.mx.usuario.dto.UsuarioDTO;
import com.ipn.mx.usuario.mapper.UsuarioMapper;
import com.ipn.mx.usuario.repository.UsuarioRepository;
import com.ipn.mx.usuario.service.UsuarioService;
import com.ipn.mx.utilerias.exception.ReglaNegocioException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioServiceImpl implements UsuarioService {

    private static final Sort POR_ID = Sort.by("idUsuario");
    private static final int MAX_BYTES_BCRYPT = 72;

    private final UsuarioRepository repository;
    private final RolRepository rolRepository;
    private final EmpleadoRepository empleadoRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioDTO> findAll() {
        return UsuarioMapper.convertirAListaDTO(repository.findByActivoUsuarioTrue(POR_ID));
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioDTO findById(Integer id) {
        return UsuarioMapper.convertirADTO(buscarActivo(id));
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioDTO findByNombre(String nombreUsuario) {
        return repository.findByNombreUsuario(nombreUsuario)
                .map(UsuarioMapper::convertirADTO)
                .orElseThrow(() -> new EntityNotFoundException("El usuario " + nombreUsuario + " no existe"));
    }

    @Override
    @Transactional(readOnly = true)
    public DisponibilidadDTO disponible(String nombreUsuario) {
        if (nombreUsuario == null || nombreUsuario.isBlank()) {
            throw new ReglaNegocioException("Indica el nombre de usuario a consultar");
        }
        return new DisponibilidadDTO(!repository.existsByNombreUsuario(nombreUsuario));
    }

    @Override
    @Transactional
    public UsuarioDTO save(CreateUsuarioDTO dto) {
        Rol rol = buscarRolActivo(dto.idRol());
        Usuario nuevo = UsuarioMapper.convertirAEntity(dto.nombreUsuario(), cifrar(dto.password()), rol);
        // saveAndFlush: el UNIQUE falla aquí (409) y no al confirmar la transacción
        return UsuarioMapper.convertirADTO(repository.saveAndFlush(nuevo));
    }

    @Override
    @Transactional
    public UsuarioDTO update(Integer id, UpdateUsuarioDTO dto) {
        Usuario entidad = buscarActivo(id);
        Rol rol = buscarRolActivo(dto.idRol());
        entidad.setNombreUsuario(dto.nombreUsuario());
        entidad.setRol(rol);
        if (dto.password() != null) {
            entidad.setPasswordHash(cifrar(dto.password()));
        }
        return UsuarioMapper.convertirADTO(repository.saveAndFlush(entidad));
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        Usuario entidad = buscarActivo(id);
        entidad.setActivoUsuario(false);
        // RN-07-05: el empleado sigue activo y puede recibir otro usuario
        empleadoRepository.findByUsuarioIdUsuario(id).ifPresent(empleado -> empleado.setUsuario(null));
        repository.saveAndFlush(entidad);
    }

    // BCrypt solo admite 72 bytes y una letra acentuada ocupa dos; sin esta revisión respondería 500
    private String cifrar(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES_BCRYPT) {
            throw new ReglaNegocioException(
                    "La contraseña es demasiado larga: máximo 72 bytes (las letras acentuadas cuentan doble)");
        }
        return passwordEncoder.encode(password);
    }

    private Usuario buscarActivo(Integer id) {
        return repository.findById(id)
                .filter(Usuario::getActivoUsuario)
                .orElseThrow(() -> new EntityNotFoundException("El usuario " + id + " no existe"));
    }

    private Rol buscarRolActivo(Integer idRol) {
        return rolRepository.findById(idRol)
                .filter(Rol::getActivoRol)
                .orElseThrow(() -> new ReglaNegocioException("El rol " + idRol + " no existe o está inactivo"));
    }
}
