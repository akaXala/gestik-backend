package com.ipn.mx.catalogo.rol.service.impl;

import com.ipn.mx.catalogo.rol.domain.Rol;
import com.ipn.mx.catalogo.rol.dto.CreateOrUpdateRolDTO;
import com.ipn.mx.catalogo.rol.dto.RolDTO;
import com.ipn.mx.catalogo.rol.mapper.RolMapper;
import com.ipn.mx.catalogo.rol.repository.RolRepository;
import com.ipn.mx.catalogo.rol.service.RolService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RolServiceImpl implements RolService {

    private final RolRepository repository;

    @Override
    @Transactional(readOnly = true)
    public List<RolDTO> findAll() {
        return RolMapper.convertirAListaDTO(repository.findByActivoRolTrue(Sort.by("idRol")));
    }

    @Override
    @Transactional(readOnly = true)
    public RolDTO findById(Integer id) {
        return RolMapper.convertirADTO(buscarActivo(id));
    }

    @Override
    @Transactional
    public RolDTO save(CreateOrUpdateRolDTO dto) {
        // saveAndFlush: el UNIQUE falla aquí (409) y no al confirmar la transacción
        return RolMapper.convertirADTO(repository.saveAndFlush(RolMapper.convertirAEntity(dto)));
    }

    @Override
    @Transactional
    public RolDTO update(Integer id, CreateOrUpdateRolDTO dto) {
        Rol entidad = buscarActivo(id);
        RolMapper.actualizarAPartirDeDTO(entidad, dto);
        return RolMapper.convertirADTO(repository.saveAndFlush(entidad));
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        Rol entidad = buscarActivo(id);
        entidad.setActivoRol(false);
        repository.saveAndFlush(entidad);
    }

    private Rol buscarActivo(Integer id) {
        return repository.findById(id)
                .filter(Rol::getActivoRol)
                .orElseThrow(() -> new EntityNotFoundException("El rol " + id + " no existe"));
    }
}
