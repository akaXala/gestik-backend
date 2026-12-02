# Spec 07 — Personal: empleados y usuarios (CRUD)
**Estado:** En implementación · **Rúbrica:** Lógica de negocio con CRUD de todas las entidades (15), Swagger UI (10) · **Depende de:** Specs 01, 02, 04 (sucursales y roles) y 06

## Objetivo
Administrar al personal: los empleados (responsables, vendedores e instaladores) y las cuentas de usuario con su rol. Las specs 08 y 09 toman de aquí al empleado cuya sucursal genera el folio y el correo de cada técnico.

## Historias de usuario
- Como administrador quiero dar de alta empleados con su sucursal, para asignarles órdenes y entregas.
- Como administrador quiero crear usuarios con rol y ligarlos a un empleado, para darle acceso.
- Como administrador quiero dar de baja a un empleado y que su acceso quede cerrado.

## Requisitos funcionales
- **RF-07-01:** DEBEN existir listar, consultar, crear, actualizar y eliminar para `/usuarios` y para `/empleados`.
- **RF-07-02:** Un usuario sale como `{idUsuario, nombreUsuario, idRol, nombreRol}`. **Ni la contraseña ni su hash salen en ninguna respuesta.**
- **RF-07-03:** Un empleado sale como `{idEmpleado, nombre, correo, idSucursal, nombreSucursal, idUsuario, nombreUsuario}`; los dos últimos son nulos si no tiene acceso.
- **RF-07-04:** La contraseña DEBE guardarse como hash BCrypt de costo 10, igual que los datos del script.
- **RF-07-05:** Listados solo con activos, ordenados por id; `GET /{id}` inexistente o inactivo → 404. `POST` → 201, `PUT` → 200, `DELETE` → 204 con borrado lógico.
- **RF-07-06:** Validaciones (400, mensajes en español):

  | Campo | Obligatorio | Regla |
  |---|---|---|
  | `nombreUsuario` | sí | 3 a 50; solo letras sin acento, números, `.`, `_`, `-` |
  | `password` | al crear; opcional al actualizar | mínimo 8 caracteres, máximo 72 bytes, no solo espacios |
  | `idRol` | sí | rol activo |
  | empleado `nombre` | sí | máx. 75 |
  | `correo` | no | formato de correo, máx. 120 |
  | `idSucursal` | sí | sucursal activa |
  | `idUsuario` | no | usuario activo y sin otro empleado |

- **RF-07-07:** Un `nombreUsuario` repetido (también contra inactivos) → 409.
- **RF-07-08:** Endpoints documentados en Swagger con códigos, `@Parameter` y ejemplos válidos, y con el comentario de la URL de prueba.

## Reglas de negocio
- **RN-07-01:** Un `PUT` de usuario sin `password` conserva el hash actual; con `password` lo reemplaza. La contraseña no se recorta.
- **RN-07-02:** `idRol`, `idSucursal` e `idUsuario` inexistentes o inactivos → 400 con mensaje claro.
- **RN-07-03:** Un usuario pertenece a un solo empleado: si ya está ligado a otro → 400.
- **RN-07-04:** Dar de baja un empleado da de baja también a su usuario.
- **RN-07-05:** Dar de baja un usuario lo desliga de su empleado, que sigue activo y puede recibir otro.
- **RN-07-06:** El `PUT` de empleado reemplaza todo: si se omite `idUsuario`, se desliga (el usuario sigue activo).
- **RN-07-07:** Ningún log contiene contraseñas ni hashes, **tampoco los valores rechazados por la validación**. Se corrige además el registro de valores rechazados detectado en la spec 06.

## Contrato de la API
Rutas bajo `/api/v1/gestik`. Todos pueden responder además 500.

| Método | Ruta | Entrada | OK | Errores |
|---|---|---|---|---|
| GET | `/usuarios` | — | 200 | — |
| GET | `/usuarios/{id}` | — | 200 | 400 · 404 |
| POST | `/usuarios` | `{nombreUsuario, password, idRol}` | 201 | 400 · 409 |
| PUT | `/usuarios/{id}` | `{nombreUsuario, password?, idRol}` | 200 | 400 · 404 · 409 |
| DELETE | `/usuarios/{id}` | — | 204 | 400 · 404 |
| GET | `/empleados` | — | 200 | — |
| GET | `/empleados/{id}` | — | 200 | 400 · 404 |
| POST | `/empleados` | `{nombre, correo?, idSucursal, idUsuario?}` | 201 | 400 · 409 |
| PUT | `/empleados/{id}` | igual que `POST` | 200 | 400 · 404 · 409 |
| DELETE | `/empleados/{id}` | — | 204 | 400 · 404 |

## Criterios de aceptación
**Local** *(perfil `local`, BD en la nube; filas `ZZ-prueba-…` / `zz-prueba-…` que se borran al final)*
- **CA-07-01:** `./mvnw -q verify` sin variables ni BD termina sin errores, incluida la prueba del servicio de usuarios.
- **CA-07-02:** Con los datos del script, `GET /usuarios` y `GET /empleados` devuelven 6 cada uno, sin ningún campo de contraseña.
- **CA-07-03:** `POST /usuarios` válido → 201; en la BD el hash empieza con `$2`, mide 60 y no es la contraseña. Cada regla de RF-07-06 incumplida → 400; nombre repetido → 409.
- **CA-07-04:** `PUT /usuarios/{id}` sin `password` deja el mismo hash; con `password` lo cambia.
- **CA-07-05:** `POST` y `PUT /empleados` funcionan con y sin usuario; sucursal o usuario inexistente o inactivo, y usuario de otro empleado → 400.
- **CA-07-06:** `DELETE /empleados/{id}` → 204; el empleado y su usuario dan 404.
- **CA-07-07:** `DELETE /usuarios/{id}` de un empleado → 204; el empleado sigue activo con `idUsuario` nulo.
- **CA-07-08:** Tras las pruebas, el log no contiene ninguna de las contraseñas usadas (válidas ni rechazadas) ni `$2a$`.
- **CA-07-09:** Swagger muestra «Usuarios» y «Empleados» con 5 operaciones cada uno y ejemplos que funcionan.
- **CA-07-10:** Al final quedan solo los 6 usuarios y 6 empleados del script, activos.

**Docker**
- **CA-07-11:** Contenedor `UP`, `GET /empleados` devuelve 6 y un `POST /usuarios` inválido no deja la contraseña en `docker logs`.

**Render** *(después del merge)*
- **CA-07-12:** En la URL pública funciona un ciclo usuario → empleado → baja del empleado, con limpieza al final.

## Fuera de alcance
Login, permisos por rol y `/auth/me` (spec 11); cambio de contraseña con la anterior; recuperación por correo; reactivar registros; bloquear la baja de roles o sucursales con personal; paginación.

## Supuestos y preguntas abiertas
- **S1 — Dependencia nueva** (aprobada): solo `spring-security-crypto`; no protege ningún endpoint.
- **S2 — Contraseña:** el máximo es de 72 **bytes** (límite de BCrypt); las letras acentuadas cuentan doble.
- **S3 — Formato de `nombreUsuario`:** restringido para no dar problemas con HTTP Basic en la spec 11. Los 6 usuarios actuales lo cumplen.
- **S4 — Una prueba unitaria** del servicio de usuarios (hash y conservación en el `PUT`), aunque CLAUDE.md §9 no la exige: es manejo de contraseñas.
- **S5 — Endpoints abiertos** hasta la spec 11: cualquiera con la URL puede crear administradores o cambiar contraseñas.
- **S6 — Escrituras en la nube:** tu aprobación cubre las pruebas y el `DELETE` de las filas de prueba.
