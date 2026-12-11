# Spec 17 ⚡ — Estatus de los folios y listado de cancelados
**Estado:** Verificada · **Modo:** rápido · **Depende de:** specs 08, 09 y 10 · Pedida por el usuario el 2026-12-10 para el dashboard de métricas (spec 08 del front).

# 1. Spec

## Objetivo
El dashboard del administrador necesita saber qué folios están pendientes, cuáles se completaron y cuáles se cancelaron. Hoy la API solo lista los folios activos y no dice si un trabajo se terminó. Esta spec agrega un estatus calculado a cada orden y entrega, y un listado de los folios cancelados.

## Requisitos funcionales
- RF-17-01: `OrdenServicioDTO` y `EntregaDTO` DEBEN traer el campo `estatus` con uno de estos valores: `Pendiente`, `Completada` o `Cancelada`. Lo traen todas las respuestas que ya devuelven esos DTO (listados, consulta por id, alta, edición y técnicos).
- RF-17-02: `GET /ordenes-servicio/canceladas` y `GET /entregas/canceladas` DEBEN responder 200 con los folios dados de baja, del más reciente al más antiguo (por id), con el mismo DTO y `estatus: "Cancelada"`. Sin cancelados, `[]`.
- RF-17-03: Los listados actuales (`GET /ordenes-servicio`, `GET /entregas`) no cambian: siguen trayendo solo los activos.

## Reglas de negocio
- RN-17-01: El estatus se calcula; no se guarda. **Cancelada** = el folio está dado de baja (`activo_orden` / `activo_entrega` en falso). **Completada** = está activo y tiene al menos un comprobante activo (spec 10). **Pendiente** = está activo y sin comprobantes.
- RN-17-02: Si se borra el único comprobante de un folio, este vuelve a `Pendiente`. Subir uno lo pasa a `Completada`. No hay otra forma de cambiar el estatus.
- RN-17-03: Los listados de cancelados son solo para `Administrador`, igual que `/productos/inactivos` y `/empleados/inactivos`.
- RN-17-04: Calcular el estatus de un listado no hace una consulta por folio: se consultan juntos los folios que tienen comprobante.

## Contrato de la API
| Método | Ruta | Respuesta OK | Errores |
|---|---|---|---|
| GET | `/ordenes-servicio/canceladas` | 200 `OrdenServicioDTO[]` | 401 · 403 |
| GET | `/entregas/canceladas` | 200 `EntregaDTO[]` | 401 · 403 |
| (todas las que devuelven el DTO) | — | campo nuevo `estatus` | — |

## Criterios de aceptación
- CA-17-01: Una orden recién creada responde `estatus: "Pendiente"`. Al subirle un comprobante, `GET /ordenes-servicio/{id}` y el listado dicen `Completada`. Al borrar el comprobante, vuelve a `Pendiente`.
- CA-17-02: Lo mismo con una entrega.
- CA-17-03: Al dar de baja una orden y una entrega, aparecen en `/ordenes-servicio/canceladas` y `/entregas/canceladas` con `estatus: "Cancelada"`, primero la más reciente, y ya no aparecen en los listados normales.
- CA-17-04: Un vendedor y un técnico reciben 403 en las rutas `/canceladas`; sin sesión, 401.
- CA-17-05: El listado de órdenes calcula el estatus con un número fijo de consultas, sin importar cuántos folios haya (prueba de servicio con varios folios).
- CA-17-06: `./mvnw -q verify` pasa.

## Fuera de alcance
Fecha de cancelación (la BD no la guarda), marcar como completado a mano, reactivar folios cancelados, filtros por fecha o sucursal en la API, endpoint de métricas agregadas (el front las calcula con los listados).

## Supuestos
- S1 — «Completada» = tiene comprobante (decisión del usuario, 2026-12-10).
- S2 — Cancelados en rutas `/canceladas`, aparte de los listados (decisión del usuario, 2026-12-10).

# 2. Plan
- **Estatus:** un `enum EstatusFolio { Pendiente, Completada, Cancelada }`, que se serializa con su nombre, y el campo `estatus` al final de los dos DTO (records). Los mappers lo reciben como parámetro: los servicios lo calculan con `activo` y con un `Set<Integer>` de ids con comprobante.
- **Consultas en `ArchivoRepository`:** `idsOrdenConArchivo(Collection<Integer> ids)` e `idsEntregaConArchivo(...)` (`select distinct … where activoArchivo = true and … in ?1`) para los listados, y los `exists…` por id para un solo folio.
- **Cancelados:** `findByActivoOrdenFalse(Sort)` y `findByActivoEntregaFalse(Sort)` con el mismo `@EntityGraph` de los listados; ordenados por id descendente. Endpoints con Swagger, declarados antes de `/{id}`.
- **Seguridad:** agregar `/ordenes-servicio/canceladas` y `/entregas/canceladas` a la regla de `ADMINISTRADOR` junto a `/inactivos`, antes de la regla general de `GET`.
- **Pruebas:** servicio (estatus Pendiente, Completada y Cancelada, y listado de cancelados) y `SecurityConfigTest` (vendedor y técnico → 403).
- Sin cambios de base de datos.

# 3. Tareas
- [x] T01 Campo `estatus` en órdenes y entregas, calculado por lotes, con sus pruebas (RF-17-01, 03; RN-17-01, 02, 04) → `feat(folios): estatus calculado de órdenes y entregas [spec-17]`
- [x] T02 Listados `/canceladas` solo para Administrador, con sus pruebas (RF-17-02; RN-17-03) → `feat(folios): listar órdenes y entregas canceladas [spec-17]`
- [x] T03 Sonar: 0 issues abiertos y Quality Gate OK
- [x] T04 Verificar CA-17-01…06 (local → Docker → Render) y registrar el resultado

## Resultado de la verificación
Local (perfil `local`, misma BD de Yugabyte) y Docker, 2026-12-10, sesión de administrador (front en `localhost:4300` con proxy al backend local). Datos: cliente ZZ-prueba-9 (1101), dirección 1001, orden TX-0026 (801), entrega TX-0027 (801).

| CA | Resultado | Evidencia |
|---|---|---|
| CA-17-01 | OK | TX-0026 nace `Pendiente`; con un PNG subido (archivo 401), `GET /ordenes-servicio/801` y el listado dicen `Completada`; al borrar el archivo (204) vuelve a `Pendiente` |
| CA-17-02 | OK | TX-0027: lo mismo con el archivo 402 |
| CA-17-03 | OK | Tras la baja (204) las dos encabezan `/ordenes-servicio/canceladas` (13) y `/entregas/canceladas` (6), todas `Cancelada` y por id descendente; ya no están en los listados normales |
| CA-17-04 | OK | Sin sesión 401 (local y Docker); vendedor y técnico → 403 en `SecurityConfigTest` |
| CA-17-05 | OK (prueba automática) | `OrdenServicioServiceImplTest`: el listado usa `idsOrdenConArchivo` una vez y nunca `exists…` por folio |
| CA-17-06 | OK | `./mvnw -q verify` 102/102; Sonar 0 issues (el gate solo marca `new_coverage`, que se ignora) |

Docker: imagen nueva, health `UP`, 401 sin credenciales y `/v3/api-docs` con las dos rutas y el campo `estatus` en los dos DTO.

Bajas lógicas (204): órdenes 801, entrega 801, dirección 1001, cliente 1101 (ZZ-prueba-9). **Render** (tras el merge de la PR #29): `/v3/api-docs` publica las dos rutas; los listados traen `estatus` (TX-0001 y TX-0005 `Completada`, con comprobante); vendedor `amartinezh` y técnico `lramirezs` → 403 en las dos rutas `/canceladas`, sin sesión 401, administrador → 200 (29 folios, 19 cancelados, usados por el dashboard de la spec 08 del front). Con TX-0028 (ZZ-prueba-10, front spec 08): `Pendiente` → `Completada` al subir un comprobante → `Cancelada` al darla de baja.
