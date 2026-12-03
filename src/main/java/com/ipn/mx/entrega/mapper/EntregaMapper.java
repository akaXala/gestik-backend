package com.ipn.mx.entrega.mapper;

import com.ipn.mx.catalogo.sucursal.domain.Sucursal;
import com.ipn.mx.cliente.domain.Direccion;
import com.ipn.mx.cliente.mapper.DireccionMapper;
import com.ipn.mx.entrega.domain.FormatoEntrega;
import com.ipn.mx.entrega.domain.FormatoEntregaDetalle;
import com.ipn.mx.entrega.dto.CreateOrUpdateEntregaDTO;
import com.ipn.mx.entrega.dto.DetalleDTO;
import com.ipn.mx.entrega.dto.EntregaDTO;
import com.ipn.mx.producto.domain.Producto;

import java.util.List;

public final class EntregaMapper {

    private EntregaMapper() {
    }

    /** Debe llamarse dentro de la transacción: recorre relaciones LAZY. */
    public static EntregaDTO convertirADTO(FormatoEntrega e) {
        if (e == null) {
            return null;
        }
        Sucursal destino = e.getSucursalEntrega();
        Direccion direccion = e.getDireccion();
        return new EntregaDTO(e.getIdEntrega(), e.getFolio(), e.getFecha(), e.getTipoEntrega(), e.getFechaEntrega(),
                e.getObservaciones(), e.getSubtotal(), e.getDescuento(), e.getCostoEnvio(), e.getTasaIva(),
                e.getIva(), e.getTotal(), e.getAnticipo(), e.getSaldo(),
                e.getCliente().getIdCliente(), e.getCliente().getNombre(),
                e.getVendedor().getIdEmpleado(), e.getVendedor().getNombre(),
                e.getMedioContacto().getIdMedioContacto(), e.getMedioContacto().getNombre(),
                e.getSucursalSalida().getIdSucursal(), e.getSucursalSalida().getNombre(),
                destino == null ? null : destino.getIdSucursal(), destino == null ? null : destino.getNombre(),
                direccion == null ? null : direccion.getIdDireccion(),
                direccion == null ? null : DireccionMapper.textoDireccion(direccion),
                e.getMetodoPago().getIdMetodo(), e.getMetodoPago().getTipo(),
                e.getEstatusPago().getIdEstatusPago(), e.getEstatusPago().getNombre(),
                e.getDetalle().stream().map(EntregaMapper::convertirDetalle).toList());
    }

    public static List<EntregaDTO> convertirAListaDTO(List<FormatoEntrega> entidades) {
        if (entidades == null) {
            return List.of();
        }
        return entidades.stream().map(EntregaMapper::convertirADTO).toList();
    }

    /** Copia los datos propios de la cabecera; referencias, IVA y total los pone el servicio. */
    public static void actualizarAPartirDeDTO(FormatoEntrega e, CreateOrUpdateEntregaDTO dto) {
        e.setTipoEntrega(dto.tipoEntrega());
        e.setFechaEntrega(dto.fechaEntrega());
        e.setObservaciones(dto.observaciones());
        e.setDescuento(dto.descuento());
        e.setCostoEnvio(dto.costoEnvio());
        e.setTasaIva(dto.tasaIva());
        e.setAnticipo(dto.anticipo());
    }

    private static DetalleDTO convertirDetalle(FormatoEntregaDetalle d) {
        Producto producto = d.getProducto();
        return new DetalleDTO(d.getIdDetalle(), producto == null ? null : producto.getIdProducto(),
                d.getDescripcion(), d.getCantidad(), d.getPrecioUnitario(), d.getImporte());
    }
}
