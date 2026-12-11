package com.ipn.mx.entrega.service.impl;

import com.ipn.mx.catalogo.estatuspago.repository.EstatusPagoRepository;
import com.ipn.mx.catalogo.mediocontacto.domain.MedioContacto;
import com.ipn.mx.catalogo.mediocontacto.repository.MedioContactoRepository;
import com.ipn.mx.catalogo.metodopago.domain.MetodoPago;
import com.ipn.mx.catalogo.metodopago.repository.MetodoPagoRepository;
import com.ipn.mx.catalogo.sucursal.domain.Sucursal;
import com.ipn.mx.catalogo.sucursal.repository.SucursalRepository;
import com.ipn.mx.cliente.domain.Cliente;
import com.ipn.mx.cliente.domain.Direccion;
import com.ipn.mx.cliente.mapper.DireccionMapper;
import com.ipn.mx.cliente.repository.ClienteRepository;
import com.ipn.mx.cliente.repository.DireccionRepository;
import com.ipn.mx.empleado.domain.Empleado;
import com.ipn.mx.empleado.repository.EmpleadoRepository;
import com.ipn.mx.entrega.domain.FormatoEntrega;
import com.ipn.mx.entrega.domain.FormatoEntregaDetalle;
import com.ipn.mx.entrega.domain.TipoEntrega;
import com.ipn.mx.entrega.dto.CreateOrUpdateDetalleDTO;
import com.ipn.mx.entrega.dto.CreateOrUpdateEntregaDTO;
import com.ipn.mx.entrega.dto.EntregaDTO;
import com.ipn.mx.entrega.mapper.EntregaMapper;
import com.ipn.mx.entrega.repository.FormatoEntregaRepository;
import com.ipn.mx.entrega.service.EntregaService;
import com.ipn.mx.historial.domain.AccionHistorial;
import com.ipn.mx.historial.service.ComparadorFolio;
import com.ipn.mx.historial.service.HistorialService;
import com.ipn.mx.notificacion.event.EntregaCreadaEvent;
import com.ipn.mx.producto.domain.Producto;
import com.ipn.mx.producto.repository.ProductoRepository;
import com.ipn.mx.archivo.repository.ArchivoRepository;
import com.ipn.mx.utilerias.EstatusFolio;
import com.ipn.mx.utilerias.exception.ReglaNegocioException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class EntregaServiceImpl implements EntregaService {

    private static final Sort POR_ID = Sort.by("idEntrega");
    /** RN-09-03: «hoy» es el de México aunque el servidor esté en otra zona. */
    private static final ZoneId ZONA = ZoneId.of("America/Mexico_City");
    private static final String NO_DISPONIBLE = " no existe o está inactivo";

    private final FormatoEntregaRepository repository;
    private final ClienteRepository clienteRepository;
    private final DireccionRepository direccionRepository;
    private final EmpleadoRepository empleadoRepository;
    private final MedioContactoRepository medioContactoRepository;
    private final MetodoPagoRepository metodoPagoRepository;
    private final EstatusPagoRepository estatusPagoRepository;
    private final SucursalRepository sucursalRepository;
    private final ProductoRepository productoRepository;
    private final EntityManager entityManager;
    private final ApplicationEventPublisher publicador;
    private final HistorialService historial;
    private final ArchivoRepository archivoRepository;

    @Override
    @Transactional(readOnly = true)
    public List<EntregaDTO> findAll() {
        return aListaDTO(repository.findByActivoEntregaTrue(POR_ID));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EntregaDTO> findCanceladas() {
        return aListaDTO(repository.findByActivoEntregaFalse(Sort.by(Sort.Direction.DESC, "idEntrega")));
    }

    @Override
    @Transactional(readOnly = true)
    public EntregaDTO findById(Integer id) {
        return aDTO(buscarActiva(id));
    }

    @Override
    @Transactional
    public EntregaDTO save(CreateOrUpdateEntregaDTO dto) {
        validarFecha(dto, LocalDate.now(ZONA));
        FormatoEntrega entrega = FormatoEntrega.builder().activoEntrega(true).build();
        aplicar(entrega, dto, buscarVendedor(dto.idVendedor()));
        FormatoEntrega guardada = guardar(entrega);
        historial.registrarEntrega(guardada.getIdEntrega(), AccionHistorial.CREACION, List.of());
        publicador.publishEvent(eventoDeCreacion(guardada));
        return aDTO(guardada);
    }

    @Override
    @Transactional
    public EntregaDTO update(Integer id, CreateOrUpdateEntregaDTO dto) {
        FormatoEntrega entrega = buscarActiva(id);
        validarFecha(dto, entrega.getFecha());
        Empleado vendedor = buscarVendedor(dto.idVendedor());
        // RN-09-04: el prefijo del folio identifica la sucursal de origen
        if (!vendedor.getIdEmpleado().equals(entrega.getVendedor().getIdEmpleado())
                && !entrega.getFolio().startsWith(vendedor.getSucursal().getPrefijoFolio() + "-")) {
            throw new ReglaNegocioException("El vendedor debe ser de la sucursal del folio " + entrega.getFolio());
        }
        // La foto se toma antes de aplicar: aplicar reemplaza el detalle
        EntregaDTO antes = aDTO(entrega);
        aplicar(entrega, dto, vendedor);
        EntregaDTO despues = aDTO(guardar(entrega));
        historial.registrarEntrega(id, AccionHistorial.EDICION, ComparadorFolio.entrega(antes, despues));
        return despues;
    }

    /** RF-17-01: el estatus depende de la baja lógica y de los comprobantes. */
    private EntregaDTO aDTO(FormatoEntrega e) {
        return EntregaMapper.convertirADTO(e, EstatusFolio.de(e.getActivoEntrega(),
                archivoRepository.existsByEntregaIdEntregaAndActivoArchivoTrue(e.getIdEntrega())));
    }

    /** RN-17-04: los comprobantes de todo el listado se consultan juntos. */
    private List<EntregaDTO> aListaDTO(List<FormatoEntrega> lista) {
        Set<Integer> conComprobante = lista.isEmpty() ? Set.of()
                : archivoRepository.idsEntregaConArchivo(lista.stream().map(FormatoEntrega::getIdEntrega).toList());
        return lista.stream().map(e -> EntregaMapper.convertirADTO(e, EstatusFolio.de(e.getActivoEntrega(),
                conComprobante.contains(e.getIdEntrega())))).toList();
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        FormatoEntrega entrega = buscarActiva(id);
        entrega.setActivoEntrega(false);
        repository.saveAndFlush(entrega);
    }

    private static EntregaCreadaEvent eventoDeCreacion(FormatoEntrega e) {
        String destino = e.getTipoEntrega() == TipoEntrega.Sucursal
                ? e.getSucursalEntrega().getNombre()
                : DireccionMapper.textoDireccion(e.getDireccion());
        return new EntregaCreadaEvent(e.getCliente().getCorreo(), e.getCliente().getNombre(), e.getFolio(),
                e.getTipoEntrega().name(), e.getFechaEntrega(), destino,
                e.getDetalle().stream().map(d -> d.getCantidad() + " x " + d.getDescripcion()).toList(),
                e.getTotal(), e.getTotal().subtract(e.getAnticipo()));
    }

    private static void validarFecha(CreateOrUpdateEntregaDTO dto, LocalDate minima) {
        if (dto.fechaEntrega().isBefore(minima)) {
            throw new ReglaNegocioException("La fecha de entrega no puede ser anterior al " + minima);
        }
    }

    /** Resuelve destino y referencias (RN-09-01 y 02), calcula importes y reemplaza cabecera y detalle. */
    private void aplicar(FormatoEntrega entrega, CreateOrUpdateEntregaDTO dto, Empleado vendedor) {
        aplicarDestino(entrega, dto);
        entrega.setCliente(exigir(clienteRepository.findById(dto.idCliente()).filter(Cliente::getActivoCliente),
                "El cliente " + dto.idCliente() + NO_DISPONIBLE));
        entrega.setVendedor(vendedor);
        entrega.setMedioContacto(exigir(
                medioContactoRepository.findById(dto.idMedioContacto()).filter(MedioContacto::getActivo),
                "El medio de contacto " + dto.idMedioContacto() + NO_DISPONIBLE));
        entrega.setSucursalSalida(buscarSucursal(dto.idSucursalSalida()));
        entrega.setMetodoPago(exigir(
                metodoPagoRepository.findById(dto.idMetodo()).filter(MetodoPago::getActivoMetodo),
                "El método de pago " + dto.idMetodo() + NO_DISPONIBLE));
        entrega.setEstatusPago(exigir(estatusPagoRepository.findById(dto.idEstatusPago()),
                "El estatus de pago " + dto.idEstatusPago() + " no existe"));
        EntregaMapper.actualizarAPartirDeDTO(entrega, dto);
        calcularImportes(entrega, dto);

        // Se vacía y llena la misma colección para que orphanRemoval borre las filas anteriores
        List<FormatoEntregaDetalle> filas = dto.detalle().stream().map(d -> fila(d, entrega)).toList();
        entrega.getDetalle().clear();
        entrega.getDetalle().addAll(filas);
    }

    /** RN-09-01: según el tipo se exige sucursal de entrega o dirección, nunca ambas. */
    private void aplicarDestino(FormatoEntrega entrega, CreateOrUpdateEntregaDTO dto) {
        if (dto.tipoEntrega() == TipoEntrega.Sucursal) {
            if (dto.idSucursalEntrega() == null || dto.idDireccion() != null) {
                throw new ReglaNegocioException(
                        "La entrega en sucursal requiere idSucursalEntrega y no admite idDireccion");
            }
            entrega.setSucursalEntrega(buscarSucursal(dto.idSucursalEntrega()));
            entrega.setDireccion(null);
            return;
        }
        if (dto.idDireccion() == null || dto.idSucursalEntrega() != null) {
            throw new ReglaNegocioException(
                    "La entrega " + dto.tipoEntrega() + " requiere idDireccion y no admite idSucursalEntrega");
        }
        entrega.setSucursalEntrega(null);
        entrega.setDireccion(exigir(
                direccionRepository.findByIdDireccionAndClienteIdCliente(dto.idDireccion(), dto.idCliente())
                        .filter(Direccion::getActivoDireccion),
                "La dirección " + dto.idDireccion() + " no existe, está inactiva o no es del cliente"));
    }

    /** RN-09-05 y 06: se validan antes de insertar, así un error no consume folio. */
    private static void calcularImportes(FormatoEntrega entrega, CreateOrUpdateEntregaDTO dto) {
        BigDecimal subtotal = dto.detalle().stream()
                .map(d -> d.precioUnitario().multiply(BigDecimal.valueOf(d.cantidad())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (dto.descuento().compareTo(subtotal) > 0) {
            throw new ReglaNegocioException("El descuento no puede ser mayor que el subtotal (" + subtotal + ")");
        }
        BigDecimal base = subtotal.subtract(dto.descuento()).add(dto.costoEnvio());
        // HALF_UP es el mismo redondeo que ROUND de PostgreSQL
        BigDecimal iva = base.multiply(dto.tasaIva()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = base.add(iva);
        if (dto.anticipo().compareTo(total) > 0) {
            throw new ReglaNegocioException("El anticipo no puede ser mayor que el total (" + total + ")");
        }
        entrega.setIva(iva);
        entrega.setTotal(total);
    }

    private FormatoEntregaDetalle fila(CreateOrUpdateDetalleDTO dto, FormatoEntrega entrega) {
        Producto producto = dto.idProducto() == null ? null
                : exigir(productoRepository.findById(dto.idProducto()).filter(Producto::getActivoProducto),
                "El producto " + dto.idProducto() + NO_DISPONIBLE);
        return FormatoEntregaDetalle.builder().entrega(entrega).producto(producto).descripcion(dto.descripcion())
                .cantidad(dto.cantidad()).precioUnitario(dto.precioUnitario()).build();
    }

    /** Guarda y relee lo que puso la BD: folio, fecha, subtotal, saldo e importes. */
    private FormatoEntrega guardar(FormatoEntrega entrega) {
        FormatoEntrega guardada = repository.saveAndFlush(entrega);
        entityManager.refresh(guardada);
        return guardada;
    }

    private FormatoEntrega buscarActiva(Integer id) {
        return repository.findById(id)
                .filter(FormatoEntrega::getActivoEntrega)
                .orElseThrow(() -> new EntityNotFoundException("La entrega " + id + " no existe"));
    }

    private Empleado buscarVendedor(Integer id) {
        Empleado vendedor = exigir(empleadoRepository.findById(id).filter(Empleado::getActivoEmpleado),
                "El empleado " + id + NO_DISPONIBLE);
        // RN-09-04: sin sucursal no hay folio
        if (vendedor.getSucursal() == null) {
            throw new ReglaNegocioException("El empleado " + id + " no tiene sucursal asignada");
        }
        return vendedor;
    }

    private Sucursal buscarSucursal(Integer id) {
        return exigir(sucursalRepository.findById(id).filter(Sucursal::getActivoSucursal),
                "La sucursal " + id + " no existe o está inactiva");
    }

    private static <T> T exigir(Optional<T> referencia, String mensaje) {
        return referencia.orElseThrow(() -> new ReglaNegocioException(mensaje));
    }
}
