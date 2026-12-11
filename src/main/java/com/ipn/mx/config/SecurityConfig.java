package com.ipn.mx.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.web.servlet.HandlerExceptionResolver;

/**
 * HTTP Basic sin estado y permisos por rol (matriz de la spec 11). Los roles se reconocen por su nombre en la BD.
 * Lo que no aparece en una regla anterior a la última queda solo para el administrador.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String ADMINISTRADOR = "Administrador";
    private static final String VENDEDOR = "Vendedor";
    private static final String TECNICO = "Técnico";
    private static final String API = "/api/v1/gestik";

    @Bean
    public SecurityFilterChain filtros(HttpSecurity http,
                                       @Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolver) {
        // Los errores se resuelven en GlobalExceptionHandler. El 401 va sin WWW-Authenticate para que
        // el navegador no abra su ventana de login encima de Swagger.
        AuthenticationEntryPoint noAutenticado = (peticion, respuesta, ex) ->
                resolver.resolveException(peticion, respuesta, null, ex);
        AccessDeniedHandler sinPermiso = (peticion, respuesta, ex) ->
                resolver.resolveException(peticion, respuesta, null, ex);

        return http
                // API sin sesión ni cookies: no hay nada que un CSRF pueda aprovechar
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(reglas -> reglas
                        .requestMatchers("/actuator/health/**", "/documentacion/**", "/swagger-ui/**",
                                "/v3/api-docs/**", "/error").permitAll()
                        .requestMatchers(API + "/auth/me").authenticated()
                        .requestMatchers(API + "/usuarios/**", API + "/roles/**", API + "/notificaciones/**")
                        .hasAuthority(ADMINISTRADOR)
                        .requestMatchers(API + "/productos/inactivos", API + "/empleados/inactivos",
                                API + "/ordenes-servicio/canceladas", API + "/entregas/canceladas").hasAuthority(ADMINISTRADOR)
                        .requestMatchers(HttpMethod.GET, API + "/**").hasAnyAuthority(ADMINISTRADOR, VENDEDOR, TECNICO)
                        .requestMatchers(HttpMethod.POST, API + "/ordenes-servicio/*/archivos",
                                API + "/entregas/*/archivos").hasAnyAuthority(ADMINISTRADOR, VENDEDOR, TECNICO)
                        .requestMatchers(API + "/clientes/**", API + "/ordenes-servicio/**", API + "/entregas/**",
                                API + "/archivos/**").hasAnyAuthority(ADMINISTRADOR, VENDEDOR)
                        .anyRequest().hasAuthority(ADMINISTRADOR))
                .httpBasic(basic -> basic.authenticationEntryPoint(noAutenticado))
                .exceptionHandling(e -> e.authenticationEntryPoint(noAutenticado).accessDeniedHandler(sinPermiso))
                .build();
    }
}
