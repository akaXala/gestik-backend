package com.ipn.mx.producto.service.impl;

import com.ipn.mx.producto.domain.CategoriaProducto;
import com.ipn.mx.producto.domain.Producto;
import com.ipn.mx.producto.dto.CreateOrUpdateProductoDTO;
import com.ipn.mx.producto.dto.ProductoDTO;
import com.ipn.mx.producto.mapper.ProductoMapper;
import com.ipn.mx.producto.repository.CategoriaProductoRepository;
import com.ipn.mx.producto.repository.ProductoRepository;
import com.ipn.mx.producto.service.ProductoService;
import com.ipn.mx.utilerias.exception.ReglaNegocioException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductoServiceImpl implements ProductoService {

    private static final String NO_EXISTE = " no existe";

    private static final Sort POR_ID = Sort.by("idProducto");

    private final ProductoRepository repository;
    private final CategoriaProductoRepository categoriaRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ProductoDTO> findAll(Integer idCategoria) {
        if (idCategoria == null) {
            return ProductoMapper.convertirAListaDTO(repository.findByActivoProductoTrue(POR_ID));
        }
        // RN-05-03: un id de categoría mal escrito debe dar 404, no parecer una categoría sin productos
        categoriaRepository.findById(idCategoria)
                .filter(CategoriaProducto::getActivoCategoria)
                .orElseThrow(() -> new EntityNotFoundException("La categoría " + idCategoria + NO_EXISTE));
        return ProductoMapper.convertirAListaDTO(
                repository.findByCategoriaIdCategoriaAndActivoProductoTrue(idCategoria, POR_ID));
    }

    @Override
    @Transactional(readOnly = true)
    public ProductoDTO findById(Integer id) {
        return ProductoMapper.convertirADTO(buscarActivo(id));
    }

    @Override
    @Transactional
    public ProductoDTO save(CreateOrUpdateProductoDTO dto) {
        CategoriaProducto categoria = buscarCategoriaActiva(dto.idCategoria());
        // saveAndFlush: el UNIQUE falla aquí (409) y no al confirmar la transacción
        return ProductoMapper.convertirADTO(repository.saveAndFlush(ProductoMapper.convertirAEntity(dto, categoria)));
    }

    @Override
    @Transactional
    public ProductoDTO update(Integer id, CreateOrUpdateProductoDTO dto) {
        Producto entidad = buscarActivo(id);
        ProductoMapper.actualizarAPartirDeDTO(entidad, dto, buscarCategoriaActiva(dto.idCategoria()));
        return ProductoMapper.convertirADTO(repository.saveAndFlush(entidad));
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        Producto entidad = buscarActivo(id);
        entidad.setActivoProducto(false);
        repository.saveAndFlush(entidad);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoDTO> findInactivos() {
        return ProductoMapper.convertirAListaDTO(repository.findByActivoProductoFalse(POR_ID));
    }

    @Override
    @Transactional
    public ProductoDTO reactivar(Integer id) {
        Producto entidad = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("El producto " + id + NO_EXISTE));
        // RN-13-02: un producto activo en una categoría inactiva no saldría en ningún filtro
        if (!Boolean.TRUE.equals(entidad.getCategoria().getActivoCategoria())) {
            throw new ReglaNegocioException("No se puede restaurar: la categoría '"
                    + entidad.getCategoria().getNombre() + "' está dada de baja");
        }
        entidad.setActivoProducto(true);
        return ProductoMapper.convertirADTO(repository.saveAndFlush(entidad));
    }

    private Producto buscarActivo(Integer id) {
        return repository.findById(id)
                .filter(Producto::getActivoProducto)
                .orElseThrow(() -> new EntityNotFoundException("El producto " + id + NO_EXISTE));
    }

    // RN-05-01: el cuerpo de la petición apunta a una categoría; si no sirve es 400, no 404
    private CategoriaProducto buscarCategoriaActiva(Integer idCategoria) {
        return categoriaRepository.findById(idCategoria)
                .filter(CategoriaProducto::getActivoCategoria)
                .orElseThrow(() -> new ReglaNegocioException(
                        "La categoría " + idCategoria + " no existe o está inactiva"));
    }
}
