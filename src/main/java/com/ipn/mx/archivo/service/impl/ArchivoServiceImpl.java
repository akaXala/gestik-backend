package com.ipn.mx.archivo.service.impl;

import com.ipn.mx.archivo.domain.Archivo;
import com.ipn.mx.archivo.dto.ArchivoDTO;
import com.ipn.mx.archivo.dto.ArchivoDescargaDTO;
import com.ipn.mx.archivo.mapper.ArchivoMapper;
import com.ipn.mx.archivo.repository.ArchivoRepository;
import com.ipn.mx.archivo.service.ArchivoService;
import com.ipn.mx.archivo.service.ProcesadorArchivo;
import com.ipn.mx.empleado.domain.Empleado;
import com.ipn.mx.empleado.repository.EmpleadoRepository;
import com.ipn.mx.entrega.domain.FormatoEntrega;
import com.ipn.mx.entrega.repository.FormatoEntregaRepository;
import com.ipn.mx.ordenservicio.domain.OrdenServicio;
import com.ipn.mx.ordenservicio.repository.OrdenServicioRepository;
import com.ipn.mx.utilerias.exception.ConflictoException;
import com.ipn.mx.utilerias.exception.ReglaNegocioException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.function.Predicate;

@Service
@RequiredArgsConstructor
public class ArchivoServiceImpl implements ArchivoService {

    private static final String NO_EXISTE = " no existe";
    /** RN-18-01: la hora de México la pone la app; el DEFAULT de la BD tomaría la zona de la JVM (UTC en Render). */
    private static final ZoneId ZONA = ZoneId.of("America/Mexico_City");

    private final ArchivoRepository repository;
    private final OrdenServicioRepository ordenRepository;
    private final FormatoEntregaRepository entregaRepository;
    private final EmpleadoRepository empleadoRepository;

    @Override
    @Transactional
    public ArchivoDTO subirAOrden(Integer idOrden, MultipartFile archivo, Integer idEmpleado) {
        OrdenServicio orden = buscarOrdenActiva(idOrden);
        return guardar(Archivo.builder().orden(orden), archivo, idEmpleado,
                hash -> repository.existsByOrdenIdOrdenAndHashSha256AndActivoArchivoTrue(idOrden, hash));
    }

    @Override
    @Transactional
    public ArchivoDTO subirAEntrega(Integer idEntrega, MultipartFile archivo, Integer idEmpleado) {
        FormatoEntrega entrega = buscarEntregaActiva(idEntrega);
        return guardar(Archivo.builder().entrega(entrega), archivo, idEmpleado,
                hash -> repository.existsByEntregaIdEntregaAndHashSha256AndActivoArchivoTrue(idEntrega, hash));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ArchivoDTO> listarDeOrden(Integer idOrden) {
        buscarOrdenActiva(idOrden);
        return repository.listarDeOrden(idOrden);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ArchivoDTO> listarDeEntrega(Integer idEntrega) {
        buscarEntregaActiva(idEntrega);
        return repository.listarDeEntrega(idEntrega);
    }

    @Override
    @Transactional(readOnly = true)
    public ArchivoDescargaDTO descargar(Integer id) {
        Archivo archivo = buscarActivo(id);
        return new ArchivoDescargaDTO(archivo.getNombreOriginal(), archivo.getTipoMime(), archivo.getContenido());
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        Archivo archivo = buscarActivo(id);
        archivo.setActivoArchivo(false);
        repository.saveAndFlush(archivo);
    }

    private ArchivoDTO guardar(Archivo.ArchivoBuilder nuevo, MultipartFile archivo, Integer idEmpleado,
                               Predicate<String> yaExiste) {
        byte[] contenido = leer(archivo);
        ProcesadorArchivo.Tipo tipo = ProcesadorArchivo.detectarTipo(contenido);
        String hash = ProcesadorArchivo.sha256(contenido);
        // RN-10-03: el esquema no tiene UNIQUE, la regla vive aquí
        if (yaExiste.test(hash)) {
            throw new ConflictoException("Ese archivo ya está adjunto a este folio");
        }
        Archivo guardado = repository.saveAndFlush(nuevo
                .nombreOriginal(ProcesadorArchivo.limpiarNombre(archivo.getOriginalFilename(), tipo))
                .tipoMime(tipo.mime())
                .tamanoBytes((long) contenido.length)
                .hashSha256(hash)
                .contenido(contenido)
                .empleado(buscarEmpleado(idEmpleado))
                .activoArchivo(true)
                .fechaSubida(LocalDateTime.now(ZONA))
                .build());
        return ArchivoMapper.convertirADTO(guardado);
    }

    private static byte[] leer(MultipartFile archivo) {
        if (archivo.isEmpty()) {
            throw new ReglaNegocioException("El archivo está vacío");
        }
        try {
            return archivo.getBytes();
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer el archivo subido", e);
        }
    }

    private Empleado buscarEmpleado(Integer id) {
        if (id == null) {
            return null;
        }
        return empleadoRepository.findById(id)
                .filter(Empleado::getActivoEmpleado)
                .orElseThrow(() -> new ReglaNegocioException("El empleado " + id + " no existe o está inactivo"));
    }

    private OrdenServicio buscarOrdenActiva(Integer id) {
        return ordenRepository.findById(id)
                .filter(OrdenServicio::getActivoOrden)
                .orElseThrow(() -> new EntityNotFoundException("La orden de servicio " + id + NO_EXISTE));
    }

    private FormatoEntrega buscarEntregaActiva(Integer id) {
        return entregaRepository.findById(id)
                .filter(FormatoEntrega::getActivoEntrega)
                .orElseThrow(() -> new EntityNotFoundException("La entrega " + id + NO_EXISTE));
    }

    /** RN-10-04: los archivos de un folio eliminado tampoco existen. */
    private Archivo buscarActivo(Integer id) {
        return repository.findById(id)
                .filter(Archivo::getActivoArchivo)
                .filter(a -> a.getOrden() == null ? a.getEntrega().getActivoEntrega() : a.getOrden().getActivoOrden())
                .orElseThrow(() -> new EntityNotFoundException("El archivo " + id + NO_EXISTE));
    }
}
