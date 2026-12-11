package com.ipn.mx.archivo.service.impl;

import com.ipn.mx.archivo.domain.Archivo;
import com.ipn.mx.archivo.dto.ArchivoDTO;
import com.ipn.mx.archivo.repository.ArchivoRepository;
import com.ipn.mx.empleado.repository.EmpleadoRepository;
import com.ipn.mx.entrega.repository.FormatoEntregaRepository;
import com.ipn.mx.ordenservicio.domain.OrdenServicio;
import com.ipn.mx.ordenservicio.repository.OrdenServicioRepository;
import com.ipn.mx.utilerias.exception.ConflictoException;
import com.ipn.mx.utilerias.exception.ReglaNegocioException;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ArchivoServiceImplTest {

    private static final byte[] PDF = "%PDF-1.4 prueba".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] PNG = {(byte) 0x89, 0x50, 0x4E, 0x47, 1};
    private static final byte[] JPG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 1};

    @Mock private ArchivoRepository repository;
    @Mock private OrdenServicioRepository ordenRepository;
    @Mock private FormatoEntregaRepository entregaRepository;
    @Mock private EmpleadoRepository empleadoRepository;
    @InjectMocks private ArchivoServiceImpl service;

    private final OrdenServicio orden = OrdenServicio.builder().idOrden(1).activoOrden(true).build();

    @BeforeEach
    void ordenActiva() {
        when(ordenRepository.findById(1)).thenReturn(Optional.of(orden));
        when(repository.saveAndFlush(any())).thenAnswer(i -> i.getArgument(0));
    }

    @Test
    void detectaElTipoPorElContenidoYCalculaLaHuella() {
        ArchivoDTO pdf = subir("foto.jpg", PDF);

        assertThat(pdf.tipoMime()).isEqualTo("application/pdf");
        assertThat(pdf.tamanoBytes()).isEqualTo(PDF.length);
        assertThat(pdf.hashSha256()).matches("[0-9a-f]{64}");
        assertThat(subir("a", PNG).tipoMime()).isEqualTo("image/png");
        assertThat(subir("a", JPG).tipoMime()).isEqualTo("image/jpeg");
    }

    @Test
    void laFechaDeSubidaEsLaHoraDeMexico() {
        LocalDateTime ahora = LocalDateTime.now(ZoneId.of("America/Mexico_City"));

        assertThat(subir("ticket.pdf", PDF).fechaSubida()).isCloseTo(ahora, within(1, ChronoUnit.MINUTES));
    }

    @Test
    void limpiaElNombre() {
        assertThat(subir("C:\\fotos\\../instalación \"sala\"\n.pdf", PDF).nombreOriginal())
                .isEqualTo("instalación sala.pdf");
        assertThat(subir("carpeta/", PNG).nombreOriginal()).isEqualTo("archivo.png");
        assertThat(subir("x".repeat(300), PDF).nombreOriginal()).hasSize(255);
    }

    @Test
    void rechazaVacioYTiposNoAdmitidos() {
        assertThatThrownBy(() -> subir("a.pdf", new byte[0]))
                .isInstanceOf(ReglaNegocioException.class).hasMessageContaining("vacío");
        byte[] texto = "hola".getBytes(StandardCharsets.US_ASCII);
        assertThatThrownBy(() -> subir("a.jpg", texto))
                .isInstanceOf(ReglaNegocioException.class).hasMessageContaining("JPEG");
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void rechazaElMismoContenidoEnElMismoFolio() {
        when(repository.existsByOrdenIdOrdenAndHashSha256AndActivoArchivoTrue(eq(1), anyString())).thenReturn(true);

        assertThatThrownBy(() -> subir("a.pdf", PDF)).isInstanceOf(ConflictoException.class);
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void unFolioEliminadoNoTieneArchivos() {
        orden.setActivoOrden(false);
        when(repository.findById(7)).thenReturn(Optional.of(Archivo.builder().orden(orden).activoArchivo(true).build()));

        assertThatThrownBy(() -> subir("a.pdf", PDF)).isInstanceOf(EntityNotFoundException.class);
        assertThatThrownBy(() -> service.listarDeOrden(1)).isInstanceOf(EntityNotFoundException.class);
        assertThatThrownBy(() -> service.descargar(7)).isInstanceOf(EntityNotFoundException.class);
    }

    private ArchivoDTO subir(String nombre, byte[] contenido) {
        return service.subirAOrden(1, new MockMultipartFile("archivo", nombre, "text/plain", contenido), null);
    }
}
