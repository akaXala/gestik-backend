# Tareas 03 — Correo (SMTP, HTML, asíncrono y por eventos)

Un commit por tarea; antes de cada commit, `./mvnw -q compile` (o `verify` si la tarea trae pruebas). Sin `Co-Authored-By`.

- [x] T01 Propiedades de correo y de pool de tareas en `application.properties`, valores ficticios en `application-test.properties` y `AsyncConfig` (RF-03-05, RF-03-09, RF-03-10) → `chore(config): propiedades SMTP por variables de entorno y soporte asíncrono [spec-03]`
- [x] T02 `CorreoUtil`, `EmailService` y `EmailServiceImpl` con captura de fallos, más `EmailServiceImplTest` (RF-03-01, RF-03-02, RN-03-01, RN-03-03) → `feat(utilerias): servicio de correo HTML que no propaga fallos [spec-03]`
- [x] T03 Plantilla `templates/correo/base.html` y `PlantillaCorreo` con escape de HTML, más `PlantillaCorreoTest` (RF-03-03, RN-03-05) → `feat(notificacion): plantilla HTML base de correo con texto escapado [spec-03]`
- [x] T04 `NotificacionPruebaDTO` (adelantado desde T05, lo necesita el servicio), `NotificacionPruebaEvent`, `NotificacionListener`, `NotificacionService` y su implementación (RF-03-04, RF-03-06, RF-03-11, RN-03-02) → `feat(notificacion): envío de correo asíncrono disparado por evento [spec-03]`
- [x] T05 `NotificacionController` con Swagger, más `NotificacionControllerTest` (RF-03-06, RF-03-07, RF-03-08) → `feat(notificacion): endpoint POST /notificaciones/prueba documentado [spec-03]`
- [x] T06 Verificación local automática: CA-03-01, 02, 04, 06, 07, 08 y 09 y registrar resultados
- [x] T07 🧑 Probar desde tu IDE con tu correo: CA-03-03 y CA-03-05; registrar resultados
- [x] T08 Verificación Docker: CA-03-10 (solo después de que T07 funcione)
- [x] T09 🧑 Cargar las 5 variables `MAIL_*` en el panel de Render (RF-03-12); **pedir aprobación** y hacer merge de `spec/03-correo` a `main` + `git push`, y borrar la rama
- [x] T10 Verificar CA-03-11 y CA-03-12 en la URL pública, registrar resultados, estado `Verificada` y actualizar `ROADMAP.md` → `docs(spec): verificación del correo en Render [spec-03]`

## Resultado de la verificación
| CA | Resultado | Evidencia (comando / respuesta) |
|---|---|---|
| CA-03-01 | OK | `./mvnw -q verify` sin variables de entorno ni BD → exit 0; 18 pruebas (contexto 1, manejador 11, `EmailServiceImpl` 2, plantilla 2, controller 2), 0 fallos |
| CA-03-02 | OK | Perfil `local` (sin BD, ver observaciones): `Started GestikApplication in 5.7 s`, `GET /actuator/health` → `200 {"status":"UP"}`; el log no contiene credenciales |
| CA-03-03 | OK | Probado por el usuario desde su IDE (perfil `local`) con su correo: `POST` → 202, el correo HTML llegó a la bandeja. El hilo `correo-N` envía, no el de la petición (log de la corrida en Docker: `[correo-1] EmailServiceImpl : Correo enviado a k***@gmail.com`) |
| CA-03-04 | OK | `POST` con destinatario `no-es-correo` + asunto vacío → `400` con `errores: ["El campo destinatario debe ser un correo válido", "El campo asunto no puede estar vacío"]`; mensaje de 1001 caracteres → `400` («no puede tener más de 1000 caracteres»); asunto con `
` → `400` («no puede tener saltos de línea»); JSON mal formado → `400`. 0 líneas de «Correo enviado» en el log |
| CA-03-05 | OK | Mensaje `<script>alert(1)</script>` enviado desde el contenedor (`POST` → 202); el usuario confirmó que el correo llegó y se muestra de forma correcta (texto escapado). Además lo cubre `PlantillaCorreoTest` |
| CA-03-06 | OK | `SPRING_MAIL_PASSWORD` incorrecta → `HTTP 202` en 0.27 s; log `WARN … [correo-1] EmailServiceImpl : No se pudo enviar el correo a p***@example.com: Authentication failed`; la clave usada aparece 0 veces en el log. Además demuestra que esta máquina alcanza el SMTP por el puerto 2525 |
| CA-03-07 | OK | `SPRING_MAIL_HOST=10.255.255.1` → `HTTP 202` en 0.25 s (08:10:31); el `WARN … Mail server connection failed` llega a las 08:10:36 (≈5 s, timeout de 5000 ms) en el hilo `correo-1` |
| CA-03-08 | OK | `/v3/api-docs`: tag `Notificaciones`, resumen «Enviar un correo de prueba», respuestas `202`, `400`, `500`; el esquema `NotificacionPruebaDTO` trae un ejemplo en cada campo |
| CA-03-09 | OK (por patrones) | `git grep` de `xsmtpsib`, `xkeysib`, `smtp-relay.*`, `spring.mail.password=<valor>` y `MAIL_PASSWORD=<valor>` fuera de `specs/`: solo `.env.example` (vacío) y `application-test.properties` (valores ficticios); `application.properties` solo usa `${…}`; `.env` y `application-local.properties` están ignorados y no versionados; 0 coincidencias en los 3 logs de las corridas. No se compararon los valores reales de `.env` contra el repo |
| CA-03-10 | OK | `docker build -t gestik .` (BUILD_EXIT=0) y `docker run --env-file .env -p 8081:8080 gestik` → health `UP`, `HikariPool-1 - Start completed`, `/v3/api-docs` lista `/api/v1/gestik/notificaciones/prueba`; `POST` → 202 y el correo llegó. Los nombres `MAIL_*` bastan, que es lo que usa Render |
| CA-03-11 | OK | Tras el merge (`0d87be9`) Render desplegó en ~110 s: `/actuator/health` 200 `UP` y `/v3/api-docs` lista `/api/v1/gestik/notificaciones/prueba`. El usuario hizo el `POST` en `https://gestik-backend.onrender.com` con su correo: 202 y el correo llegó a la bandeja. El puerto 2525 sale desde Render |
| CA-03-12 | OK (confirmado por el usuario) | El usuario confirmó que todo funcionó en Render, sin avisar de ningún `WARN` de conexión o autenticación. Claude no revisó el log de Render de ese envío; las marcas `-06:00` y la ausencia de credenciales ya se comprobaron en la spec 02 y el código no registra más que el destinatario enmascarado |

## Observaciones
- **IP Allow List de Aeon:** al arrancar el perfil `local` completo, la conexión a la BD falla (`The connection attempt failed`), porque la allow list solo conserva las IPs de Render. Para probar desde tu IDE hay que agregar tu IP pública actual a la lista (Aeon → Network Access). Las pruebas de T06 se hicieron excluyendo las autoconfiguraciones de BD (`--spring.autoconfigure.exclude=…`), porque el correo no depende de la BD.
- Se corrigió durante T03: `HtmlUtils.htmlEscape(texto)` usa ISO-8859-1 y convertía «í» en `&iacute;`; se fijó UTF-8.
- El `NotificacionPruebaDTO` se adelantó de T05 a T04 porque lo usa el servicio.
- **Docker:** el primer `docker build` falló en `dependency:go-offline` (`repo.maven.apache.org failed to respond`, red) y por error se probó la imagen vieja de la spec 02 (el endpoint daba 404). Se repitió el build y se comprobó la fecha de la imagen y `BUILD_EXIT=0` antes de probar. Si Render falla en ese mismo paso, es un fallo de red; se reintenta el deploy.
- El contenedor usó el puerto 8081 porque el 8080 lo ocupaba la app del IDE.
- **Render:** las 5 variables `MAIL_*` se cargaron en el panel antes del merge; el deploy arrancó a la primera. Primer envío tras dormir: ~1,5 min por el arranque en frío (anotar en README y `docs/ACCESOS.md`).
- **Pendiente para las specs 08 y 09:** agregar sus eventos (`OrdenServicioCreadaEvent`, `TecnicosAsignadosEvent`, `EntregaCreadaEvent`) y sus métodos en `NotificacionListener`, y quitar de `base.html` el pie «Mensaje de prueba…» o hacerlo parametrizable.
