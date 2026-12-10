package com.ipn.mx.cliente.service.impl;

import com.ipn.mx.cliente.domain.Cliente;
import com.ipn.mx.cliente.domain.Direccion;
import com.ipn.mx.cliente.dto.CreateOrUpdateDireccionDTO;
import com.ipn.mx.cliente.dto.DireccionDTO;
import com.ipn.mx.cliente.mapper.DireccionMapper;
import com.ipn.mx.cliente.repository.ClienteRepository;
import com.ipn.mx.cliente.repository.DireccionRepository;
import com.ipn.mx.cliente.service.DireccionService;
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
public class DireccionServiceImpl implements DireccionService {

    private static final Sort POR_ID = Sort.by("idDireccion");

    private final DireccionRepository repository;
    private final ClienteRepository clienteRepository;
    private final HistorialService historial;

    @Override
    @Transactional(readOnly = true)
    public List<DireccionDTO> findAll(Integer idCliente) {
        buscarClienteActivo(idCliente);
        return DireccionMapper.convertirAListaDTO(
                repository.findByClienteIdClienteAndActivoDireccionTrue(idCliente, POR_ID));
    }

    @Override
    @Transactional(readOnly = true)
    public DireccionDTO findById(Integer idCliente, Integer idDireccion) {
        return DireccionMapper.convertirADTO(buscarActiva(idCliente, idDireccion));
    }

    @Override
    @Transactional
    public DireccionDTO save(Integer idCliente, CreateOrUpdateDireccionDTO dto) {
        Cliente cliente = buscarClienteActivo(idCliente);
        return DireccionMapper.convertirADTO(repository.saveAndFlush(DireccionMapper.convertirAEntity(dto, cliente)));
    }

    @Override
    @Transactional
    public DireccionDTO update(Integer idCliente, Integer idDireccion, CreateOrUpdateDireccionDTO dto) {
        Direccion entidad = buscarActiva(idCliente, idDireccion);
        DireccionDTO antes = DireccionMapper.convertirADTO(entidad);
        DireccionMapper.actualizarAPartirDeDTO(entidad, dto);
        DireccionDTO despues = DireccionMapper.convertirADTO(repository.saveAndFlush(entidad));
        // RF-16-05: los folios que usan esta dirección cambian de texto, así que se anota en cada uno
        historial.registrarDireccion(idDireccion, ComparadorFolio.direccion(antes, despues));
        return despues;
    }

    @Override
    @Transactional
    public void delete(Integer idCliente, Integer idDireccion) {
        Direccion entidad = buscarActiva(idCliente, idDireccion);
        entidad.setActivoDireccion(false);
        repository.saveAndFlush(entidad);
    }

    // RN-06-01
    private Cliente buscarClienteActivo(Integer idCliente) {
        return clienteRepository.findById(idCliente)
                .filter(Cliente::getActivoCliente)
                .orElseThrow(() -> new EntityNotFoundException("El cliente " + idCliente + " no existe"));
    }

    // RN-06-02: la consulta incluye al dueño, así la dirección de otro cliente no se alcanza
    private Direccion buscarActiva(Integer idCliente, Integer idDireccion) {
        buscarClienteActivo(idCliente);
        return repository.findByIdDireccionAndClienteIdCliente(idDireccion, idCliente)
                .filter(Direccion::getActivoDireccion)
                .orElseThrow(() -> new EntityNotFoundException(
                        "La dirección " + idDireccion + " no existe para el cliente " + idCliente));
    }
}
