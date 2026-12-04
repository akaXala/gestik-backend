# Plan 11 — Seguridad

## Archivos a crear / modificar
- `pom.xml`: `spring-security-crypto` → `spring-boot-starter-security`; `spring-boot-starter-security-test` (test).
- `config/SecurityConfig` (nueva): `SecurityFilterChain` sin estado, CSRF apagado, HTTP Basic y la matriz.
- `usuario/service/impl/UsuarioDetailsService` (nueva) y `UsuarioRepository.findByNombreUsuario` con `@EntityGraph("rol")`.
- `usuario/controller/AuthController` (nuevo) y `UsuarioService.findByNombre`.
- `GlobalExceptionHandler`: `AuthenticationException` → 401, `AccessDeniedException` → 403.
- `OpenApiConfig`: esquema `basic` global. `EjemplosErrorCustomizer`: agrega 401 y 403 a todas las operaciones.

## Modelo
Sin cambios de esquema.

## Decisiones técnicas
- El filtro delega en `HandlerExceptionResolver`, así 401 y 403 salen del handler global (descartado: serializar JSON a mano).
- 401 sin `WWW-Authenticate`: evita la ventana de login del navegador, que se queda con la credencial y estorba a *Authorize*.
- CSRF apagado: API sin sesión ni cookies.
- Reglas en un solo lugar (`SecurityConfig`), no `@PreAuthorize` por método. Lo no listado queda solo para Administrador.
- La documentación 401/403 se agrega por customizer, sin tocar los controllers.

## Riesgos
- Cada petición hace una consulta y un BCrypt; aceptable para este volumen.
- Pruebas `@WebMvcTest` existentes: se les apagan los filtros.

## Verificación
`SecurityConfigTest` (matriz y 401), y CA-11-01…10 con `curl` en local y Docker.
