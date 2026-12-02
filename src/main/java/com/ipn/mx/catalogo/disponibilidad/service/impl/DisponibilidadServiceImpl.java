package com.ipn.mx.catalogo.disponibilidad.service.impl;

import com.ipn.mx.catalogo.disponibilidad.domain.Disponibilidad;
import com.ipn.mx.catalogo.disponibilidad.dto.CreateOrUpdateDisponibilidadDTO;
import com.ipn.mx.catalogo.disponibilidad.dto.DisponibilidadDTO;
import com.ipn.mx.catalogo.disponibilidad.mapper.DisponibilidadMapper;
import com.ipn.mx.catalogo.disponibilidad.repository.DisponibilidadRepository;
import com.ipn.mx.catalogo.disponibilidad.service.DisponibilidadService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DisponibilidadServiceImpl implements DisponibilidadService {

    private final DisponibilidadRepository repository;

    @Override
    @Transactional(readOnly = true)
    public List<DisponibilidadDTO> findAll() {
        return DisponibilidadMapper.convertirAListaDTO(repository.findAll(Sort.by("idDisponibilidad")));
    }

    @Override
    @Transactional(readOnly = true)
    public DisponibilidadDTO findById(Integer id) {
        return DisponibilidadMapper.convertirADTO(buscar(id));
    }

    @Override
    @Transactional
    public DisponibilidadDTO save(CreateOrUpdateDisponibilidadDTO dto) {
        // saveAndFlush: el UNIQUE falla aquí (409) y no al confirmar la transacción
        return DisponibilidadMapper.convertirADTO(repository.saveAndFlush(DisponibilidadMapper.convertirAEntity(dto)));
    }

    @Override
    @Transactional
    public DisponibilidadDTO update(Integer id, CreateOrUpdateDisponibilidadDTO dto) {
        Disponibilidad entidad = buscar(id);
        DisponibilidadMapper.actualizarAPartirDeDTO(entidad, dto);
        return DisponibilidadMapper.convertirADTO(repository.saveAndFlush(entidad));
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        repository.delete(buscar(id));
        repository.flush(); // fuerza la FK aquí: si está en uso, responde 409 y no al confirmar
    }

    private Disponibilidad buscar(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("La disponibilidad " + id + " no existe"));
    }
}
