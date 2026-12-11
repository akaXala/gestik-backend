package com.ipn.mx.ordenservicio.service.impl;

import com.ipn.mx.catalogo.disponibilidad.repository.DisponibilidadRepository;
import com.ipn.mx.catalogo.estatuspago.domain.EstatusPago;
import com.ipn.mx.catalogo.estatuspago.repository.EstatusPagoRepository;
import com.ipn.mx.catalogo.mediocontacto.domain.MedioContacto;
import com.ipn.mx.catalogo.mediocontacto.repository.MedioContactoRepository;
import com.ipn.mx.catalogo.metodopago.domain.MetodoPago;
import com.ipn.mx.catalogo.metodopago.repository.MetodoPagoRepository;
import com.ipn.mx.catalogo.sucursal.domain.Sucursal;
import com.ipn.mx.cliente.domain.Cliente;
import com.ipn.mx.cliente.domain.Direccion;
import com.ipn.mx.cliente.repository.ClienteRepository;
import com.ipn.mx.cliente.repository.DireccionRepository;
import com.ipn.mx.empleado.domain.Empleado;
import com.ipn.mx.empleado.repository.EmpleadoRepository;
import com.ipn.mx.historial.dto.CambioDTO;
import com.ipn.mx.archivo.repository.ArchivoRepository;
import com.ipn.mx.historial.service.HistorialService;
import com.ipn.mx.notificacion.event.OrdenServicioCreadaEvent;
import com.ipn.mx.notificacion.event.TecnicosAsignadosEvent;
import com.ipn.mx.ordenservicio.domain.OrdenServicio;
import com.ipn.mx.ordenservicio.dto.AsignarTecnicosDTO;
import com.ipn.mx.ordenservicio.dto.CreateOrUpdateOrdenServicioDTO;
import com.ipn.mx.ordenservicio.dto.OrdenServicioDTO;
import com.ipn.mx.ordenservicio.repository.OrdenServicioRepository;
import com.ipn.mx.producto.repository.ProductoRepository;
import com.ipn.mx.utilerias.exception.ReglaNegocioException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class OrdenServicioServiceImplTest {

    @Mock private OrdenServicioRepository repository;
    @Mock private ClienteRepository clienteRepository;
    @Mock private DireccionRepository direccionRepository;
    @Mock private EmpleadoRepository empleadoRepository;
    @Mock private MedioContactoRepository medioContactoRepository;
    @Mock private MetodoPagoRepository metodoPagoRepository;
    @Mock private EstatusPagoRepository estatusPagoRepository;
    @Mock private DisponibilidadRepository disponibilidadRepository;
    @Mock private ProductoRepository productoRepository;
    @Mock private EntityManager entityManager;
    @Mock private ApplicationEventPublisher publicador;
    @Mock private HistorialService historial;
    @Mock private ArchivoRepository archivoRepository;
    @InjectMocks private OrdenServicioServiceImpl service;

    private final Cliente cliente = Cliente.builder().idCliente(1).nombre("Carlos").telefono("5512345678")
            .correo("carlos@example.com").activoCliente(true).build();
    private final Direccion direccion = Direccion.builder().idDireccion(1).direccion("Av. Hidalgo 120")
            .colonia("Centro").ciudad("Texcoco").cp("56100").activoDireccion(true).cliente(cliente).build();
    private final Empleado ana = empleado(2, "TX");

    @BeforeEach
    void referenciasValidas() {
        when(clienteRepository.findById(1)).thenReturn(Optional.of(cliente));
        when(direccionRepository.findByIdDireccionAndClienteIdCliente(1, 1)).thenReturn(Optional.of(direccion));
        when(empleadoRepository.findById(2)).thenReturn(Optional.of(ana));
        when(medioContactoRepository.findById(1))
                .thenReturn(Optional.of(MedioContacto.builder().idMedioContacto(1).activo(true).build()));
        when(metodoPagoRepository.findById(1))
                .thenReturn(Optional.of(MetodoPago.builder().idMetodo(1).activoMetodo(true).build()));
        when(estatusPagoRepository.findById(1))
                .thenReturn(Optional.of(EstatusPago.builder().idEstatusPago(1).build()));
        when(repository.saveAndFlush(any())).thenAnswer(i -> i.getArgument(0));
        // Simula lo que ponen los triggers
        doAnswer(i -> {
            OrdenServicio o = i.getArgument(0);
            o.setFolio("TX-0005");
            o.setTotal(new BigDecimal("1000.00"));
            return null;
        }).when(entityManager).refresh(any());
    }

    @Test
    void creaYDevuelveElFolioDeLaBaseDeDatos() {
        OrdenServicioDTO creada = service.save(dto(LocalDate.now(), "1000.00", 2));

        assertThat(creada.folio()).isEqualTo("TX-0005");
        assertThat(creada.total()).isEqualByComparingTo("1000.00");
        verify(publicador).publishEvent(any(OrdenServicioCreadaEvent.class));
        verify(historial).registrarOrden(any(), eq("Creación"), eq(List.of()));
    }

    @Test
    void alEditarRegistraSoloLosCamposQueCambiaron() {
        service.save(dto(LocalDate.now(), "0", 2));
        ArgumentCaptor<OrdenServicio> guardada = ArgumentCaptor.forClass(OrdenServicio.class);
        verify(repository).saveAndFlush(guardada.capture());
        OrdenServicio orden = guardada.getValue();
        orden.setIdOrden(1);
        orden.setActivoOrden(true);
        when(repository.findById(1)).thenReturn(Optional.of(orden));

        service.update(1, dto(LocalDate.now().plusDays(1), "500", 2));

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<CambioDTO>> cambios = ArgumentCaptor.forClass(List.class);
        verify(historial).registrarOrden(eq(1), eq("Edición"), cambios.capture());
        assertThat(cambios.getValue()).containsExactly(
                new CambioDTO("Fecha de instalación", LocalDate.now().toString(), LocalDate.now().plusDays(1).toString()),
                new CambioDTO("Anticipo", "0.00", "500.00"));
    }

    @Test
    void siLaEdicionFallaNoRegistraHistorial() {
        OrdenServicio orden = OrdenServicio.builder().idOrden(1).folio("TX-0001").activoOrden(true).empleado(ana).build();
        when(repository.findById(1)).thenReturn(Optional.of(orden));
        when(empleadoRepository.findById(4)).thenReturn(Optional.of(empleado(4, "PL")));
        CreateOrUpdateOrdenServicioDTO cambio = dto(LocalDate.now(), "0", 4);

        assertThatThrownBy(() -> service.update(1, cambio)).isInstanceOf(ReglaNegocioException.class);
        verify(historial, never()).registrarOrden(any(), any(), anyList());
    }

    @Test
    void rechazaFechaPasada() {
        assertRegla(dto(LocalDate.now().minusDays(1), "0", 2), "fecha de instalación");
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void rechazaDireccionQueNoEsDelCliente() {
        when(direccionRepository.findByIdDireccionAndClienteIdCliente(1, 1)).thenReturn(Optional.empty());
        assertRegla(dto(LocalDate.now(), "0", 2), "dirección");
    }

    @Test
    void rechazaClienteInactivo() {
        cliente.setActivoCliente(false);
        assertRegla(dto(LocalDate.now(), "0", 2), "cliente");
    }

    @Test
    void rechazaResponsableSinSucursal() {
        ana.setSucursal(null);
        assertRegla(dto(LocalDate.now(), "0", 2), "sucursal");
    }

    @Test
    void rechazaAnticipoMayorQueElTotal() {
        assertRegla(dto(LocalDate.now(), "1000.01", 2), "anticipo");
        verify(publicador, never()).publishEvent(any(OrdenServicioCreadaEvent.class));
    }

    @Test
    void noCambiaAUnResponsableDeOtraSucursal() {
        OrdenServicio orden = OrdenServicio.builder().idOrden(1).folio("TX-0001").activoOrden(true).empleado(ana).build();
        when(repository.findById(1)).thenReturn(Optional.of(orden));
        when(empleadoRepository.findById(4)).thenReturn(Optional.of(empleado(4, "PL")));
        CreateOrUpdateOrdenServicioDTO cambio = dto(LocalDate.now(), "0", 4);

        assertThatThrownBy(() -> service.update(1, cambio))
                .isInstanceOf(ReglaNegocioException.class).hasMessageContaining("TX-0001");
    }

    @Test
    void asignaTecnicosSinRepetirYRechazaLosInexistentes() {
        OrdenServicio orden = OrdenServicio.builder().idOrden(1).folio("TX-0001").activoOrden(true)
                .cliente(cliente).direccion(direccion).empleado(ana)
                .medioContacto(new MedioContacto()).estatusPago(new EstatusPago()).metodoPago(new MetodoPago()).build();
        when(repository.findById(1)).thenReturn(Optional.of(orden));

        service.asignarTecnicos(1, new AsignarTecnicosDTO(List.of(2, 2)));

        assertThat(orden.getTecnicos()).containsExactly(ana);
        verify(publicador).publishEvent(any(TecnicosAsignadosEvent.class));
        verify(historial).registrarOrden(1, "Técnicos", List.of(new CambioDTO("Técnicos", null, "Empleado 2")));
        AsignarTecnicosDTO desconocido = new AsignarTecnicosDTO(List.of(99));
        assertThatThrownBy(() -> service.asignarTecnicos(1, desconocido))
                .isInstanceOf(ReglaNegocioException.class).hasMessageContaining("99");
    }

    @Test
    void losMismosTecnicosEnOtroOrdenNoSonCambio() {
        Empleado roberto = empleado(3, "TX");
        when(empleadoRepository.findById(3)).thenReturn(Optional.of(roberto));
        OrdenServicio orden = OrdenServicio.builder().idOrden(1).folio("TX-0001").activoOrden(true)
                .cliente(cliente).direccion(direccion).empleado(ana)
                .medioContacto(new MedioContacto()).estatusPago(new EstatusPago()).metodoPago(new MetodoPago()).build();
        orden.getTecnicos().addAll(List.of(ana, roberto));
        when(repository.findById(1)).thenReturn(Optional.of(orden));

        service.asignarTecnicos(1, new AsignarTecnicosDTO(List.of(3, 2)));

        verify(historial).registrarOrden(1, "Técnicos", List.of());
    }

    @Test
    void borraEnLogicoYLaOrdenDejaDeExistir() {
        OrdenServicio orden = OrdenServicio.builder().idOrden(1).activoOrden(true).build();
        when(repository.findById(1)).thenReturn(Optional.of(orden));

        service.delete(1);

        assertThat(orden.getActivoOrden()).isFalse();
        assertThatThrownBy(() -> service.delete(1)).isInstanceOf(EntityNotFoundException.class);
    }

    private void assertRegla(CreateOrUpdateOrdenServicioDTO dto, String texto) {
        assertThatThrownBy(() -> service.save(dto))
                .isInstanceOf(ReglaNegocioException.class).hasMessageContaining(texto);
    }

    private static Empleado empleado(int id, String prefijo) {
        return Empleado.builder().idEmpleado(id).nombre("Empleado " + id).activoEmpleado(true)
                .sucursal(Sucursal.builder().prefijoFolio(prefijo).build()).build();
    }

    private static CreateOrUpdateOrdenServicioDTO dto(LocalDate fecha, String anticipo, int idEmpleado) {
        return new CreateOrUpdateOrdenServicioDTO(fecha, LocalTime.of(10, 0), null, BigDecimal.ZERO, BigDecimal.ZERO,
                new BigDecimal(anticipo), 1, 1, 1, idEmpleado, 1, 1, null, List.of(), List.of(), List.of());
    }

    @Test
    void elEstatusDependeDeLosComprobantesYSeCalculaPorLotes() {
        OrdenServicioDTO creada = service.save(dto(LocalDate.now(), "0", 2));
        assertThat(creada.estatus()).isEqualTo("Pendiente");

        ArgumentCaptor<OrdenServicio> guardada = ArgumentCaptor.forClass(OrdenServicio.class);
        verify(repository).saveAndFlush(guardada.capture());
        OrdenServicio orden = guardada.getValue();
        orden.setIdOrden(1);
        when(repository.findByActivoOrdenTrue(any())).thenReturn(List.of(orden));
        when(archivoRepository.idsOrdenConArchivo(List.of(1))).thenReturn(Set.of(1));

        assertThat(service.findAll()).extracting(OrdenServicioDTO::estatus).containsExactly("Completada");
        // RN-17-04: el listado no pregunta folio por folio
        verify(archivoRepository, never()).existsByOrdenIdOrdenAndActivoArchivoTrue(1);
    }

    @Test
    void lasCanceladasSalenComoCanceladaAunqueTenganComprobante() {
        service.save(dto(LocalDate.now(), "0", 2));
        ArgumentCaptor<OrdenServicio> guardada = ArgumentCaptor.forClass(OrdenServicio.class);
        verify(repository).saveAndFlush(guardada.capture());
        OrdenServicio orden = guardada.getValue();
        orden.setIdOrden(7);
        orden.setActivoOrden(false);
        when(repository.findByActivoOrdenFalse(Sort.by(Sort.Direction.DESC, "idOrden"))).thenReturn(List.of(orden));
        when(archivoRepository.idsOrdenConArchivo(List.of(7))).thenReturn(Set.of(7));

        assertThat(service.findCanceladas()).extracting(OrdenServicioDTO::estatus).containsExactly("Cancelada");
    }
}
