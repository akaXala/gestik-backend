package com.ipn.mx.cliente.service.impl;

import com.ipn.mx.cliente.domain.Cliente;
import com.ipn.mx.cliente.dto.ClienteDTO;
import com.ipn.mx.cliente.dto.CreateOrUpdateClienteDTO;
import com.ipn.mx.cliente.mapper.ClienteMapper;
import com.ipn.mx.cliente.repository.ClienteRepository;
import com.ipn.mx.cliente.service.ClienteService;
import com.ipn.mx.utilerias.exception.ReglaNegocioException;
import com.ipn.mx.historial.service.ComparadorFolio;
import com.ipn.mx.historial.service.HistorialService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClienteServiceImpl implements ClienteService {

    private static final Sort POR_ID = Sort.by("idCliente");

    private final ClienteRepository repository;
    private final HistorialService historial;

    @Override
    @Transactional(readOnly = true)
    public List<ClienteDTO> findAll(String telefono) {
        if (telefono == null) {
            return ClienteMapper.convertirAListaDTO(repository.findByActivoClienteTrue(POR_ID));
        }
        // RN-06-05: un teléfono mal escrito no debe parecer «sin clientes»
        if (!telefono.matches("[0-9]{10}")) {
            throw new ReglaNegocioException("El teléfono debe tener exactamente 10 dígitos");
        }
        return ClienteMapper.convertirAListaDTO(repository.findByTelefonoAndActivoClienteTrue(telefono, POR_ID));
    }

    @Override
    @Transactional(readOnly = true)
    public ClienteDTO findById(Integer id) {
        return ClienteMapper.convertirADTO(buscarActivo(id));
    }

    @Override
    @Transactional
    public ClienteDTO save(CreateOrUpdateClienteDTO dto) {
        return ClienteMapper.convertirADTO(repository.saveAndFlush(ClienteMapper.convertirAEntity(dto)));
    }

    @Override
    @Transactional
    public ClienteDTO update(Integer id, CreateOrUpdateClienteDTO dto) {
        Cliente entidad = buscarActivo(id);
        ClienteDTO antes = ClienteMapper.convertirADTO(entidad);
        ClienteMapper.actualizarAPartirDeDTO(entidad, dto);
        ClienteDTO despues = ClienteMapper.convertirADTO(repository.saveAndFlush(entidad));
        // RF-16-04: la corrección cambia lo que muestran sus folios, así que se anota en cada uno
        historial.registrarCliente(id, ComparadorFolio.cliente(antes, despues));
        return despues;
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        Cliente entidad = buscarActivo(id);
        entidad.setActivoCliente(false);
        repository.saveAndFlush(entidad);
    }

    private Cliente buscarActivo(Integer id) {
        return repository.findById(id)
                .filter(Cliente::getActivoCliente)
                .orElseThrow(() -> new EntityNotFoundException("El cliente " + id + " no existe"));
    }
}
