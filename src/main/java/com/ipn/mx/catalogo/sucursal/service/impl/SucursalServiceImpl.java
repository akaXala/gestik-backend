package com.ipn.mx.catalogo.sucursal.service.impl;

import com.ipn.mx.catalogo.sucursal.domain.Sucursal;
import com.ipn.mx.catalogo.sucursal.dto.CreateSucursalDTO;
import com.ipn.mx.catalogo.sucursal.dto.UpdateSucursalDTO;
import com.ipn.mx.catalogo.sucursal.dto.SucursalDTO;
import com.ipn.mx.catalogo.sucursal.mapper.SucursalMapper;
import com.ipn.mx.catalogo.sucursal.repository.SucursalRepository;
import com.ipn.mx.catalogo.sucursal.service.SucursalService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SucursalServiceImpl implements SucursalService {

    private final SucursalRepository repository;
    private final EntityManager entityManager;

    @Override
    @Transactional(readOnly = true)
    public List<SucursalDTO> findAll() {
        return SucursalMapper.convertirAListaDTO(repository.findByActivoSucursalTrue(Sort.by("idSucursal")));
    }

    @Override
    @Transactional(readOnly = true)
    public SucursalDTO findById(Integer id) {
        return SucursalMapper.convertirADTO(buscarActivo(id));
    }

    @Override
    @Transactional
    public SucursalDTO save(CreateSucursalDTO dto) {
        // saveAndFlush: el UNIQUE falla aquí (409) y no al confirmar la transacción
        Sucursal guardada = repository.saveAndFlush(SucursalMapper.convertirAEntity(dto));
        entityManager.refresh(guardada); // lee folio_ultimo, que lo pone la BD
        return SucursalMapper.convertirADTO(guardada);
    }

    @Override
    @Transactional
    public SucursalDTO update(Integer id, UpdateSucursalDTO dto) {
        Sucursal entidad = buscarActivo(id);
        SucursalMapper.actualizarAPartirDeDTO(entidad, dto);
        return SucursalMapper.convertirADTO(repository.saveAndFlush(entidad));
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        Sucursal entidad = buscarActivo(id);
        entidad.setActivoSucursal(false);
        repository.saveAndFlush(entidad);
    }

    private Sucursal buscarActivo(Integer id) {
        return repository.findById(id)
                .filter(Sucursal::getActivoSucursal)
                .orElseThrow(() -> new EntityNotFoundException("La sucursal " + id + " no existe"));
    }
}
