package com.ipn.mx.producto.service.impl;

import com.ipn.mx.producto.domain.CategoriaProducto;
import com.ipn.mx.producto.dto.CategoriaProductoDTO;
import com.ipn.mx.producto.dto.CreateOrUpdateCategoriaProductoDTO;
import com.ipn.mx.producto.mapper.CategoriaProductoMapper;
import com.ipn.mx.producto.repository.CategoriaProductoRepository;
import com.ipn.mx.producto.repository.ProductoRepository;
import com.ipn.mx.producto.service.CategoriaProductoService;
import com.ipn.mx.utilerias.exception.ReglaNegocioException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoriaProductoServiceImpl implements CategoriaProductoService {

    private final CategoriaProductoRepository repository;
    private final ProductoRepository productoRepository;

    @Override
    @Transactional(readOnly = true)
    public List<CategoriaProductoDTO> findAll() {
        return CategoriaProductoMapper.convertirAListaDTO(repository.findByActivoCategoriaTrue(Sort.by("idCategoria")));
    }

    @Override
    @Transactional(readOnly = true)
    public CategoriaProductoDTO findById(Integer id) {
        return CategoriaProductoMapper.convertirADTO(buscarActivo(id));
    }

    @Override
    @Transactional
    public CategoriaProductoDTO save(CreateOrUpdateCategoriaProductoDTO dto) {
        // saveAndFlush: el UNIQUE falla aquí (409) y no al confirmar la transacción
        CategoriaProducto categoria = CategoriaProductoMapper.convertirAEntity(dto);
        return CategoriaProductoMapper.convertirADTO(repository.saveAndFlush(categoria));
    }

    @Override
    @Transactional
    public CategoriaProductoDTO update(Integer id, CreateOrUpdateCategoriaProductoDTO dto) {
        CategoriaProducto entidad = buscarActivo(id);
        CategoriaProductoMapper.actualizarAPartirDeDTO(entidad, dto);
        return CategoriaProductoMapper.convertirADTO(repository.saveAndFlush(entidad));
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        CategoriaProducto entidad = buscarActivo(id);
        // RN-05-02: no se deja un producto activo colgado de una categoría inactiva
        long activos = productoRepository.countByCategoriaIdCategoriaAndActivoProductoTrue(id);
        if (activos > 0) {
            throw new ReglaNegocioException("La categoría '" + entidad.getNombre() + "' tiene " + activos
                    + (activos == 1 ? " producto activo" : " productos activos")
                    + "; muévelos o dalos de baja primero");
        }
        entidad.setActivoCategoria(false);
        repository.saveAndFlush(entidad);
    }

    private CategoriaProducto buscarActivo(Integer id) {
        return repository.findById(id)
                .filter(CategoriaProducto::getActivoCategoria)
                .orElseThrow(() -> new EntityNotFoundException("La categoría " + id + " no existe"));
    }
}
