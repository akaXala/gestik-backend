package com.ipn.mx.catalogo.mediocontacto.service.impl;

import com.ipn.mx.catalogo.mediocontacto.domain.MedioContacto;
import com.ipn.mx.catalogo.mediocontacto.dto.CreateOrUpdateMedioContactoDTO;
import com.ipn.mx.catalogo.mediocontacto.dto.MedioContactoDTO;
import com.ipn.mx.catalogo.mediocontacto.mapper.MedioContactoMapper;
import com.ipn.mx.catalogo.mediocontacto.repository.MedioContactoRepository;
import com.ipn.mx.catalogo.mediocontacto.service.MedioContactoService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MedioContactoServiceImpl implements MedioContactoService {

    private final MedioContactoRepository repository;

    @Override
    @Transactional(readOnly = true)
    public List<MedioContactoDTO> findAll() {
        return MedioContactoMapper.convertirAListaDTO(repository.findByActivoTrue(Sort.by("idMedioContacto")));
    }

    @Override
    @Transactional(readOnly = true)
    public MedioContactoDTO findById(Integer id) {
        return MedioContactoMapper.convertirADTO(buscarActivo(id));
    }

    @Override
    @Transactional
    public MedioContactoDTO save(CreateOrUpdateMedioContactoDTO dto) {
        // saveAndFlush: el UNIQUE falla aquí (409) y no al confirmar la transacción
        return MedioContactoMapper.convertirADTO(repository.saveAndFlush(MedioContactoMapper.convertirAEntity(dto)));
    }

    @Override
    @Transactional
    public MedioContactoDTO update(Integer id, CreateOrUpdateMedioContactoDTO dto) {
        MedioContacto entidad = buscarActivo(id);
        MedioContactoMapper.actualizarAPartirDeDTO(entidad, dto);
        return MedioContactoMapper.convertirADTO(repository.saveAndFlush(entidad));
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        MedioContacto entidad = buscarActivo(id);
        entidad.setActivo(false);
        repository.saveAndFlush(entidad);
    }

    private MedioContacto buscarActivo(Integer id) {
        return repository.findById(id)
                .filter(MedioContacto::getActivo)
                .orElseThrow(() -> new EntityNotFoundException("El medio de contacto " + id + " no existe"));
    }
}
