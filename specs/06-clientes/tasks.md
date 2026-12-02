# Tareas 06 — Clientes y direcciones

Un commit por tarea; antes de cada commit, `./mvnw -q verify`. Sin `Co-Authored-By`. Rama `spec/06-clientes`.

- [x] T01 Entidades `Cliente` y `Direccion`, sus repositorios y los dos `@MockitoBean` (RF-06-03) → `feat(cliente): entidades y repositorios de clientes y direcciones [spec-06]`
- [x] T02 CRUD de clientes con búsqueda `?telefono=`, normalización, validaciones y Swagger (RF-06-01, RF-06-04…09, RN-06-04…07) → `feat(cliente): CRUD de clientes con búsqueda por teléfono [spec-06]`
- [x] T03 CRUD de direcciones anidadas, validaciones y Swagger (RF-06-02, RF-06-05…09, RN-06-01…04) → `feat(cliente): CRUD de direcciones anidadas del cliente [spec-06]`
- [x] T04 Verificar CA-06-01…10 en local, limpiar las filas `ZZ-prueba-…` y registrar resultados
- [x] T05 Verificación Docker (CA-06-11) → `docs(spec): verificación local y Docker de los clientes [spec-06]`
- [x] T06 Push de la rama y Pull Request a `main`; **pedir confirmación** antes de mergear (Render despliega desde `main`)
- [x] T07 Verificar CA-06-12 en la URL pública, estado `Verificada` y actualizar `ROADMAP.md` (rama corta + PR) → `docs(spec): verificación de los clientes en Render [spec-06]`

## Resultado de la verificación
| CA | Resultado | Evidencia (comando / respuesta) |
|---|---|---|
| CA-06-01 | OK | `./mvnw -q verify` sin variables de entorno ni BD → exit 0 |
| CA-06-02 | OK | `GET /clientes` → ids 1, 2, 3; `/clientes/1/direcciones` → ids 1 y 2 |
| CA-06-03 | OK | `?telefono=5512345678` → solo Carlos Ramírez Soto; `=0000000000` → `200 []`; `=123`, `=abcdefghij`, vacío y 11 dígitos → 400 |
| CA-06-04 | OK | `POST` → 201, texto recortado y `empresa`/`correo` en blanco guardados como nulos; 13 casos inválidos → 400 señalando el campo; JSON mal formado → 400 |
| CA-06-05 | OK | `PUT` → 200 y visible en `GET`; teléfono inválido → 400; `/9999` → 404; `/abc` → 400 |
| CA-06-06 | OK | Ciclo `POST` → `GET` → `PUT` → `DELETE` → 404; 10 casos inválidos → 400; `idCliente` en el cuerpo del `PUT` se ignora |
| CA-06-07 | OK | `GET`/`PUT`/`DELETE /clientes/1/direcciones/3` → 404 «La dirección 3 no existe para el cliente 1» y la dirección no cambia; cliente 9999 → 404 |
| CA-06-08 | OK | `DELETE` → 204; cliente y direcciones → 404, fuera de listado y búsqueda; segundo `DELETE` → 404 |
| CA-06-09 | OK | `/v3/api-docs`: «Clientes» y «Direcciones» con 5 operaciones, errores y DTOs de entrada con ejemplo; los ejemplos de los cuerpos crean registros (con prefijo `ZZ-prueba-`). Ningún controller importa `repository` ni `domain` |
| CA-06-10 | OK | `psql`: borradas 3 direcciones y 2 clientes `ZZ-prueba-…`; quedan 3 clientes y 4 direcciones, 0 inactivos |
| CA-06-11 | OK | `docker build` → exit 0; contenedor en :8081 con `.env`: health `UP` y `/clientes/1/direcciones` → las 2 direcciones |
| CA-06-12 | OK | Render, tras el merge de #6 (auto-deploy en ~186 s): health `UP`; `?telefono=5512345678` → solo Carlos, `=123` → 400, `=0000000000` → `200 []`; dirección ajena → 404; ciclo `POST` (id 201) → `GET` 200 → `DELETE` 204 → `GET` 404; fila de prueba borrada con `psql` (quedan 3 clientes y 4 direcciones). Swagger: «Clientes» y «Direcciones» con 5 operaciones |

Las pruebas de CA-06-02…09 fueron 81 comprobaciones automáticas por HTTP contra el perfil `local`, sin fallos; el log de la app no contiene los teléfonos ni correos **válidos** usados. **Corrección (revisado en la spec 07):** los valores **rechazados** sí aparecen en el log local en líneas «Resolved [...]» de Spring (por ejemplo el teléfono y el correo inválidos de CA-06-04); la causa probable es DevTools. La spec 07 lo corrige.
