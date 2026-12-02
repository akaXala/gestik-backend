package com.ipn.mx.catalogo.metodopago.service.impl;

import com.ipn.mx.catalogo.metodopago.domain.MetodoPago;
import com.ipn.mx.catalogo.metodopago.dto.CreateOrUpdateMetodoPagoDTO;
import com.ipn.mx.catalogo.metodopago.dto.MetodoPagoDTO;
import com.ipn.mx.catalogo.metodopago.mapper.MetodoPagoMapper;
import com.ipn.mx.catalogo.metodopago.repository.MetodoPagoRepository;
import com.ipn.mx.catalogo.metodopago.service.MetodoPagoService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MetodoPagoServiceImpl implements MetodoPagoService {

    private final MetodoPagoRepository repository;

    @Override
    @Transactional(readOnly = true)
    public List<MetodoPagoDTO> findAll() {
        return MetodoPagoMapper.convertirAListaDTO(repository.findByActivoMetodoTrue(Sort.by("idMetodo")));
    }

    @Override
    @Transactional(readOnly = true)
    public MetodoPagoDTO findById(Integer id) {
        return MetodoPagoMapper.convertirADTO(buscarActivo(id));
    }

    @Override
    @Transactional
    public MetodoPagoDTO save(CreateOrUpdateMetodoPagoDTO dto) {
        // saveAndFlush: el UNIQUE falla aquí (409) y no al confirmar la transacción
        return MetodoPagoMapper.convertirADTO(repository.saveAndFlush(MetodoPagoMapper.convertirAEntity(dto)));
    }

    @Override
    @Transactional
    public MetodoPagoDTO update(Integer id, CreateOrUpdateMetodoPagoDTO dto) {
        MetodoPago entidad = buscarActivo(id);
        MetodoPagoMapper.actualizarAPartirDeDTO(entidad, dto);
        return MetodoPagoMapper.convertirADTO(repository.saveAndFlush(entidad));
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        MetodoPago entidad = buscarActivo(id);
        entidad.setActivoMetodo(false);
        repository.saveAndFlush(entidad);
    }

    private MetodoPago buscarActivo(Integer id) {
        return repository.findById(id)
                .filter(MetodoPago::getActivoMetodo)
                .orElseThrow(() -> new EntityNotFoundException("El método de pago " + id + " no existe"));
    }
}
