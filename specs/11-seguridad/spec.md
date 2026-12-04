# Spec 11 — Seguridad (autenticación y permisos por rol)
**Estado:** En implementación · **Rúbrica:** Extra (aprobado por el usuario); toca Swagger UI y Despliegue · **Depende de:** Specs 02 a 10

## Objetivo
Cerrar la API pública: solo el personal con usuario activo puede usarla, y cada rol hace únicamente lo que le corresponde.

## Historias de usuario
- Como administrador quiero que solo yo gestione usuarios, personal y catálogos, para que nadie más cambie la configuración.
- Como vendedor quiero registrar clientes, órdenes y entregas.
- Como técnico quiero consultar los folios y subir evidencias.
- Como profesor quiero iniciar sesión desde Swagger y probar la API.

## Requisitos funcionales
- **RF-11-01:** Todo `/api/v1/**` DEBE exigir HTTP Basic con un usuario de la tabla `usuarios`, validando la contraseña contra su hash BCrypt.
- **RF-11-02:** `/actuator/health`, Swagger UI y el JSON de OpenAPI DEBEN seguir públicos.
- **RF-11-03:** `GET /api/v1/gestik/auth/me` DEBE devolver el `UsuarioDTO` del usuario autenticado (`idUsuario`, `nombreUsuario`, `idRol`, `nombreRol`), sin el hash.
- **RF-11-04:** El sistema DEBE autorizar según el rol, con la matriz de abajo.
- **RF-11-05:** 401 y 403 DEBEN responder con el formato `ErrorResponse`, en español.
- **RF-11-06:** Swagger DEBE tener el botón *Authorize* y documentar 401 y 403 en los endpoints protegidos.
- **RF-11-07:** La API es sin estado: sin sesión ni cookies.

## Reglas de negocio
- **RN-11-01:** Un usuario inactivo, o con el rol inactivo, no puede autenticarse (401).
- **RN-11-02:** Usuario inexistente y contraseña incorrecta dan la misma respuesta.
- **RN-11-03:** Los cambios de contraseña, rol o baja aplican desde la siguiente petición.
- **RN-11-04:** Un rol distinto de los tres de la matriz solo puede usar `/auth/me`.
- **RN-11-05:** Contraseñas, hashes y la cabecera `Authorization` nunca se registran en logs.

### Matriz de permisos
| Recurso | Administrador | Vendedor | Técnico |
|---|---|---|---|
| `/auth/me` | ✔ | ✔ | ✔ |
| Catálogos (sucursales, métodos de pago, medios de contacto, estatus de pago, disponibilidades), categorías, productos | todo | leer | leer |
| Empleados | todo | leer | leer |
| Usuarios y roles | todo | — | — |
| Clientes y direcciones | todo | todo | leer |
| Órdenes de servicio (incluye técnicos) | todo | todo | leer |
| Entregas | todo | todo | leer |
| Archivos | todo | todo | leer y subir |
| `/notificaciones/prueba` | ✔ | — | — |

## Contrato de la API
| Método | Ruta | Entrada | Respuesta OK | Errores |
|---|---|---|---|---|
| GET | `/api/v1/gestik/auth/me` | cabecera `Authorization: Basic` | 200 `UsuarioDTO` | 401 |
| (todos) | `/api/v1/**` | cabecera `Authorization: Basic` | igual que hoy | además 401 y 403 |

## Criterios de aceptación
- CA-11-01: Sin credenciales, `GET /api/v1/gestik/clientes` → 401 con `ErrorResponse`.
- CA-11-02: Contraseña incorrecta, usuario inexistente o usuario dado de baja → 401 con el mismo mensaje.
- CA-11-03: Con credenciales válidas, `GET /auth/me` → 200 con usuario y rol, sin hash.
- CA-11-04: Administrador: el CRUD funciona igual que antes (201, 200, 204).
- CA-11-05: Vendedor: crea un cliente (201); `GET /usuarios` y `POST /productos` → 403.
- CA-11-06: Técnico: `GET /ordenes-servicio` → 200 y sube una evidencia (201); `POST /clientes` → 403.
- CA-11-07: Health, Swagger UI y `/v3/api-docs` → 200 sin credenciales.
- CA-11-08: En Swagger, tras *Authorize*, «Try it out» funciona; 401 y 403 aparecen documentados.
- CA-11-09: Crear una orden autenticado sigue enviando los correos; el log no contiene contraseñas.
- CA-11-10: `./mvnw -q verify`, Sonar sin issues abiertos y `docker run` pasan.

## Fuera de alcance
JWT, OAuth, formulario de login, recuperación o cambio propio de contraseña, bloqueo por intentos, CORS, restringir al técnico a sus propios folios.

## Supuestos y preguntas abiertas
- **S1:** Los roles se reconocen por su nombre (`Administrador`, `Vendedor`, `Técnico`); renombrar uno le quita sus permisos.
- **S2:** No se cambia el esquema ni el DML.
- **S3:** No se impide que el administrador se dé de baja a sí mismo; se recuperaría desde la BD.
- **S4:** La rama `spec/11-seguridad` es solo local hasta que todo funcione; si no, se descarta (decisión del usuario).
- **S5:** El profesor usa un usuario propio de la aplicación (`profesor`, rol Administrador), creado por la API; no se añade al script. Las credenciales se guardan en `docs/accesos.local.md`, ignorado por git (decisión del usuario).
- **S6:** El usuario aprobó la spec y pidió implementar hasta dejarla lista para probar; el plan se escribió sin una pausa de aprobación aparte.
