# Plan 07 — Personal: empleados y usuarios

## Archivos a crear / modificar
| Paquete | Clases |
|---|---|
| `com.ipn.mx.usuario` | `domain/Usuario`, `repository/UsuarioRepository`, `dto/{UsuarioDTO, CreateUsuarioDTO, UpdateUsuarioDTO}`, `mapper/UsuarioMapper`, `service/UsuarioService` e `impl`, `controller/UsuarioController` |
| `com.ipn.mx.empleado` | `domain/Empleado`, `repository/EmpleadoRepository`, `dto/{EmpleadoDTO, CreateOrUpdateEmpleadoDTO}`, `mapper/EmpleadoMapper`, `service/EmpleadoService` e `impl`, `controller/EmpleadoController` |
| `com.ipn.mx.config` | `PasswordConfig` (bean `PasswordEncoder` = `BCryptPasswordEncoder`) |

Se modifican `pom.xml` (`spring-security-crypto`, versión del padre), `application.properties` (`spring.mvc.log-resolved-exception=false`) y `GestikApplicationTests` (dos `@MockitoBean`). Prueba nueva: `UsuarioServiceImplTest`. Sin cambios de esquema.

## Modelo: entidades y mapeo JPA
| Entidad (tabla) | Atributos |
|---|---|
| `Usuario` (`usuarios`) | `idUsuario`, `nombreUsuario` (50, único), `passwordHash` (`password_hash`, 250), `activoUsuario`, `rol` (`@ManyToOne` LAZY, `id_rol`) |
| `Empleado` (`empleados`) | `idEmpleado`, `nombre` (75), `activoEmpleado`, `correo` (120), `sucursal` (`@ManyToOne` LAZY, `id_sucursal`, nullable en la BD), `usuario` (`@OneToOne` LAZY, `id_usuario`, único, nullable) |

## DTOs y validaciones
- Dos DTOs de entrada para usuario (como en sucursales), porque `password` es obligatorio solo al crear. Crear: `@NotBlank @Size(min = 8, max = 72)`. Actualizar: `@Size(min = 8, max = 72)` + `@Pattern` que exige algún carácter visible.
- `nombreUsuario`: `@Pattern("^[A-Za-z0-9._-]{3,50}$")`; se recorta en el constructor compacto. `password` **no** se recorta.
- Empleado: igual que cliente para `nombre` y `correo`; `idSucursal` `@NotNull`.

## Lógica del servicio
- **Usuario, crear:** validar rol activo → validar `password.getBytes(UTF_8).length <= 72` (si no, 400; BCrypt lanzaría 500) → `encoder.encode` → `saveAndFlush` (409 por `UNIQUE`).
- **Usuario, actualizar:** `buscarActivo`; cambia nombre y rol; solo si `password != null` se vuelve a cifrar.
- **Usuario, eliminar:** `activoUsuario = false` y, si hay empleado con ese usuario, `setUsuario(null)` (RN-07-05).
- **Empleado, crear/actualizar:** sucursal activa; si viene `idUsuario`: usuario activo y `findByUsuarioIdUsuario` vacío o igual al propio empleado (RN-07-03).
- **Empleado, eliminar:** `activoEmpleado = false` y, si tiene usuario, `activoUsuario = false` (RN-07-04).
- **Consultas:** listados con `@EntityGraph` (`rol`; `sucursal` y `usuario`) por `open-in-view=false`.

## Decisiones técnicas (y alternativas descartadas)
- **`spring-security-crypto` y no `starter-security`:** el starter cerraría todos los endpoints antes de la spec 11.
- **`log-resolved-exception=false`:** DevTools lo activa y Spring imprime la excepción con los valores rechazados. El handler global ya registra cada error sin valores.
- **Los DTOs con contraseña nunca se pasan a un log** (el `toString` de un `record` la incluye).

## Riesgos
- **Contraseña en logs:** cubierto por CA-07-08 y CA-07-11.
- **Endpoints abiertos** (S5).
- Una sucursal o rol dados de baja siguen apareciendo en el personal que ya los tenía; al editarlo hay que escoger uno activo.

## Verificación
| CA | Cómo |
|---|---|
| 01 | `./mvnw -q verify` |
| 02–07, 09 | Script de peticiones HTTP contra el perfil `local`; hashes con `psql` |
| 08 | Buscar en el log las contraseñas usadas y `$2a$` |
| 10 | `psql`: borrar filas de prueba (empleados antes que usuarios) y contar |
| 11 | `docker build`, `docker run --env-file .env`, `docker logs` |
| 12 | Peticiones a Render tras el merge |
