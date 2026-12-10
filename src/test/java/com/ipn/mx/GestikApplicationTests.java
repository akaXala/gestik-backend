package com.ipn.mx;

import com.ipn.mx.archivo.repository.ArchivoRepository;
import com.ipn.mx.catalogo.disponibilidad.repository.DisponibilidadRepository;
import com.ipn.mx.catalogo.estatuspago.repository.EstatusPagoRepository;
import com.ipn.mx.catalogo.mediocontacto.repository.MedioContactoRepository;
import com.ipn.mx.catalogo.metodopago.repository.MetodoPagoRepository;
import com.ipn.mx.catalogo.rol.repository.RolRepository;
import com.ipn.mx.catalogo.sucursal.repository.SucursalRepository;
import com.ipn.mx.cliente.repository.ClienteRepository;
import com.ipn.mx.cliente.repository.DireccionRepository;
import com.ipn.mx.empleado.repository.EmpleadoRepository;
import com.ipn.mx.entrega.repository.FormatoEntregaRepository;
import com.ipn.mx.historial.repository.HistorialFolioRepository;
import com.ipn.mx.ordenservicio.repository.OrdenServicioRepository;
import com.ipn.mx.producto.repository.CategoriaProductoRepository;
import com.ipn.mx.producto.repository.ProductoRepository;
import com.ipn.mx.usuario.repository.UsuarioRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/**
 * Comprueba que el contexto arranca (sin BD) con toda la configuración de la fundación.
 * El perfil test no tiene JPA, así que el EntityManager y los repositorios se simulan; cada spec agrega los suyos aquí.
 */
@SpringBootTest
@ActiveProfiles("test")
@MockitoBean(types = {
        EntityManager.class,
        SucursalRepository.class,
        MetodoPagoRepository.class,
        MedioContactoRepository.class,
        EstatusPagoRepository.class,
        DisponibilidadRepository.class,
        RolRepository.class,
        CategoriaProductoRepository.class,
        ProductoRepository.class,
        ClienteRepository.class,
        DireccionRepository.class,
        UsuarioRepository.class,
        EmpleadoRepository.class,
        OrdenServicioRepository.class,
        FormatoEntregaRepository.class,
        ArchivoRepository.class,
        HistorialFolioRepository.class
})
class GestikApplicationTests {

    @Test
    void contextLoads() {
    }

}
