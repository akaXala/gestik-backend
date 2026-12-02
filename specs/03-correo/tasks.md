# Tareas 03 — Correo (SMTP, HTML, asíncrono y por eventos)

Un commit por tarea; antes de cada commit, `./mvnw -q compile` (o `verify` si la tarea trae pruebas). Sin `Co-Authored-By`.

- [x] T01 Propiedades de correo y de pool de tareas en `application.properties`, valores ficticios en `application-test.properties` y `AsyncConfig` (RF-03-05, RF-03-09, RF-03-10) → `chore(config): propiedades SMTP por variables de entorno y soporte asíncrono [spec-03]`
- [x] T02 `CorreoUtil`, `EmailService` y `EmailServiceImpl` con captura de fallos, más `EmailServiceImplTest` (RF-03-01, RF-03-02, RN-03-01, RN-03-03) → `feat(utilerias): servicio de correo HTML que no propaga fallos [spec-03]`
- [x] T03 Plantilla `templates/correo/base.html` y `PlantillaCorreo` con escape de HTML, más `PlantillaCorreoTest` (RF-03-03, RN-03-05) → `feat(notificacion): plantilla HTML base de correo con texto escapado [spec-03]`
- [x] T04 `NotificacionPruebaDTO` (adelantado desde T05, lo necesita el servicio), `NotificacionPruebaEvent`, `NotificacionListener`, `NotificacionService` y su implementación (RF-03-04, RF-03-06, RF-03-11, RN-03-02) → `feat(notificacion): envío de correo asíncrono disparado por evento [spec-03]`
- [x] T05 `NotificacionController` con Swagger, más `NotificacionControllerTest` (RF-03-06, RF-03-07, RF-03-08) → `feat(notificacion): endpoint POST /notificaciones/prueba documentado [spec-03]`
- [ ] T06 Verificación local automática: CA-03-01, 02, 04, 06, 07, 08 y 09 y registrar resultados
- [ ] T07 🧑 Probar desde tu IDE con tu correo: CA-03-03 y CA-03-05; registrar resultados
- [ ] T08 Verificación Docker: CA-03-10 (solo después de que T07 funcione)
- [ ] T09 🧑 Cargar las 5 variables `MAIL_*` en el panel de Render (RF-03-12); **pedir aprobación** y hacer merge de `spec/03-correo` a `main` + `git push`, y borrar la rama
- [ ] T10 Verificar CA-03-11 y CA-03-12 en la URL pública, registrar resultados, estado `Verificada` y actualizar `ROADMAP.md` → `docs(spec): verificación del correo en Render [spec-03]`

## Resultado de la verificación
| CA | Resultado | Evidencia (comando / respuesta) |
|---|---|---|
| CA-03-01 | | |
| CA-03-02 | | |
| CA-03-03 | | |
| CA-03-04 | | |
| CA-03-05 | | |
| CA-03-06 | | |
| CA-03-07 | | |
| CA-03-08 | | |
| CA-03-09 | | |
| CA-03-10 | | |
| CA-03-11 | | |
| CA-03-12 | | |

## Observaciones
