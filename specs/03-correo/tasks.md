# Tareas 03 — Correo (SMTP, HTML, asíncrono y por eventos)

Un commit por tarea; antes de cada commit, `./mvnw -q compile` (o `verify` si la tarea trae pruebas). Sin `Co-Authored-By`.

- [x] T01 Propiedades de correo y de pool de tareas en `application.properties`, valores ficticios en `application-test.properties` y `AsyncConfig` (RF-03-05, RF-03-09, RF-03-10) → `chore(config): propiedades SMTP por variables de entorno y soporte asíncrono [spec-03]`
- [x] T02 `CorreoUtil`, `EmailService` y `EmailServiceImpl` con captura de fallos, más `EmailServiceImplTest` (RF-03-01, RF-03-02, RN-03-01, RN-03-03) → `feat(utilerias): servicio de correo HTML que no propaga fallos [spec-03]`
- [x] T03 Plantilla `templates/correo/base.html` y `PlantillaCorreo` con escape de HTML, más `PlantillaCorreoTest` (RF-03-03, RN-03-05) → `feat(notificacion): plantilla HTML base de correo con texto escapado [spec-03]`
- [x] T04 `NotificacionPruebaDTO` (adelantado desde T05, lo necesita el servicio), `NotificacionPruebaEvent`, `NotificacionListener`, `NotificacionService` y su implementación (RF-03-04, RF-03-06, RF-03-11, RN-03-02) → `feat(notificacion): envío de correo asíncrono disparado por evento [spec-03]`
- [x] T05 `NotificacionController` con Swagger, más `NotificacionControllerTest` (RF-03-06, RF-03-07, RF-03-08) → `feat(notificacion): endpoint POST /notificaciones/prueba documentado [spec-03]`
- [x] T06 Verificación local automática: CA-03-01, 02, 04, 06, 07, 08 y 09 y registrar resultados
- [ ] T07 🧑 Probar desde tu IDE con tu correo: CA-03-03 y CA-03-05; registrar resultados
- [ ] T08 Verificación Docker: CA-03-10 (solo después de que T07 funcione)
- [ ] T09 🧑 Cargar las 5 variables `MAIL_*` en el panel de Render (RF-03-12); **pedir aprobación** y hacer merge de `spec/03-correo` a `main` + `git push`, y borrar la rama
- [ ] T10 Verificar CA-03-11 y CA-03-12 en la URL pública, registrar resultados, estado `Verificada` y actualizar `ROADMAP.md` → `docs(spec): verificación del correo en Render [spec-03]`

## Resultado de la verificación
| CA | Resultado | Evidencia (comando / respuesta) |
|---|---|---|
| CA-03-01 | OK | `./mvnw -q verify` sin variables de entorno ni BD → exit 0; 18 pruebas (contexto 1, manejador 11, `EmailServiceImpl` 2, plantilla 2, controller 2), 0 fallos |
| CA-03-02 | OK | Perfil `local` (sin BD, ver observaciones): `Started GestikApplication in 5.7 s`, `GET /actuator/health` → `200 {"status":"UP"}`; el log no contiene credenciales |
| CA-03-03 | | |
| CA-03-04 | OK | `POST` con destinatario `no-es-correo` + asunto vacío → `400` con `errores: ["El campo destinatario debe ser un correo válido", "El campo asunto no puede estar vacío"]`; mensaje de 1001 caracteres → `400` («no puede tener más de 1000 caracteres»); asunto con `
` → `400` («no puede tener saltos de línea»); JSON mal formado → `400`. 0 líneas de «Correo enviado» en el log |
| CA-03-05 | | |
| CA-03-06 | OK | `SPRING_MAIL_PASSWORD` incorrecta → `HTTP 202` en 0.27 s; log `WARN … [correo-1] EmailServiceImpl : No se pudo enviar el correo a p***@example.com: Authentication failed`; la clave usada aparece 0 veces en el log. Además demuestra que esta máquina alcanza el SMTP por el puerto 2525 |
| CA-03-07 | OK | `SPRING_MAIL_HOST=10.255.255.1` → `HTTP 202` en 0.25 s (08:10:31); el `WARN … Mail server connection failed` llega a las 08:10:36 (≈5 s, timeout de 5000 ms) en el hilo `correo-1` |
| CA-03-08 | OK | `/v3/api-docs`: tag `Notificaciones`, resumen «Enviar un correo de prueba», respuestas `202`, `400`, `500`; el esquema `NotificacionPruebaDTO` trae un ejemplo en cada campo |
| CA-03-09 | OK (por patrones) | `git grep` de `xsmtpsib`, `xkeysib`, `smtp-relay.*`, `spring.mail.password=<valor>` y `MAIL_PASSWORD=<valor>` fuera de `specs/`: solo `.env.example` (vacío) y `application-test.properties` (valores ficticios); `application.properties` solo usa `${…}`; `.env` y `application-local.properties` están ignorados y no versionados; 0 coincidencias en los 3 logs de las corridas. No se compararon los valores reales de `.env` contra el repo |
| CA-03-10 | | |
| CA-03-11 | | |
| CA-03-12 | | |

## Observaciones
- **IP Allow List de Aeon:** al arrancar el perfil `local` completo, la conexión a la BD falla (`The connection attempt failed`), porque la allow list solo conserva las IPs de Render. Para probar desde tu IDE hay que agregar tu IP pública actual a la lista (Aeon → Network Access). Las pruebas de T06 se hicieron excluyendo las autoconfiguraciones de BD (`--spring.autoconfigure.exclude=…`), porque el correo no depende de la BD.
- Se corrigió durante T03: `HtmlUtils.htmlEscape(texto)` usa ISO-8859-1 y convertía «í» en `&iacute;`; se fijó UTF-8.
- El `NotificacionPruebaDTO` se adelantó de T05 a T04 porque lo usa el servicio.
