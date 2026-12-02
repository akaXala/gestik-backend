# Spec 06 — Clientes y direcciones (CRUD)
**Estado:** En implementación · **Rúbrica:** Lógica de negocio con CRUD de todas las entidades (15), Swagger UI (10) · **Depende de:** Specs 01, 02 y 05 (mismo patrón de capas)

## Objetivo
Registrar a los clientes y sus direcciones, y localizarlos por teléfono. Las órdenes de servicio y las entregas (specs 08 y 09) toman de aquí al cliente, el domicilio y el correo al que se notifica.

## Historias de usuario
- Como vendedor quiero buscar un cliente por su teléfono, para no capturarlo dos veces.
- Como vendedor quiero dar de alta y corregir clientes y sus domicilios, para levantar órdenes y entregas.
- Como administrador quiero dar de baja clientes y domicilios sin perder el historial.
- Como profesor quiero probar los dos CRUD y la búsqueda en Swagger con ejemplos que funcionan.

## Requisitos funcionales
- **RF-06-01:** DEBEN existir listar, consultar, crear, actualizar y eliminar para `/clientes`.
- **RF-06-02:** DEBEN existir los mismos cinco para las direcciones, siempre anidadas: `/clientes/{id}/direcciones`.
- **RF-06-03:** Un cliente sale como `{idCliente, nombre, empresa, telefono, correo}`. Una dirección sale como `{idDireccion, direccion, colonia, ciudad, cp, referencias, idCliente}`.
- **RF-06-04:** `GET /clientes?telefono={10 dígitos}` DEBE devolver los clientes activos con ese teléfono exacto. Sin el parámetro devuelve todos los activos.
- **RF-06-05:** Los listados DEBEN devolver solo registros activos, ordenados por id; una lista vacía es `200 []`. `GET /{id}` de un registro inexistente o inactivo responde 404.
- **RF-06-06:** `POST` → 201 con `MensajeResponse` y el registro en `datos`; `PUT` → 200 con `MensajeResponse`; `DELETE` → 204 sin cuerpo y **borrado lógico** (`activo_cliente`, `activo_direccion`).
- **RF-06-07:** Validaciones, con mensajes en español (400):

  | Campo | Obligatorio | Regla |
  |---|---|---|
  | cliente `nombre` | sí | máx. 150 |
  | `empresa` | no | máx. 100 |
  | `telefono` | sí | exactamente 10 dígitos |
  | `correo` | no | formato de correo, máx. 120 |
  | `direccion` (calle y número) | sí | máx. 150 |
  | `colonia`, `ciudad` | sí | máx. 75 |
  | `cp` | sí | exactamente 5 dígitos |
  | `referencias` | no | máx. 250 |

- **RF-06-08:** Todo texto se guarda sin espacios al inicio ni al final; un campo opcional vacío o en blanco se guarda como nulo.
- **RF-06-09:** Todos los endpoints DEBEN quedar documentados en Swagger (códigos de respuesta, `@Parameter`, ejemplos válidos) y con el comentario de la URL de prueba.

## Reglas de negocio
- **RN-06-01:** Los endpoints de direcciones exigen un cliente activo; si no existe o está inactivo, 404 «El cliente 9 no existe».
- **RN-06-02:** Una dirección solo se ve y se modifica a través de su dueño. Si no existe, está inactiva o es de otro cliente, 404 «La dirección 3 no existe para el cliente 1».
- **RN-06-03:** El dueño de una dirección no cambia: `idCliente` sale de la ruta y no viene en el cuerpo.
- **RN-06-04:** Dar de baja un cliente o una dirección no afecta a las órdenes y entregas que ya los usan. Las direcciones de un cliente dado de baja quedan inaccesibles (RN-06-01) sin cambiar su propio estado.
- **RN-06-05:** `?telefono=` con algo distinto de 10 dígitos responde 400; un teléfono válido sin coincidencias responde `200 []`.
- **RN-06-06:** Un registro inactivo no se reactiva por la API.
- **RN-06-07:** Toda la lógica vive en el servicio; los controllers no tienen `try/catch` ni conocen repositorios ni entidades. Los logs no registran teléfonos ni correos completos.

## Contrato de la API
Rutas bajo `/api/v1/gestik`.

| Método | Ruta | Entrada | Respuesta OK | Errores |
|---|---|---|---|---|
| GET | `/clientes` y `/clientes?telefono=` | — | 200 lista | 400 (teléfono mal formado) |
| GET | `/clientes/{id}` | — | 200 | 400 · 404 |
| POST | `/clientes` | `{nombre, empresa?, telefono, correo?}` | 201 | 400 |
| PUT | `/clientes/{id}` | igual que `POST` | 200 | 400 · 404 |
| DELETE | `/clientes/{id}` | — | 204 | 400 · 404 |
| GET | `/clientes/{id}/direcciones` | — | 200 lista | 400 · 404 |
| GET | `/clientes/{id}/direcciones/{idDireccion}` | — | 200 | 400 · 404 |
| POST | `/clientes/{id}/direcciones` | `{direccion, colonia, ciudad, cp, referencias?}` | 201 | 400 · 404 |
| PUT | `/clientes/{id}/direcciones/{idDireccion}` | igual que `POST` | 200 | 400 · 404 |
| DELETE | `/clientes/{id}/direcciones/{idDireccion}` | — | 204 | 400 · 404 |

Todos pueden responder además 500.

## Criterios de aceptación
**Local** *(perfil `local`, BD en la nube; las pruebas usan nombres `ZZ-prueba-…` y se limpian al final)*
- **CA-06-01:** Sin variables de entorno ni BD, `./mvnw -q verify` termina sin errores.
- **CA-06-02:** Con los datos del script, `GET /clientes` devuelve 3 y `GET /clientes/1/direcciones` devuelve 2.
- **CA-06-03:** `?telefono=5512345678` devuelve solo a Carlos Ramírez Soto; `?telefono=0000000000` devuelve `200 []`; `?telefono=123` y `?telefono=abcdefghij` devuelven 400.
- **CA-06-04:** `POST /clientes` válido devuelve 201; con `empresa` y `correo` vacíos se guardan nulos; los espacios sobrantes se recortan. Cada regla de RF-06-07 incumplida devuelve 400.
- **CA-06-05:** `PUT /clientes/{id}` cambia los datos (200, visible en `GET`); id inexistente, 404.
- **CA-06-06:** El ciclo `POST` → `GET` → `PUT` → `DELETE` de una dirección de prueba funciona; `cp` de 4 dígitos o letras devuelve 400.
- **CA-06-07:** `GET`, `PUT` y `DELETE` de `/clientes/1/direcciones/3` (es del cliente 2) devuelven 404 y la dirección no cambia; las direcciones de un cliente inexistente devuelven 404.
- **CA-06-08:** `DELETE /clientes/{id}` devuelve 204; después el cliente y sus direcciones dan 404, no sale en el listado ni en la búsqueda, y un segundo `DELETE` da 404.
- **CA-06-09:** Swagger muestra «Clientes» y «Direcciones» con 5 operaciones cada una, con ejemplos que funcionan.
- **CA-06-10:** Tras las pruebas solo quedan los datos del script (3 clientes, 4 direcciones).

**Docker**
- **CA-06-11:** El contenedor responde `UP` y `GET /api/v1/gestik/clientes/1/direcciones` devuelve 2.

**Render** *(después del merge)*
- **CA-06-12:** En la URL pública funcionan la búsqueda por teléfono y un ciclo `POST` → `GET` → `DELETE` de un cliente de prueba.

## Fuera de alcance
Paginación, búsqueda por nombre o empresa, reactivar registros, alta de cliente y direcciones en una sola petición, pruebas unitarias nuevas, seguridad (spec 11).

## Supuestos y preguntas abiertas
- **S1 — Teléfono repetido permitido.** La BD no lo declara único (una empresa puede compartir número); por eso la búsqueda devuelve una lista.
- **S2 — Cliente sin direcciones.** Es válido; el cliente se crea solo y las direcciones se agregan después.
- **S3 — Baja de cliente sin bloqueo.** Se permite aunque tenga órdenes o entregas, porque el borrado es lógico (RN-06-04).
- **S4 — Datos personales expuestos.** Hasta la spec 11 cualquiera con la URL pública puede leer, cambiar o dar de baja clientes. Hoy solo hay datos de ejemplo; no capturen datos reales mientras tanto.
- **S5 — Filas de prueba.** Las pruebas escriben en la BD en la nube con nombres `ZZ-prueba-…` y al final se borran con `DELETE` (primero direcciones, luego clientes). **Tu aprobación cubre esas escrituras y esa limpieza.**
