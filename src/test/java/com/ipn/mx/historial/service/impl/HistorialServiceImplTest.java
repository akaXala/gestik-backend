package com.ipn.mx.historial.service.impl;

import com.ipn.mx.empleado.domain.Empleado;
import com.ipn.mx.empleado.repository.EmpleadoRepository;
import com.ipn.mx.entrega.domain.FormatoEntrega;
import com.ipn.mx.entrega.repository.FormatoEntregaRepository;
import com.ipn.mx.historial.domain.AccionHistorial;
import com.ipn.mx.historial.domain.HistorialFolio;
import com.ipn.mx.historial.dto.CambioDTO;
import com.ipn.mx.historial.dto.HistorialDTO;
import com.ipn.mx.historial.repository.HistorialFolioRepository;
import com.ipn.mx.ordenservicio.domain.OrdenServicio;
import com.ipn.mx.ordenservicio.repository.OrdenServicioRepository;
import com.ipn.mx.usuario.domain.Usuario;
import com.ipn.mx.usuario.repository.UsuarioRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class HistorialServiceImplTest {

    @Mock private HistorialFolioRepository repository;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private EmpleadoRepository empleadoRepository;
    @Mock private OrdenServicioRepository ordenRepository;
    @Mock private FormatoEntregaRepository entregaRepository;
    @InjectMocks private HistorialServiceImpl service;

    private final Usuario ana = Usuario.builder().idUsuario(7).nombreUsuario("amartinezh").build();
    private final List<CambioDTO> cambios = List.of(new CambioDTO("Nombre", "Carlos", "Carlos Ramírez"));

    @BeforeEach
    void sesion() {
        SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken("amartinezh", null));
        when(usuarioRepository.findByNombreUsuario("amartinezh")).thenReturn(Optional.of(ana));
    }

    @AfterEach
    void limpiar() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void laCreacionSeRegistraSinCambiosConElUsuarioDeLaPeticion() {
        service.registrarOrden(4, AccionHistorial.CREACION, List.of());

        ArgumentCaptor<HistorialFolio> guardada = ArgumentCaptor.forClass(HistorialFolio.class);
        verify(repository).save(guardada.capture());
        assertThat(guardada.getValue().getIdOrden()).isEqualTo(4);
        assertThat(guardada.getValue().getIdEntrega()).isNull();
        assertThat(guardada.getValue().getUsuario()).isSameAs(ana);
        assertThat(guardada.getValue().getAccion()).isEqualTo("Creación");
        assertThat(guardada.getValue().getCambios()).isEmpty();
        assertThat(guardada.getValue().getFecha()).isNotNull();
    }

    @Test
    void unaEdicionSinCambiosNoRegistraNada() {
        service.registrarEntrega(3, AccionHistorial.EDICION, List.of());
        service.registrarOrden(4, AccionHistorial.TECNICOS, List.of());

        verify(repository, never()).save(any());
        verify(usuarioRepository, never()).findByNombreUsuario(any());
    }

    @Test
    void laCorreccionDelClienteSeAnotaEnCadaFolioActivo() {
        when(ordenRepository.findByClienteIdClienteAndActivoOrdenTrue(5)).thenReturn(List.of(
                OrdenServicio.builder().idOrden(1).build(), OrdenServicio.builder().idOrden(2).build()));
        when(entregaRepository.findByClienteIdClienteAndActivoEntregaTrue(5))
                .thenReturn(List.of(FormatoEntrega.builder().idEntrega(3).build()));

        service.registrarCliente(5, cambios);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<HistorialFolio>> guardadas = ArgumentCaptor.forClass(List.class);
        verify(repository).saveAll(guardadas.capture());
        assertThat(guardadas.getValue()).extracting(HistorialFolio::getIdOrden, HistorialFolio::getIdEntrega,
                HistorialFolio::getAccion).containsExactly(
                org.assertj.core.groups.Tuple.tuple(1, null, "Cliente"),
                org.assertj.core.groups.Tuple.tuple(2, null, "Cliente"),
                org.assertj.core.groups.Tuple.tuple(null, 3, "Cliente"));
        verify(usuarioRepository, times(1)).findByNombreUsuario("amartinezh");
    }

    @Test
    void unaDireccionSinFoliosNoRegistraNada() {
        when(ordenRepository.findByDireccionIdDireccionAndActivoOrdenTrue(8)).thenReturn(List.of());
        when(entregaRepository.findByDireccionIdDireccionAndActivoEntregaTrue(8)).thenReturn(List.of());

        service.registrarDireccion(8, cambios);

        verify(repository, never()).saveAll(anyList());
    }

    @Test
    void elHistorialDeUnaOrdenCanceladaResponde404() {
        when(ordenRepository.findById(4)).thenReturn(Optional.of(OrdenServicio.builder().idOrden(4).activoOrden(false).build()));

        assertThatThrownBy(() -> service.findByOrden(4)).isInstanceOf(EntityNotFoundException.class)
                .hasMessage("La orden de servicio 4 no existe");
    }

    @Test
    void elHistorialTraeElEmpleadoDeCadaUsuario() {
        when(entregaRepository.findById(3)).thenReturn(Optional.of(FormatoEntrega.builder().idEntrega(3).activoEntrega(true).build()));
        when(repository.findByIdEntregaOrderByFechaDescIdHistorialDesc(3)).thenReturn(List.of(
                HistorialFolio.builder().idHistorial(2).usuario(ana).accion("Edición").cambios(cambios).build(),
                HistorialFolio.builder().idHistorial(1).usuario(ana).accion("Creación").cambios(List.of()).build()));
        when(empleadoRepository.findByUsuarioIdUsuario(7))
                .thenReturn(Optional.of(Empleado.builder().nombre("Ana Martínez").build()));

        List<HistorialDTO> historial = service.findByEntrega(3);

        assertThat(historial).extracting(HistorialDTO::idHistorial, HistorialDTO::nombreUsuario, HistorialDTO::nombreEmpleado)
                .containsExactly(org.assertj.core.groups.Tuple.tuple(2, "amartinezh", "Ana Martínez"),
                        org.assertj.core.groups.Tuple.tuple(1, "amartinezh", "Ana Martínez"));
        verify(empleadoRepository, times(1)).findByUsuarioIdUsuario(7);
    }
}
