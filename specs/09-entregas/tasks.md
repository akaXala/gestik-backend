# Tareas 09 — Entregas

Un commit por tarea; antes de cada commit, `./mvnw -q verify`. Sin `Co-Authored-By`. Rama `spec/09-entregas`.

- [x] T01 Entidades, enum, repositorio y `@MockitoBean` (RF-09-03) → `feat(entrega): entidades y repositorio del formato de entrega [spec-09]`
- [x] T02 CRUD con detalle, reglas, IVA y total, Swagger y pruebas del servicio (RF-09-01, 02, 04…06, 08, RN-09-01…06, 08) → `feat(entrega): CRUD de entregas con IVA, total y reglas por tipo [spec-09]`
- [x] T03 Evento y correo al cliente, con prueba (RF-09-07, RN-09-07) → `feat(notificacion): correo de entrega creada [spec-09]`
- [x] T04 Análisis de Sonar: 0 issues abiertos (la cobertura se ignora)
- [x] T05 Verificar CA-09-01…08 en local
- [x] T06 Verificar CA-09-09 en Docker → `docs(spec): verificación local y Docker de las entregas [spec-09]`
- [x] T07 Push, Pull Request a `main` y merge
- [x] T08 Verificar CA-09-10 en Render, estado `Verificada` y `ROADMAP.md` (rama corta + PR)

## Resultado de la verificación
| CA | Resultado | Evidencia (comando / respuesta) |
|---|---|---|
| CA-09-01 | OK | `./mvnw -q verify` sin variables ni BD → exit 0 |
| CA-09-02 | OK | TX-0003, PL-0002, TX-0004; TX-0003: 399.97 / 88.00 / 637.97; PL-0002: 1349.97 / 240.00 / 1739.97 |
| CA-09-03 | OK | `Domicilio` TX: 100.09 / 30.40 / 220.43, saldo 120.43; `Envio` → `PL-NNNN`; `Sucursal` con medio centavo: IVA 0.01, igual que `ROUND` en la BD |
| CA-09-04 | OK | 23 casos inválidos → 400; contadores de folio y número de entregas sin cambio (`psql`) |
| CA-09-05 | OK | `PUT` cambia tipo y detalle, importes recalculados, folio y fecha intactos, sin huérfanos; vendedor de otra sucursal → 400 |
| CA-09-06 | OK | `DELETE` → 204; `GET`, `PUT` y `DELETE` posteriores → 404; fuera del listado |
| CA-09-07 | OK | Log: «Se omite el correo «Entrega TX-0010»» (cliente sin correo) y «Correo enviado» (ejemplo de Swagger). Bandeja: flujo posterior |
| CA-09-08 | OK | `/v3/api-docs`: 5 operaciones con sus códigos; el ejemplo del esquema crea una entrega |
| CA-09-09 | OK | `docker run --env-file .env`: crear (`TX-0013`), consultar, eliminar → 404; listado y 5 operaciones |
| CA-09-10 | OK | Render, tras el merge de #15: health `UP`; crear (`TX-0014`, total 220.43) → 201, consultar → 200, eliminar → 204 → 404; listado TX-0003, PL-0002, TX-0004 con TX-0003 en 399.97 / 88.00 / 637.97; 5 operaciones en `/v3/api-docs` |

CA-09-02…08: 47 comprobaciones HTTP contra el perfil `local`, sin fallos.

**Sonar:** 0 issues abiertos. Aceptados 3 `java:S115` en `TipoEntrega` (las constantes deben coincidir con el enum de la BD). La cobertura se ignora.

**Recorrido en Render (2026-12-03):** sobre la BD recién recreada con `db/gestik.sql`, el usuario confirmó que todo funcionó: llegó a una bandeja real el correo de la entrega creada (completa CA-09-07).
