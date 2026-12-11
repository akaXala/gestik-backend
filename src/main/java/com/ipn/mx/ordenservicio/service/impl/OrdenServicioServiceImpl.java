package com.ipn.mx.ordenservicio.service.impl;

import com.ipn.mx.catalogo.disponibilidad.repository.DisponibilidadRepository;
import com.ipn.mx.catalogo.estatuspago.repository.EstatusPagoRepository;
import com.ipn.mx.catalogo.mediocontacto.domain.MedioContacto;
import com.ipn.mx.catalogo.mediocontacto.repository.MedioContactoRepository;
import com.ipn.mx.catalogo.metodopago.domain.MetodoPago;
import com.ipn.mx.catalogo.metodopago.repository.MetodoPagoRepository;
import com.ipn.mx.cliente.domain.Cliente;
import com.ipn.mx.cliente.domain.Direccion;
import com.ipn.mx.cliente.mapper.DireccionMapper;
import com.ipn.mx.cliente.repository.ClienteRepository;
import com.ipn.mx.cliente.repository.DireccionRepository;
import com.ipn.mx.empleado.domain.Empleado;
import com.ipn.mx.empleado.repository.EmpleadoRepository;
import com.ipn.mx.historial.domain.AccionHistorial;
import com.ipn.mx.historial.service.ComparadorFolio;
import com.ipn.mx.historial.service.HistorialService;
import com.ipn.mx.notificacion.event.OrdenServicioCreadaEvent;
import com.ipn.mx.notificacion.event.TecnicosAsignadosEvent;
import com.ipn.mx.ordenservicio.domain.OrdenServicio;
import com.ipn.mx.ordenservicio.domain.OrdenServicioMaterial;
import com.ipn.mx.ordenservicio.dto.AsignarTecnicosDTO;
import com.ipn.mx.ordenservicio.dto.CreateOrUpdateMaterialDTO;
import com.ipn.mx.ordenservicio.dto.CreateOrUpdateOrdenServicioDTO;
import com.ipn.mx.ordenservicio.dto.OrdenServicioDTO;
import com.ipn.mx.ordenservicio.mapper.OrdenServicioMapper;
import com.ipn.mx.ordenservicio.repository.OrdenServicioRepository;
import com.ipn.mx.ordenservicio.service.OrdenServicioService;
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

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class OrdenServicioServiceImpl implements OrdenServicioService {

    private static final Sort POR_ID = Sort.by("idOrden");
    /** RN-08-03: «hoy» es el de México aunque el servidor esté en otra zona. */
    private static final ZoneId ZONA = ZoneId.of("America/Mexico_City");
    private static final String NO_EXISTE = " no existe";
    private static final String NO_DISPONIBLE = " no existe o está inactivo";

    private final OrdenServicioRepository repository;
    private final ClienteRepository clienteRepository;
    private final DireccionRepository direccionRepository;
    private final EmpleadoRepository empleadoRepository;
    private final MedioContactoRepository medioContactoRepository;
    private final MetodoPagoRepository metodoPagoRepository;
    private final EstatusPagoRepository estatusPagoRepository;
    private final DisponibilidadRepository disponibilidadRepository;
    private final ProductoRepository productoRepository;
    private final EntityManager entityManager;
    private final ApplicationEventPublisher publicador;
    private final HistorialService historial;
    private final ArchivoRepository archivoRepository;

    @Override
    @Transactional(readOnly = true)
    public List<OrdenServicioDTO> findAll() {
        return aListaDTO(repository.findByActivoOrdenTrue(POR_ID));
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrdenServicioDTO> findCanceladas() {
        return aListaDTO(repository.findByActivoOrdenFalse(Sort.by(Sort.Direction.DESC, "idOrden")));
    }

    @Override
    @Transactional(readOnly = true)
    public OrdenServicioDTO findById(Integer id) {
        return aDTO(buscarActiva(id));
    }

    @Override
    @Transactional
    public OrdenServicioDTO save(CreateOrUpdateOrdenServicioDTO dto) {
        if (dto.fechaInstalacion().isBefore(LocalDate.now(ZONA))) {
            throw new ReglaNegocioException("La fecha de instalación no puede ser anterior a hoy");
        }
        OrdenServicio orden = OrdenServicio.builder().activoOrden(true).build();
        aplicar(orden, dto, buscarEmpleadoActivo(dto.idEmpleado()));
        OrdenServicio guardada = guardarYRecalcular(orden);
        historial.registrarOrden(guardada.getIdOrden(), AccionHistorial.CREACION, List.of());
        publicador.publishEvent(new OrdenServicioCreadaEvent(guardada.getCliente().getCorreo(),
                guardada.getCliente().getNombre(), guardada.getFolio(), guardada.getFechaInstalacion(),
                guardada.getHoraInstalacion(), DireccionMapper.textoDireccion(guardada.getDireccion()),
                guardada.getTotal()));
        return aDTO(guardada);
    }

    @Override
    @Transactional
    public OrdenServicioDTO update(Integer id, CreateOrUpdateOrdenServicioDTO dto) {
        OrdenServicio orden = buscarActiva(id);
        Empleado responsable = buscarEmpleadoActivo(dto.idEmpleado());
        // RN-08-05: el prefijo del folio identifica la sucursal de origen
        if (!responsable.getIdEmpleado().equals(orden.getEmpleado().getIdEmpleado())
                && !orden.getFolio().startsWith(responsable.getSucursal().getPrefijoFolio() + "-")) {
            throw new ReglaNegocioException("El responsable debe ser de la sucursal del folio " + orden.getFolio());
        }
        // La foto se toma antes de aplicar: aplicar vacía y vuelve a llenar las colecciones
        OrdenServicioDTO antes = aDTO(orden);
        aplicar(orden, dto, responsable);
        OrdenServicioDTO despues = aDTO(guardarYRecalcular(orden));
        historial.registrarOrden(id, AccionHistorial.EDICION, ComparadorFolio.orden(antes, despues));
        return despues;
    }

    @Override
    @Transactional
    public OrdenServicioDTO asignarTecnicos(Integer id, AsignarTecnicosDTO dto) {
        OrdenServicio orden = buscarActiva(id);
        List<Empleado> tecnicos = dto.idEmpleados().stream().distinct().map(this::buscarTecnicoActivo).toList();
        List<String> antes = nombres(orden.getTecnicos());
        orden.getTecnicos().clear();
        orden.getTecnicos().addAll(tecnicos);
        OrdenServicio guardada = repository.saveAndFlush(orden);
        historial.registrarOrden(id, AccionHistorial.TECNICOS, ComparadorFolio.tecnicos(antes, nombres(tecnicos)));
        if (!tecnicos.isEmpty()) {
            publicador.publishEvent(eventoDeTecnicos(guardada, tecnicos));
        }
        return aDTO(guardada);
    }

    /** RF-17-01: el estatus depende de la baja lógica y de los comprobantes. */
    private OrdenServicioDTO aDTO(OrdenServicio e) {
        return OrdenServicioMapper.convertirADTO(e, EstatusFolio.de(e.getActivoOrden(),
                archivoRepository.existsByOrdenIdOrdenAndActivoArchivoTrue(e.getIdOrden())));
    }

    /** RN-17-04: los comprobantes de todo el listado se consultan juntos. */
    private List<OrdenServicioDTO> aListaDTO(List<OrdenServicio> lista) {
        Set<Integer> conComprobante = lista.isEmpty() ? Set.of()
                : archivoRepository.idsOrdenConArchivo(lista.stream().map(OrdenServicio::getIdOrden).toList());
        return lista.stream().map(e -> OrdenServicioMapper.convertirADTO(e, EstatusFolio.de(e.getActivoOrden(),
                conComprobante.contains(e.getIdOrden())))).toList();
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        OrdenServicio orden = buscarActiva(id);
        orden.setActivoOrden(false);
        repository.saveAndFlush(orden);
    }

    /** Nombres en el orden de la BD (por id), para que la misma lista en otro orden no cuente como cambio. */
    private static List<String> nombres(Collection<Empleado> empleados) {
        return empleados.stream().sorted(Comparator.comparing(Empleado::getIdEmpleado)).map(Empleado::getNombre).toList();
    }

    private static TecnicosAsignadosEvent eventoDeTecnicos(OrdenServicio orden, List<Empleado> tecnicos) {
        return new TecnicosAsignadosEvent(
                tecnicos.stream().map(t -> new TecnicosAsignadosEvent.Tecnico(t.getNombre(), t.getCorreo())).toList(),
                orden.getFolio(), orden.getFechaInstalacion(), orden.getHoraInstalacion(),
                DireccionMapper.textoDireccion(orden.getDireccion()), orden.getCliente().getNombre(),
                orden.getCliente().getTelefono(), orden.getObservaciones());
    }

    /** Resuelve las referencias (RN-08-01 y 02) y reemplaza cabecera e hijos. */
    private void aplicar(OrdenServicio orden, CreateOrUpdateOrdenServicioDTO dto, Empleado responsable) {
        Cliente cliente = exigir(clienteRepository.findById(dto.idCliente()).filter(Cliente::getActivoCliente),
                "El cliente " + dto.idCliente() + NO_DISPONIBLE);
        orden.setCliente(cliente);
        orden.setDireccion(exigir(
                direccionRepository.findByIdDireccionAndClienteIdCliente(dto.idDireccion(), dto.idCliente())
                        .filter(Direccion::getActivoDireccion),
                "La dirección " + dto.idDireccion() + " no existe, está inactiva o no es del cliente"));
        orden.setEmpleado(responsable);
        orden.setMedioContacto(exigir(
                medioContactoRepository.findById(dto.idMedioContacto()).filter(MedioContacto::getActivo),
                "El medio de contacto " + dto.idMedioContacto() + NO_DISPONIBLE));
        orden.setMetodoPago(exigir(
                metodoPagoRepository.findById(dto.idMetodo()).filter(MetodoPago::getActivoMetodo),
                "El método de pago " + dto.idMetodo() + NO_DISPONIBLE));
        orden.setEstatusPago(exigir(estatusPagoRepository.findById(dto.idEstatusPago()),
                "El estatus de pago " + dto.idEstatusPago() + NO_EXISTE));
        orden.setDisponibilidad(dto.idDisponibilidad() == null ? null
                : exigir(disponibilidadRepository.findById(dto.idDisponibilidad()),
                "La disponibilidad " + dto.idDisponibilidad() + NO_EXISTE));
        OrdenServicioMapper.actualizarAPartirDeDTO(orden, dto);

        // Se vacían y llenan las mismas colecciones para que orphanRemoval borre las filas anteriores
        List<OrdenServicioMaterial> materiales = dto.materiales().stream().map(m -> material(m, orden)).toList();
        orden.getPantallas().clear();
        orden.getPantallas().addAll(dto.pantallas().stream()
                .map(p -> OrdenServicioMapper.convertirAEntity(p, orden)).toList());
        orden.getMateriales().clear();
        orden.getMateriales().addAll(materiales);
        orden.getSoportes().clear();
        orden.getSoportes().addAll(dto.soportes().stream()
                .map(s -> OrdenServicioMapper.convertirAEntity(s, orden)).toList());
    }

    private OrdenServicioMaterial material(CreateOrUpdateMaterialDTO dto, OrdenServicio orden) {
        Producto producto = dto.idProducto() == null ? null
                : exigir(productoRepository.findById(dto.idProducto()).filter(Producto::getActivoProducto),
                "El producto " + dto.idProducto() + NO_DISPONIBLE);
        return OrdenServicioMaterial.builder().orden(orden).producto(producto).descripcion(dto.descripcion())
                .cantidad(dto.cantidad()).precioUnitario(dto.precioUnitario()).build();
    }

    /** Guarda, relee el folio y los totales que puso la BD y valida el anticipo contra ellos. */
    private OrdenServicio guardarYRecalcular(OrdenServicio orden) {
        OrdenServicio guardada = repository.saveAndFlush(orden);
        entityManager.refresh(guardada);
        // RN-08-06: la excepción deshace la transacción completa, incluido el contador de folios
        if (guardada.getAnticipo().compareTo(guardada.getTotal()) > 0) {
            throw new ReglaNegocioException("El anticipo no puede ser mayor que el total (" + guardada.getTotal() + ")");
        }
        return guardada;
    }

    private OrdenServicio buscarActiva(Integer id) {
        return repository.findById(id)
                .filter(OrdenServicio::getActivoOrden)
                .orElseThrow(() -> new EntityNotFoundException("La orden de servicio " + id + NO_EXISTE));
    }

    private Empleado buscarTecnicoActivo(Integer id) {
        return exigir(empleadoRepository.findById(id).filter(Empleado::getActivoEmpleado),
                "El empleado " + id + NO_DISPONIBLE);
    }

    private Empleado buscarEmpleadoActivo(Integer id) {
        Empleado empleado = buscarTecnicoActivo(id);
        // RN-08-04: sin sucursal no hay folio
        if (empleado.getSucursal() == null) {
            throw new ReglaNegocioException("El empleado " + id + " no tiene sucursal asignada");
        }
        return empleado;
    }

    private static <T> T exigir(Optional<T> referencia, String mensaje) {
        return referencia.orElseThrow(() -> new ReglaNegocioException(mensaje));
    }
}
