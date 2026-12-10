package com.ipn.mx.empleado.service.impl;

import com.ipn.mx.catalogo.sucursal.domain.Sucursal;
import com.ipn.mx.catalogo.sucursal.repository.SucursalRepository;
import com.ipn.mx.empleado.domain.Empleado;
import com.ipn.mx.empleado.dto.CreateOrUpdateEmpleadoDTO;
import com.ipn.mx.empleado.dto.EmpleadoDTO;
import com.ipn.mx.empleado.mapper.EmpleadoMapper;
import com.ipn.mx.empleado.repository.EmpleadoRepository;
import com.ipn.mx.empleado.service.EmpleadoService;
import com.ipn.mx.usuario.domain.Usuario;
import com.ipn.mx.usuario.repository.UsuarioRepository;
import com.ipn.mx.utilerias.exception.ReglaNegocioException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmpleadoServiceImpl implements EmpleadoService {

    private static final Sort POR_ID = Sort.by("idEmpleado");

    private final EmpleadoRepository repository;
    private final SucursalRepository sucursalRepository;
    private final UsuarioRepository usuarioRepository;

    @Override
    @Transactional(readOnly = true)
    public List<EmpleadoDTO> findAll() {
        return EmpleadoMapper.convertirAListaDTO(repository.findByActivoEmpleadoTrue(POR_ID));
    }

    @Override
    @Transactional(readOnly = true)
    public EmpleadoDTO findById(Integer id) {
        return EmpleadoMapper.convertirADTO(buscarActivo(id));
    }

    @Override
    @Transactional
    public EmpleadoDTO save(CreateOrUpdateEmpleadoDTO dto) {
        Empleado nuevo = EmpleadoMapper.convertirAEntity(dto,
                buscarSucursalActiva(dto.idSucursal()), buscarUsuarioDisponible(dto.idUsuario(), null));
        return EmpleadoMapper.convertirADTO(repository.saveAndFlush(nuevo));
    }

    @Override
    @Transactional
    public EmpleadoDTO update(Integer id, CreateOrUpdateEmpleadoDTO dto) {
        Empleado entidad = buscarActivo(id);
        EmpleadoMapper.actualizarAPartirDeDTO(entidad, dto,
                buscarSucursalActiva(dto.idSucursal()), buscarUsuarioDisponible(dto.idUsuario(), id));
        return EmpleadoMapper.convertirADTO(repository.saveAndFlush(entidad));
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        Empleado entidad = buscarActivo(id);
        entidad.setActivoEmpleado(false);
        // RN-07-04: no debe quedar un acceso huérfano
        if (entidad.getUsuario() != null) {
            entidad.getUsuario().setActivoUsuario(false);
        }
        repository.saveAndFlush(entidad);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmpleadoDTO> findInactivos() {
        return EmpleadoMapper.convertirAListaDTO(repository.findByActivoEmpleadoFalse(POR_ID));
    }

    @Override
    @Transactional
    public EmpleadoDTO reactivar(Integer id) {
        Empleado entidad = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("El empleado " + id + " no existe"));
        // RN-14-02: sin sucursal activa no podría generar folios
        if (!entidad.getSucursal().getActivoSucursal()) {
            throw new ReglaNegocioException("No se puede restaurar: la sucursal '"
                    + entidad.getSucursal().getNombre() + "' está dada de baja");
        }
        entidad.setActivoEmpleado(true);
        // RN-14-03: deshace RN-07-04, que dejó al usuario ligado e inactivo
        if (entidad.getUsuario() != null) {
            entidad.getUsuario().setActivoUsuario(true);
        }
        return EmpleadoMapper.convertirADTO(repository.saveAndFlush(entidad));
    }

    private Empleado buscarActivo(Integer id) {
        return repository.findById(id)
                .filter(Empleado::getActivoEmpleado)
                .orElseThrow(() -> new EntityNotFoundException("El empleado " + id + " no existe"));
    }

    private Sucursal buscarSucursalActiva(Integer idSucursal) {
        return sucursalRepository.findById(idSucursal)
                .filter(Sucursal::getActivoSucursal)
                .orElseThrow(() -> new ReglaNegocioException(
                        "La sucursal " + idSucursal + " no existe o está inactiva"));
    }

    /** Usuario activo que no pertenezca a otro empleado; {@code null} si no se pidió ninguno. */
    private Usuario buscarUsuarioDisponible(Integer idUsuario, Integer idEmpleado) {
        if (idUsuario == null) {
            return null;
        }
        Usuario usuario = usuarioRepository.findById(idUsuario)
                .filter(Usuario::getActivoUsuario)
                .orElseThrow(() -> new ReglaNegocioException(
                        "El usuario " + idUsuario + " no existe o está inactivo"));
        repository.findByUsuarioIdUsuario(idUsuario)
                .filter(dueno -> !dueno.getIdEmpleado().equals(idEmpleado))
                .ifPresent(dueno -> {
                    throw new ReglaNegocioException("El usuario " + idUsuario + " ya pertenece a otro empleado");
                });
        return usuario;
    }
}
