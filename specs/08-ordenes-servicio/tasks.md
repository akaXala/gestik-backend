# Tareas 08 — Órdenes de servicio

Un commit por tarea; antes de cada commit, `./mvnw -q verify`. Sin `Co-Authored-By`. Rama `spec/08-ordenes-servicio`.

- [x] T01 Entidades, repositorio, lotes y `@MockitoBean` (RF-08-03) → `feat(orden): entidades y repositorio de la orden de servicio [spec-08]`
- [x] T02 CRUD con hijos, reglas, Swagger y pruebas del servicio (RF-08-01…04, 06, 07, 10, RN-08-01…06, 08) → `feat(orden): CRUD de órdenes de servicio con folio y totales de la BD [spec-08]`
- [x] T03 `PUT /{id}/tecnicos` con Swagger y pruebas (RF-08-05) → `feat(orden): asignación de técnicos a la orden [spec-08]`
- [x] T04 Eventos y correos a cliente y técnicos, con pruebas (RF-08-08, 09, RN-08-07) → `feat(notificacion): correos de orden creada y técnicos asignados [spec-08]`
- [x] T05 Análisis de Sonar: 0 issues abiertos y Quality Gate `OK`
- [x] T06 Verificar CA-08-01…09 en local
- [x] T07 Verificar CA-08-10 en Docker → `docs(spec): verificación local y Docker de las órdenes [spec-08]`
- [x] T08 Push y Pull Request a `main`; **pedir confirmación** antes de mergear
- [x] T09 Verificar CA-08-11 en Render, estado `Verificada` y `ROADMAP.md`

## Resultado de la verificación
| CA | Resultado | Evidencia (comando / respuesta) |
|---|---|---|
| CA-08-01 | OK | `./mvnw -q verify` sin variables ni BD → exit 0 |
| CA-08-02 | OK | `GET /ordenes-servicio` → TX-0001, PL-0001, TX-0002; TX-0001: 2589.97 / 366.40 / 2956.37 con hijos y técnicos |
| CA-08-03 | OK | `POST` → 201 `TX-NNNN`: 1600.54 / 168.09 / 1768.63, saldo 1668.63; responsable de Plutarco y sin conceptos → `PL-NNNN`, total 0 |
| CA-08-04 | OK | 18 casos inválidos → 400; `folio_ultimo` y número de órdenes sin cambio (`psql`) |
| CA-08-05 | OK | `PUT` → totales recalculados (también al cambiar solo la tasa), folio, fecha y técnicos intactos, sin huérfanos; responsable de otra sucursal → 400 |
| CA-08-06 | OK | Repetidos cuentan una vez; inactivo, inexistente, omitida o nulo → 400; vacía limpia; orden 99999 → 404 |
| CA-08-07 | OK | `DELETE` → 204; `GET`, `PUT` y `DELETE` posteriores → 404; fuera del listado |
| CA-08-08 | OK | Log: «Correo enviado» (cliente y técnico con correo) y «Se omite» (sin correo). La llegada a la bandeja se probará en un flujo posterior (decisión del usuario) |
| CA-08-09 | OK | `/v3/api-docs`: 6 operaciones con sus códigos; el ejemplo del esquema crea una orden |
| CA-08-10 | OK | `docker build` y `docker run --env-file .env`: listado, crear (`TX-0008`), consultar, eliminar → 404 |
| CA-08-11 | OK (sin correo) | Render, tras el merge de #13: health `UP`; TX-0001 con 2589.97 / 366.40 / 2956.37; 6 operaciones en `/v3/api-docs`; crear (`TX-0009`) → 201, consultar → 200, eliminar → 204 → 404. El correo se probará en un flujo posterior |

CA-08-02…09: 50 comprobaciones HTTP contra el perfil `local`, sin fallos ni líneas `ERROR` en el log.

**Sonar:** 3 issues corregidos (`java:S1192` ×2 y `java:S8688` en el servicio de órdenes); 0 abiertos. El Quality Gate sigue en `ERROR` solo por `new_coverage` = 0 % (el proyecto no genera reporte de cobertura). Por decisión del usuario, la condición del 80 % se ignora.

**Recorrido en Render (2026-12-03):** sobre la BD recién recreada con `db/gestik.sql`, el usuario confirmó que todo funcionó: llegaron a bandejas reales el correo de la orden creada y los de los técnicos asignados (CA-08-08 y correo de CA-08-11).
