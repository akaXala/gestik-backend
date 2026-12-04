# Tareas 10 — Archivos

Un commit por tarea; antes de cada commit, `./mvnw -q verify`. Sin `Co-Authored-By`. Rama `spec/10-archivos`.

- [x] T01 Entidad, repositorio y `@MockitoBean` (RF-10-03) → `feat(archivo): entidad y repositorio de archivos [spec-10]`
- [x] T02 Errores de subida: 409 propio y 400 para peticiones sin archivo o no multipart (RN-10-01, 03) → `feat(utilerias): errores de subida de archivos [spec-10]`
- [x] T03 Procesamiento, servicio, endpoints, límites, Swagger y pruebas (RF-10-01, 02, 04…08, RN-10-01…07) → `feat(archivo): subida, listado, descarga y borrado de archivos [spec-10]`
- [x] T04 Análisis de Sonar: 0 issues abiertos (la cobertura se ignora)
- [x] T05 Verificar CA-10-01…07 en local
- [x] T06 Verificar CA-10-08 en Docker → `docs(spec): verificación local y Docker de los archivos [spec-10]`
- [x] T07 Push, Pull Request a `main` y merge
- [x] T08 Verificar CA-10-09 en Render, estado `Verificada` y `ROADMAP.md` (rama corta + PR)

## Resultado de la verificación
| CA | Resultado | Evidencia (comando / respuesta) |
|---|---|---|
| CA-10-01 | OK | `./mvnw -q verify` sin variables ni BD → exit 0 |
| CA-10-02 | OK | JPEG, PNG y PDF (1 MB) a la orden 1 y la entrega 1 → 201 con tipo detectado, tamaño y SHA-256; listas sin contenido; `psql`: `octet_length(contenido) = tamano_bytes` |
| CA-10-03 | OK | Descargas con el mismo SHA-256, `Content-Type`, `Content-Length`, `inline`, `nosniff` y nombre con acentos y espacios |
| CA-10-04 | OK | Texto como `.jpg`, vacío, sin campo, JSON, multipart roto y empleado inválido → 400; 5 MB + 1 byte y 8 MB → 413; 5 MB exactos → 201 |
| CA-10-05 | OK | Repetido → 409; en otro folio → 201; tras eliminarlo → 201 |
| CA-10-06 | OK | `DELETE` → 204 → 404; folio inexistente o eliminado → 404 |
| CA-10-07 | OK | `/v3/api-docs`: 6 operaciones con sus códigos; las subidas declaran `multipart/form-data` con `archivo` binario. No se pulsó «Try it out» en el navegador |
| CA-10-08 | OK | `docker run --env-file .env`: subir, listar, descargar (hash igual), 413, 400, eliminar → 404 |
| CA-10-09 | OK | Render, tras el merge de #17: health `UP`; subir JPEG a la orden 1 y PDF de 1 MB a la entrega 1, listar, descargar con el mismo hash, 413 con más de 5 MB, 400 con texto, eliminar → 404; 6 operaciones en `/v3/api-docs` (10 de 10) |

CA-10-02…07: 39 comprobaciones HTTP contra el perfil `local`, sin fallos ni líneas `ERROR` o nombres de archivo en el log.

**Sonar:** 1 issue corregido (`java:S1192`); 0 abiertos. La cobertura se ignora.

**Recorrido en Render (2026-12-03):** sobre la BD recién recreada con `db/gestik.sql`, el usuario confirmó que todo funcionó: subió una evidencia a una orden desde Swagger y la descargó (completa CA-10-07).
