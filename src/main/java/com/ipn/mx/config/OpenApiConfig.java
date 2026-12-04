package com.ipn.mx.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Metadatos de la documentación OpenAPI (Swagger UI en /documentacion/swagger-ui.html).
 */
@Configuration
public class OpenApiConfig {

    private static final String ESQUEMA = "basicAuth";

    @Value("${app.url-render}")
    private String urlRender;

    // Render define RENDER_EXTERNAL_URL; si existe, estamos desplegados y ese servidor va primero.
    @Value("${RENDER_EXTERNAL_URL:}")
    private String urlRenderDetectada;

    @Bean
    public OpenAPI gestikOpenAPI() {
        Server local = new Server().url("http://localhost:8080").description("Servidor local");
        Server render = new Server().url(urlRender).description("Servidor en Render");
        // Swagger UI usa el primer servidor por defecto, así «Try it out» apunta al entorno actual.
        List<Server> servidores = urlRenderDetectada.isBlank() ? List.of(local, render) : List.of(render, local);

        return new OpenAPI()
                .info(new Info()
                        .title("GESTIK API")
                        .version("2.0.0")
                        .description("API REST del sistema gestor de folios de servicio (instalación de pantallas) "
                                + "y de entrega para una MiPyME con las sucursales Texcoco (TX) y Plutarco (PL). "
                                + "Para probar los endpoints pulsa «Authorize» con un usuario de la aplicación; "
                                + "las credenciales se entregan por separado.")
                        .contact(new Contact().name("Arath Jiménez Xala y Karina Pozos Cabrera - ESCOM-IPN, grupo 7CM2")))
                .servers(servidores)
                .components(new Components().addSecuritySchemes(ESQUEMA,
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("basic")))
                .addSecurityItem(new SecurityRequirement().addList(ESQUEMA));
    }
}
