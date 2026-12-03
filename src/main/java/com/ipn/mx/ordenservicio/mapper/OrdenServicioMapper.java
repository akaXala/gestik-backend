package com.ipn.mx.ordenservicio.mapper;

import com.ipn.mx.catalogo.disponibilidad.domain.Disponibilidad;
import com.ipn.mx.cliente.domain.Direccion;
import com.ipn.mx.empleado.domain.Empleado;
import com.ipn.mx.ordenservicio.domain.OrdenServicio;
import com.ipn.mx.ordenservicio.domain.OrdenServicioMaterial;
import com.ipn.mx.ordenservicio.domain.OrdenServicioPantalla;
import com.ipn.mx.ordenservicio.domain.OrdenServicioSoporte;
import com.ipn.mx.ordenservicio.dto.CreateOrUpdateOrdenServicioDTO;
import com.ipn.mx.ordenservicio.dto.CreateOrUpdatePantallaDTO;
import com.ipn.mx.ordenservicio.dto.CreateOrUpdateSoporteDTO;
import com.ipn.mx.ordenservicio.dto.MaterialDTO;
import com.ipn.mx.ordenservicio.dto.OrdenServicioDTO;
import com.ipn.mx.ordenservicio.dto.PantallaDTO;
import com.ipn.mx.ordenservicio.dto.SoporteDTO;
import com.ipn.mx.ordenservicio.dto.TecnicoDTO;
import com.ipn.mx.producto.domain.Producto;

import java.util.List;

public final class OrdenServicioMapper {

    private OrdenServicioMapper() {
    }

    /** Debe llamarse dentro de la transacción: recorre relaciones LAZY. */
    public static OrdenServicioDTO convertirADTO(OrdenServicio e) {
        if (e == null) {
            return null;
        }
        Disponibilidad disponibilidad = e.getDisponibilidad();
        return new OrdenServicioDTO(e.getIdOrden(), e.getFolio(), e.getFechaCreacion(), e.getFechaInstalacion(),
                e.getHoraInstalacion(), e.getObservaciones(), e.getIvaServicioTasa(), e.getIvaMaterialTasa(),
                e.getSubtotal(), e.getIva(), e.getTotal(), e.getAnticipo(), e.getSaldo(),
                e.getCliente().getIdCliente(), e.getCliente().getNombre(),
                e.getDireccion().getIdDireccion(), textoDireccion(e.getDireccion()),
                e.getMedioContacto().getIdMedioContacto(), e.getMedioContacto().getNombre(),
                e.getEmpleado().getIdEmpleado(), e.getEmpleado().getNombre(),
                e.getEstatusPago().getIdEstatusPago(), e.getEstatusPago().getNombre(),
                e.getMetodoPago().getIdMetodo(), e.getMetodoPago().getTipo(),
                disponibilidad == null ? null : disponibilidad.getIdDisponibilidad(),
                disponibilidad == null ? null : disponibilidad.getNombre(),
                e.getPantallas().stream().map(OrdenServicioMapper::convertirPantalla).toList(),
                e.getMateriales().stream().map(OrdenServicioMapper::convertirMaterial).toList(),
                e.getSoportes().stream().map(OrdenServicioMapper::convertirSoporte).toList(),
                e.getTecnicos().stream().map(OrdenServicioMapper::convertirTecnico).toList());
    }

    public static List<OrdenServicioDTO> convertirAListaDTO(List<OrdenServicio> entidades) {
        if (entidades == null) {
            return List.of();
        }
        return entidades.stream().map(OrdenServicioMapper::convertirADTO).toList();
    }

    /** Copia los datos propios de la cabecera; las referencias las resuelve el servicio. */
    public static void actualizarAPartirDeDTO(OrdenServicio e, CreateOrUpdateOrdenServicioDTO dto) {
        e.setFechaInstalacion(dto.fechaInstalacion());
        e.setHoraInstalacion(dto.horaInstalacion());
        e.setObservaciones(dto.observaciones());
        e.setIvaServicioTasa(dto.ivaServicioTasa());
        e.setIvaMaterialTasa(dto.ivaMaterialTasa());
        e.setAnticipo(dto.anticipo());
    }

    public static OrdenServicioPantalla convertirAEntity(CreateOrUpdatePantallaDTO dto, OrdenServicio orden) {
        return OrdenServicioPantalla.builder().orden(orden).tamanoPantallas(dto.tamanoPantallas())
                .muroFirme(dto.muroFirme()).plafonFalso(dto.plafonFalso()).techo(dto.techo())
                .desmontaje(dto.desmontaje()).build();
    }

    public static OrdenServicioSoporte convertirAEntity(CreateOrUpdateSoporteDTO dto, OrdenServicio orden) {
        return OrdenServicioSoporte.builder().orden(orden).descripcion(dto.descripcion())
                .cantidad(dto.cantidad()).precioUnitario(dto.precioUnitario()).build();
    }

    /** Dirección en una sola línea, para la respuesta y los correos. */
    public static String textoDireccion(Direccion d) {
        return d.getDireccion() + ", Col. " + d.getColonia() + ", " + d.getCiudad() + ", C.P. " + d.getCp();
    }

    private static PantallaDTO convertirPantalla(OrdenServicioPantalla p) {
        return new PantallaDTO(p.getIdPantalla(), p.getTamanoPantallas(), p.getMuroFirme(), p.getPlafonFalso(),
                p.getTecho(), p.getDesmontaje(), p.getTotal());
    }

    private static MaterialDTO convertirMaterial(OrdenServicioMaterial m) {
        Producto producto = m.getProducto();
        return new MaterialDTO(m.getIdMaterial(), producto == null ? null : producto.getIdProducto(),
                m.getDescripcion(), m.getCantidad(), m.getPrecioUnitario(), m.getTotal());
    }

    private static SoporteDTO convertirSoporte(OrdenServicioSoporte s) {
        return new SoporteDTO(s.getIdSoporte(), s.getDescripcion(), s.getCantidad(), s.getPrecioUnitario(),
                s.getTotal());
    }

    private static TecnicoDTO convertirTecnico(Empleado t) {
        return new TecnicoDTO(t.getIdEmpleado(), t.getNombre());
    }
}
