package com.ipn.mx.catalogo.estatuspago.service.impl;

import com.ipn.mx.catalogo.estatuspago.domain.EstatusPago;
import com.ipn.mx.catalogo.estatuspago.dto.CreateOrUpdateEstatusPagoDTO;
import com.ipn.mx.catalogo.estatuspago.dto.EstatusPagoDTO;
import com.ipn.mx.catalogo.estatuspago.mapper.EstatusPagoMapper;
import com.ipn.mx.catalogo.estatuspago.repository.EstatusPagoRepository;
import com.ipn.mx.catalogo.estatuspago.service.EstatusPagoService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EstatusPagoServiceImpl implements EstatusPagoService {

    private final EstatusPagoRepository repository;

    @Override
    @Transactional(readOnly = true)
    public List<EstatusPagoDTO> findAll() {
        return EstatusPagoMapper.convertirAListaDTO(repository.findAll(Sort.by("idEstatusPago")));
    }

    @Override
    @Transactional(readOnly = true)
    public EstatusPagoDTO findById(Integer id) {
        return EstatusPagoMapper.convertirADTO(buscar(id));
    }

    @Override
    @Transactional
    public EstatusPagoDTO save(CreateOrUpdateEstatusPagoDTO dto) {
        // saveAndFlush: el UNIQUE falla aquí (409) y no al confirmar la transacción
        return EstatusPagoMapper.convertirADTO(repository.saveAndFlush(EstatusPagoMapper.convertirAEntity(dto)));
    }

    @Override
    @Transactional
    public EstatusPagoDTO update(Integer id, CreateOrUpdateEstatusPagoDTO dto) {
        EstatusPago entidad = buscar(id);
        EstatusPagoMapper.actualizarAPartirDeDTO(entidad, dto);
        return EstatusPagoMapper.convertirADTO(repository.saveAndFlush(entidad));
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        repository.delete(buscar(id));
        repository.flush(); // fuerza la FK aquí: si está en uso, responde 409 y no al confirmar
    }

    private EstatusPago buscar(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("El estatus de pago " + id + " no existe"));
    }
}
