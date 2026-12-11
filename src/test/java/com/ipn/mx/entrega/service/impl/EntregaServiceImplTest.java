package com.ipn.mx.entrega.service.impl;

import com.ipn.mx.catalogo.estatuspago.domain.EstatusPago;
import com.ipn.mx.catalogo.estatuspago.repository.EstatusPagoRepository;
import com.ipn.mx.catalogo.mediocontacto.domain.MedioContacto;
import com.ipn.mx.catalogo.mediocontacto.repository.MedioContactoRepository;
import com.ipn.mx.catalogo.metodopago.domain.MetodoPago;
import com.ipn.mx.catalogo.metodopago.repository.MetodoPagoRepository;
import com.ipn.mx.catalogo.sucursal.domain.Sucursal;
import com.ipn.mx.catalogo.sucursal.repository.SucursalRepository;
import com.ipn.mx.cliente.domain.Cliente;
import com.ipn.mx.cliente.domain.Direccion;
import com.ipn.mx.cliente.repository.ClienteRepository;
import com.ipn.mx.cliente.repository.DireccionRepository;
import com.ipn.mx.empleado.domain.Empleado;
import com.ipn.mx.empleado.repository.EmpleadoRepository;
import com.ipn.mx.entrega.domain.FormatoEntrega;
import com.ipn.mx.entrega.domain.TipoEntrega;
import com.ipn.mx.entrega.dto.CreateOrUpdateDetalleDTO;
import com.ipn.mx.entrega.dto.CreateOrUpdateEntregaDTO;
import com.ipn.mx.entrega.dto.EntregaDTO;
import com.ipn.mx.entrega.repository.FormatoEntregaRepository;
import com.ipn.mx.notificacion.event.EntregaCreadaEvent;
import com.ipn.mx.producto.repository.ProductoRepository;
import com.ipn.mx.utilerias.exception.ReglaNegocioException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import com.ipn.mx.historial.dto.CambioDTO;
import com.ipn.mx.archivo.repository.ArchivoRepository;
import com.ipn.mx.historial.service.HistorialService;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class EntregaServiceImplTest {

    @Mock private FormatoEntregaRepository repository;
    @Mock private ClienteRepository clienteRepository;
    @Mock private DireccionRepository direccionRepository;
    @Mock private EmpleadoRepository empleadoRepository;
    @Mock private MedioContactoRepository medioContactoRepository;
    @Mock private MetodoPagoRepository metodoPagoRepository;
    @Mock private EstatusPagoRepository estatusPagoRepository;
    @Mock private SucursalRepository sucursalRepository;
    @Mock private ProductoRepository productoRepository;
    @Mock private EntityManager entityManager;
    @Mock private ApplicationEventPublisher publicador;
    @Mock private HistorialService historial;
    @Mock private ArchivoRepository archivoRepository;
    @InjectMocks private EntregaServiceImpl service;

    private final Cliente cliente = Cliente.builder().idCliente(1).nombre("Carlos").activoCliente(true).build();
    private final Direccion direccion = Direccion.builder().idDireccion(1).direccion("Av. Hidalgo 120")
            .colonia("Centro").ciudad("Texcoco").cp("56100").activoDireccion(true).cliente(cliente).build();
    private final Sucursal texcoco = Sucursal.builder().idSucursal(1).nombre("Texcoco").prefijoFolio("TX")
            .activoSucursal(true).build();
    private final Empleado ana = empleado(2, texcoco);

    @BeforeEach
    void referenciasValidas() {
        when(clienteRepository.findById(1)).thenReturn(Optional.of(cliente));
        when(direccionRepository.findByIdDireccionAndClienteIdCliente(1, 1)).thenReturn(Optional.of(direccion));
        when(empleadoRepository.findById(2)).thenReturn(Optional.of(ana));
        when(sucursalRepository.findById(1)).thenReturn(Optional.of(texcoco));
        when(medioContactoRepository.findById(1))
                .thenReturn(Optional.of(MedioContacto.builder().idMedioContacto(1).activo(true).build()));
        when(metodoPagoRepository.findById(1))
                .thenReturn(Optional.of(MetodoPago.builder().idMetodo(1).activoMetodo(true).build()));
        when(estatusPagoRepository.findById(1))
                .thenReturn(Optional.of(EstatusPago.builder().idEstatusPago(1).build()));
        when(repository.saveAndFlush(any())).thenAnswer(i -> i.getArgument(0));
    }

    @Test
    void calculaIvaYTotalComoElScript() {
        // TX-0003: 199.99 + 2 × 99.99 + 150 de envío; IVA 87.9952 → 88.00
        EntregaDTO creada = service.save(dto(TipoEntrega.Domicilio, 1, null, "0", "637.97"));

        assertThat(creada.iva()).isEqualByComparingTo("88.00");
        assertThat(creada.total()).isEqualByComparingTo("637.97");
        verify(publicador).publishEvent(any(EntregaCreadaEvent.class));
        verify(historial).registrarEntrega(any(), eq("Creación"), eq(List.of()));
    }

    @Test
    void alPasarASucursalRegistraTipoDireccionYSucursal() {
        service.save(dto(TipoEntrega.Domicilio, 1, null, "0", "0"));
        ArgumentCaptor<FormatoEntrega> guardada = ArgumentCaptor.forClass(FormatoEntrega.class);
        verify(repository).saveAndFlush(guardada.capture());
        FormatoEntrega entrega = guardada.getValue();
        entrega.setIdEntrega(1);
        entrega.setFolio("TX-0003");
        entrega.setFecha(LocalDate.now());
        when(repository.findById(1)).thenReturn(Optional.of(entrega));

        service.update(1, dto(TipoEntrega.Sucursal, null, 1, "0", "0"));

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<CambioDTO>> cambios = ArgumentCaptor.forClass(List.class);
        verify(historial).registrarEntrega(eq(1), eq("Edición"), cambios.capture());
        assertThat(cambios.getValue()).containsExactly(
                new CambioDTO("Tipo de entrega", "A domicilio", "En sucursal"),
                new CambioDTO("Dirección", "Av. Hidalgo 120, Col. Centro, Texcoco, C.P. 56100", null),
                new CambioDTO("Sucursal de entrega", null, "Texcoco"));
    }

    @Test
    void aceptaEntregaEnSucursalSinDireccion() {
        EntregaDTO creada = service.save(dto(TipoEntrega.Sucursal, null, 1, "0", "0"));

        assertThat(creada.idSucursalEntrega()).isEqualTo(1);
        assertThat(creada.idDireccion()).isNull();
    }

    @Test
    void rechazaDestinoQueNoCorrespondeAlTipo() {
        assertRegla(dto(TipoEntrega.Sucursal, 1, 1, "0", "0"), "no admite idDireccion");
        assertRegla(dto(TipoEntrega.Sucursal, null, null, "0", "0"), "requiere idSucursalEntrega");
        assertRegla(dto(TipoEntrega.Domicilio, null, null, "0", "0"), "requiere idDireccion");
        assertRegla(dto(TipoEntrega.Envio, 1, 1, "0", "0"), "no admite idSucursalEntrega");
    }

    @Test
    void rechazaDescuentoYAnticipoExcedidosSinGuardar() {
        assertRegla(dto(TipoEntrega.Domicilio, 1, null, "399.98", "0"), "descuento");
        assertRegla(dto(TipoEntrega.Domicilio, 1, null, "0", "637.98"), "anticipo");
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void noAceptaFechaAnteriorNiVendedorDeOtraSucursalAlActualizar() {
        FormatoEntrega entrega = FormatoEntrega.builder().idEntrega(1).folio("PL-0001").activoEntrega(true)
                .fecha(LocalDate.now().plusYears(1)).vendedor(empleado(4, null)).build();
        when(repository.findById(1)).thenReturn(Optional.of(entrega));
        CreateOrUpdateEntregaDTO cambio = dto(TipoEntrega.Domicilio, 1, null, "0", "0");

        assertThatThrownBy(() -> service.update(1, cambio))
                .isInstanceOf(ReglaNegocioException.class).hasMessageContaining("fecha de entrega");
        entrega.setFecha(LocalDate.now().minusDays(1));
        assertThatThrownBy(() -> service.update(1, cambio))
                .isInstanceOf(ReglaNegocioException.class).hasMessageContaining("PL-0001");
    }

    @Test
    void borraEnLogicoYLaEntregaDejaDeExistir() {
        FormatoEntrega entrega = FormatoEntrega.builder().idEntrega(1).activoEntrega(true).build();
        when(repository.findById(1)).thenReturn(Optional.of(entrega));

        service.delete(1);

        assertThat(entrega.getActivoEntrega()).isFalse();
        assertThatThrownBy(() -> service.delete(1)).isInstanceOf(EntityNotFoundException.class);
    }

    private void assertRegla(CreateOrUpdateEntregaDTO dto, String texto) {
        assertThatThrownBy(() -> service.save(dto))
                .isInstanceOf(ReglaNegocioException.class).hasMessageContaining(texto);
    }

    private static Empleado empleado(int id, Sucursal sucursal) {
        return Empleado.builder().idEmpleado(id).nombre("Empleado " + id).activoEmpleado(true).sucursal(sucursal)
                .build();
    }

    private static CreateOrUpdateEntregaDTO dto(TipoEntrega tipo, Integer idDireccion, Integer idSucursalEntrega,
                                                String descuento, String anticipo) {
        return new CreateOrUpdateEntregaDTO(tipo, LocalDate.now(), null, new BigDecimal(descuento),
                new BigDecimal("150"), new BigDecimal("0.16"), new BigDecimal(anticipo), 1, 2, 1, 1,
                idSucursalEntrega, idDireccion, 1, 1,
                List.of(new CreateOrUpdateDetalleDTO(null, "NB-X200", 1, new BigDecimal("199.99")),
                        new CreateOrUpdateDetalleDTO(null, "MK-1442", 2, new BigDecimal("99.99"))));
    }

    @Test
    void elEstatusDependeDeLosComprobantesYSeCalculaPorLotes() {
        EntregaDTO creada = service.save(dto(TipoEntrega.Domicilio, 1, null, "0", "0"));
        assertThat(creada.estatus()).isEqualTo("Pendiente");

        ArgumentCaptor<FormatoEntrega> guardada = ArgumentCaptor.forClass(FormatoEntrega.class);
        verify(repository).saveAndFlush(guardada.capture());
        FormatoEntrega entrega = guardada.getValue();
        entrega.setIdEntrega(1);
        when(repository.findById(1)).thenReturn(Optional.of(entrega));
        when(archivoRepository.existsByEntregaIdEntregaAndActivoArchivoTrue(1)).thenReturn(true);
        assertThat(service.findById(1).estatus()).isEqualTo("Completada");

        when(repository.findByActivoEntregaTrue(any())).thenReturn(List.of(entrega));
        when(archivoRepository.idsEntregaConArchivo(List.of(1))).thenReturn(Set.of());
        assertThat(service.findAll()).extracting(EntregaDTO::estatus).containsExactly("Pendiente");
    }
}
