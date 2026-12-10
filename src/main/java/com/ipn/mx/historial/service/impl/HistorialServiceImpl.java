package com.ipn.mx.historial.service.impl;

import com.ipn.mx.empleado.domain.Empleado;
import com.ipn.mx.empleado.repository.EmpleadoRepository;
import com.ipn.mx.entrega.domain.FormatoEntrega;
import com.ipn.mx.entrega.repository.FormatoEntregaRepository;
import com.ipn.mx.historial.domain.AccionHistorial;
import com.ipn.mx.historial.domain.HistorialFolio;
import com.ipn.mx.historial.dto.CambioDTO;
import com.ipn.mx.historial.dto.HistorialDTO;
import com.ipn.mx.historial.mapper.HistorialMapper;
import com.ipn.mx.historial.repository.HistorialFolioRepository;
import com.ipn.mx.historial.service.HistorialService;
import com.ipn.mx.ordenservicio.domain.OrdenServicio;
import com.ipn.mx.ordenservicio.repository.OrdenServicioRepository;
import com.ipn.mx.usuario.domain.Usuario;
import com.ipn.mx.usuario.repository.UsuarioRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class HistorialServiceImpl implements HistorialService {

    private static final String NO_EXISTE = " no existe";
    /** RN-16-09: la hora del historial es la de México, aunque el servidor esté en otra zona. */
    private static final ZoneId ZONA = ZoneId.of("America/Mexico_City");

    private final HistorialFolioRepository repository;
    private final UsuarioRepository usuarioRepository;
    private final EmpleadoRepository empleadoRepository;
    private final OrdenServicioRepository ordenRepository;
    private final FormatoEntregaRepository entregaRepository;

    @Override
    @Transactional
    public void registrarOrden(Integer idOrden, String accion, List<CambioDTO> cambios) {
        if (hayQueRegistrar(accion, cambios)) {
            repository.save(entrada(usuarioActual(), accion, cambios).idOrden(idOrden).build());
        }
    }

    @Override
    @Transactional
    public void registrarEntrega(Integer idEntrega, String accion, List<CambioDTO> cambios) {
        if (hayQueRegistrar(accion, cambios)) {
            repository.save(entrada(usuarioActual(), accion, cambios).idEntrega(idEntrega).build());
        }
    }

    @Override
    @Transactional
    public void registrarCliente(Integer idCliente, List<CambioDTO> cambios) {
        registrarEnFolios(AccionHistorial.CLIENTE, cambios,
                ordenRepository.findByClienteIdClienteAndActivoOrdenTrue(idCliente),
                entregaRepository.findByClienteIdClienteAndActivoEntregaTrue(idCliente));
    }

    @Override
    @Transactional
    public void registrarDireccion(Integer idDireccion, List<CambioDTO> cambios) {
        registrarEnFolios(AccionHistorial.DIRECCION, cambios,
                ordenRepository.findByDireccionIdDireccionAndActivoOrdenTrue(idDireccion),
                entregaRepository.findByDireccionIdDireccionAndActivoEntregaTrue(idDireccion));
    }

    @Override
    @Transactional(readOnly = true)
    public List<HistorialDTO> findByOrden(Integer idOrden) {
        ordenRepository.findById(idOrden).filter(OrdenServicio::getActivoOrden)
                .orElseThrow(() -> new EntityNotFoundException("La orden de servicio " + idOrden + NO_EXISTE));
        return convertir(repository.findByIdOrdenOrderByFechaDescIdHistorialDesc(idOrden));
    }

    @Override
    @Transactional(readOnly = true)
    public List<HistorialDTO> findByEntrega(Integer idEntrega) {
        entregaRepository.findById(idEntrega).filter(FormatoEntrega::getActivoEntrega)
                .orElseThrow(() -> new EntityNotFoundException("La entrega " + idEntrega + NO_EXISTE));
        return convertir(repository.findByIdEntregaOrderByFechaDescIdHistorialDesc(idEntrega));
    }

    private void registrarEnFolios(String accion, List<CambioDTO> cambios,
                                   List<OrdenServicio> ordenes, List<FormatoEntrega> entregas) {
        if (cambios.isEmpty() || (ordenes.isEmpty() && entregas.isEmpty())) {
            return;
        }
        Usuario usuario = usuarioActual();
        repository.saveAll(Stream.concat(
                ordenes.stream().map(o -> entrada(usuario, accion, cambios).idOrden(o.getIdOrden()).build()),
                entregas.stream().map(e -> entrada(usuario, accion, cambios).idEntrega(e.getIdEntrega()).build()))
                .toList());
    }

    private static boolean hayQueRegistrar(String accion, List<CambioDTO> cambios) {
        return AccionHistorial.CREACION.equals(accion) || !cambios.isEmpty();
    }

    private static HistorialFolio.HistorialFolioBuilder entrada(Usuario usuario, String accion, List<CambioDTO> cambios) {
        return HistorialFolio.builder().usuario(usuario).accion(accion).cambios(cambios)
                .fecha(LocalDateTime.now(ZONA));
    }

    /** RN-16-04: el usuario de las credenciales de la petición. */
    private Usuario usuarioActual() {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
        String nombre = autenticacion == null ? null : autenticacion.getName();
        return usuarioRepository.findByNombreUsuario(nombre)
                .orElseThrow(() -> new IllegalStateException("No hay un usuario autenticado para el historial"));
    }

    private List<HistorialDTO> convertir(List<HistorialFolio> entradas) {
        // Un usuario suele aparecer en varias entradas: su empleado se busca una sola vez
        Map<Integer, String> empleados = new HashMap<>();
        return entradas.stream().map(h -> HistorialMapper.convertirADTO(h, empleados.computeIfAbsent(
                h.getUsuario().getIdUsuario(),
                id -> empleadoRepository.findByUsuarioIdUsuario(id).map(Empleado::getNombre).orElse(null))))
                .toList();
    }
}
