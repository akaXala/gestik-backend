package com.ipn.mx.config;

import com.ipn.mx.catalogo.rol.domain.Rol;
import com.ipn.mx.usuario.domain.Usuario;
import com.ipn.mx.usuario.repository.UsuarioRepository;
import com.ipn.mx.usuario.service.impl.UsuarioDetailsService;
import com.ipn.mx.utilerias.exception.ErroresPruebaController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Matriz de la spec 11. Las rutas no tienen controller en esta rebanada: 404 significa «autorizado». */
@WebMvcTest(ErroresPruebaController.class)
@Import({SecurityConfig.class, PasswordConfig.class, UsuarioDetailsService.class})
class SecurityConfigTest {

    private static final String CLAVE = "clave-de-prueba";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PasswordEncoder encoder;

    @MockitoBean
    private UsuarioRepository repository;

    @BeforeEach
    void usuarios() {
        registrar("admin", "Administrador", true);
        registrar("vendedor", "Vendedor", true);
        registrar("tecnico", "Técnico", true);
        registrar("otro", "Auditor", true);
        registrar("baja", "Administrador", false);
    }

    private void registrar(String nombre, String rol, boolean activo) {
        Usuario usuario = Usuario.builder().nombreUsuario(nombre).passwordHash(encoder.encode(CLAVE))
                .activoUsuario(activo).rol(Rol.builder().nombreRol(rol).activoRol(true).build()).build();
        when(repository.findByNombreUsuario(nombre)).thenReturn(Optional.of(usuario));
    }

    @ParameterizedTest
    @CsvSource({
            "admin, POST, /api/v1/gestik/productos, 404",
            "admin, DELETE, /api/v1/gestik/usuarios/1, 404",
            "vendedor, POST, /api/v1/gestik/clientes, 404",
            "vendedor, PUT, /api/v1/gestik/ordenes-servicio/1/tecnicos, 404",
            "vendedor, DELETE, /api/v1/gestik/archivos/1, 404",
            "vendedor, GET, /api/v1/gestik/usuarios, 403",
            "vendedor, GET, /api/v1/gestik/usuarios/disponible, 403",
            "vendedor, GET, /api/v1/gestik/roles/1, 403",
            "vendedor, POST, /api/v1/gestik/productos, 403",
            "admin, GET, /api/v1/gestik/productos/inactivos, 404",
            "vendedor, GET, /api/v1/gestik/productos/inactivos, 403",
            "admin, PATCH, /api/v1/gestik/productos/1/reactivar, 404",
            "vendedor, PATCH, /api/v1/gestik/productos/1/reactivar, 403",
            "admin, GET, /api/v1/gestik/empleados/inactivos, 404",
            "vendedor, GET, /api/v1/gestik/empleados/inactivos, 403",
            "admin, PATCH, /api/v1/gestik/empleados/1/reactivar, 404",
            "vendedor, PATCH, /api/v1/gestik/empleados/1/reactivar, 403",
            "admin, GET, /api/v1/gestik/ordenes-servicio/canceladas, 404",
            "vendedor, GET, /api/v1/gestik/ordenes-servicio/canceladas, 403",
            "tecnico, GET, /api/v1/gestik/entregas/canceladas, 403",
            "vendedor, POST, /api/v1/gestik/notificaciones/prueba, 403",
            "tecnico, GET, /api/v1/gestik/ordenes-servicio, 404",
            "tecnico, GET, /api/v1/gestik/ordenes-servicio/1/historial, 404",
            "otro, GET, /api/v1/gestik/entregas/1/historial, 403",
            "tecnico, POST, /api/v1/gestik/entregas/1/archivos, 404",
            "tecnico, POST, /api/v1/gestik/clientes, 403",
            "tecnico, DELETE, /api/v1/gestik/archivos/1, 403",
            "otro, GET, /api/v1/gestik/clientes, 403",
            "otro, GET, /api/v1/gestik/auth/me, 404",
            "baja, GET, /api/v1/gestik/clientes, 401",
            "nadie, GET, /api/v1/gestik/clientes, 401"
    })
    void cadaRolSoloHaceLoSuyo(String usuario, String metodo, String ruta, int esperado) throws Exception {
        mockMvc.perform(request(HttpMethod.valueOf(metodo), ruta).with(httpBasic(usuario, CLAVE)))
                .andExpect(status().is(esperado));
    }

    @ParameterizedTest
    @CsvSource({"/api/v1/gestik/clientes, 401", "/api/v1/gestik/entregas/1/historial, 401", "/v3/api-docs, 404", "/actuator/health, 404"})
    void sinCredencialesSoloPasaLoPublico(String ruta, int esperado) throws Exception {
        mockMvc.perform(request(HttpMethod.GET, ruta)).andExpect(status().is(esperado));
    }
}
