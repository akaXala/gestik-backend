# Spec 03 — Correo (SMTP, HTML, asíncrono y por eventos)
**Estado:** Borrador · **Rúbrica:** Correo SMTP automático (10), Swagger UI (10, endpoint propio), Despliegue (15, se prueba en Render) · **Depende de:** Spec 02 (app desplegada en Render)

## Objetivo
Dejar listo el envío de correos HTML por SMTP (Brevo, puerto 2525) como un servicio reutilizable, **desacoplado por eventos y asíncrono**, para que las specs 08 y 09 solo tengan que publicar un evento. Se entrega con un endpoint de prueba (`POST /notificaciones/prueba`) con el que el equipo y el profesor comprueban que el correo funciona, primero en local y después en la URL pública de Render. Esta spec **no** crea los correos de órdenes ni de entregas: esos eventos llegan con sus specs.

## Historias de usuario
- Como profesor quiero mandar un correo de prueba desde Swagger y verlo llegar a mi bandeja, para evaluar el criterio de correo automático.
- Como equipo quiero que un fallo del SMTP nunca tumbe una petición, para que crear una orden no dependa de que el correo salga.
- Como desarrollador de las specs 08 y 09 quiero publicar un evento y que el correo se arme y se envíe solo, para no repetir código de correo en cada módulo.
- Como equipo quiero comprobar desde Render que el puerto 2525 sale, antes de construir los módulos que dependen del correo.

## Requisitos funcionales
- **RF-03-01:** DEBE existir la interfaz `EmailService` (`utilerias/service`) con `enviarHtml(destinatario, asunto, cuerpoHtml)` y su implementación `EmailServiceImpl` sobre `JavaMailSender` y `MimeMessageHelper` (cuerpo HTML, UTF-8). El remitente sale de `app.mail.remitente` y se muestra como «GESTIK».
- **RF-03-02:** `EmailServiceImpl` DEBE capturar `MailException` y los errores de armado del mensaje y registrarlos con `log.warn` (un mensaje en español y la causa en una línea), **sin relanzarlos**. Si falla, el llamador no se entera.
- **RF-03-03:** DEBE existir una plantilla HTML base (archivo en `src/main/resources/templates/correo/`) con título y mensaje, sin dependencias nuevas (sin Thymeleaf). Todo texto variable DEBE escaparse como HTML antes de insertarse.
- **RF-03-04:** DEBE existir el evento `NotificacionPruebaEvent(destinatario, asunto, mensaje)` (paquete `notificacion/event`) y `NotificacionListener` (paquete `notificacion`) que lo recibe con `@TransactionalEventListener(phase = AFTER_COMMIT, fallbackExecution = true)` y `@Async`, arma el HTML con la plantilla base y llama a `EmailService`. `fallbackExecution = true` es necesario porque el endpoint de prueba no abre transacción; en las specs 08 y 09 el mismo listener esperará al commit.
- **RF-03-05:** DEBE existir `AsyncConfig` (`config`) con `@EnableAsync`. El tamaño del pool de hilos se fija por propiedades (`spring.task.execution.pool.*`) con valores bajos, por los 512 MB de Render.
- **RF-03-06:** DEBE existir `POST /api/v1/gestik/notificaciones/prueba` con cuerpo `{ "destinatario", "asunto", "mensaje" }`. El controller solo llama a `NotificacionService`, que **publica el evento** y regresa de inmediato; no envía el correo él mismo.
- **RF-03-07:** El cuerpo DEBE validarse con `jakarta.validation` y mensajes en español: `destinatario` obligatorio y con formato de correo (máx. 120), `asunto` obligatorio (máx. 150), `mensaje` obligatorio (máx. 1000). Los ejemplos de `@Schema` son válidos tal cual en «Try it out».
- **RF-03-08:** El endpoint DEBE documentarse en Swagger: `@Tag`, `@Operation`, `@ApiResponses` (202, 400, 500) con su `@Content(schema)` y `@Schema` con ejemplo en cada campo del DTO.
- **RF-03-09:** `application.properties` DEBE declarar `spring.mail.host=${MAIL_HOST}`, `port=${MAIL_PORT:2525}`, `username=${MAIL_USERNAME}`, `password=${MAIL_PASSWORD}`, autenticación y STARTTLS obligatorio, **timeouts de 5000 ms** (conexión, lectura y escritura) y `app.mail.remitente=${MAIL_FROM}`. Ningún valor real en el repositorio. `management.health.mail.enabled=false` se mantiene.
- **RF-03-10:** `.env.example` y el perfil de pruebas DEBEN ajustarse: el perfil `test` define un host de correo ficticio para que el contexto arranque sin variables de entorno (`./mvnw verify` sigue sin BD ni SMTP).
- **RF-03-11:** El destinatario DEBE ser siempre un dato de la petición o del evento; nunca un correo escrito en el código.
- **RF-03-12:** Las variables `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD` y `MAIL_FROM` DEBEN cargarse en el panel de Render (acción del equipo) antes del merge.

## Reglas de negocio
- **RN-03-01:** Un correo que falla **nunca** tumba la petición ni se propaga como excepción (CLAUDE.md §6.1).
- **RN-03-02:** El envío es asíncrono: la respuesta HTTP no espera al servidor SMTP.
- **RN-03-03:** El destinatario se escribe **enmascarado** en los logs (`t***@gmail.com`); nunca se registran contraseñas, el usuario SMTP ni el cuerpo del correo.
- **RN-03-04:** El remitente debe ser un remitente verificado en Brevo (`MAIL_FROM`); si no lo es, Brevo rechaza el envío y se ve en el log como `warn`.
- **RN-03-05:** El texto que escribe quien llama (asunto, mensaje) es dato, no HTML: se escapa siempre.
- **RN-03-06:** Los puertos 25, 465 y 587 están bloqueados en Render Free; se usa el 2525 (CLAUDE.md §7.2).

## Contrato de la API
| Método | Ruta | Entrada | Respuesta OK | Errores |
|---|---|---|---|---|
| POST | `/api/v1/gestik/notificaciones/prueba` | JSON `{destinatario, asunto, mensaje}` | **202** `MensajeResponse` con `mensaje` = «Correo de prueba en cola para t***@…» y `datos` = `null` | 400 validación (`errores` por campo) o JSON mal formado · 500 inesperado |

Respuesta `202 Accepted` (no `201`): no se crea ningún recurso y el envío ocurre después de responder. El resultado real del envío se ve en la bandeja y en el log.

## Criterios de aceptación
**Local** *(perfil `local`, credenciales de Brevo en `application-local.properties` o `.env`)*
- **CA-03-01:** Dado un entorno sin variables, cuando se ejecuta `./mvnw -q verify`, entonces termina sin errores y las pruebas pasan.
- **CA-03-02:** Dado el perfil `local`, cuando arranca la app, entonces `GET /actuator/health` responde `UP` y el log de arranque no muestra credenciales.
- **CA-03-03:** Dado un cuerpo válido con un destinatario real, cuando se llama a `POST /api/v1/gestik/notificaciones/prueba`, entonces responde 202 con el mensaje y **el correo llega a la bandeja** (HTML con el título «GESTIK» y el mensaje) en menos de 1 minuto. El log muestra el envío desde un hilo de la tarea asíncrona (`correo-…`/`task-…`) y no el hilo de la petición.
- **CA-03-04:** Dado un destinatario inválido, un asunto vacío o un mensaje de más de 1000 caracteres, entonces responde 400 con `ErrorResponse` y `errores` con el formato `El campo <campo> <mensaje>`, y **no se envía ningún correo**.
- **CA-03-05:** Dado un mensaje con `<script>alert(1)</script>`, entonces el correo recibido muestra ese texto literal (escapado) y no se interpreta como HTML.
- **CA-03-06:** Dada una contraseña SMTP incorrecta (variable `SPRING_MAIL_PASSWORD` temporal), cuando se llama al endpoint, entonces sigue respondiendo 202, el log tiene un `WARN` sin la contraseña y el cliente nunca ve la causa.
- **CA-03-07:** Dado un host SMTP inalcanzable (variable `SPRING_MAIL_HOST` temporal), entonces la petición responde 202 de inmediato y el `WARN` por tiempo agotado aparece unos 5 s después (timeout de 5000 ms).
- **CA-03-08:** Dado Swagger, entonces `/v3/api-docs` y Swagger UI muestran el endpoint con su resumen, el cuerpo de ejemplo y las respuestas 202, 400 y 500; «Try it out» funciona con el ejemplo cambiando solo el destinatario.
- **CA-03-09:** Dado el repositorio y el log, entonces `git grep` de patrones de secretos (`smtp-relay…`, `xsmtpsib-`, `password=` con valor) no encuentra nada real y `application.properties` solo usa `${…}`.

**Docker** *(requiere Docker Desktop encendido)*
- **CA-03-10:** Dada la imagen, cuando se ejecuta `docker run --env-file .env -p 8080:8080 gestik`, entonces el mismo `POST` entrega el correo. Comprueba que los nombres `MAIL_*` bastan, que es lo que usa Render.

**Render** *(después del merge a `main`, con las 5 variables `MAIL_*` ya cargadas en el panel)*
- **CA-03-11:** Dada la URL pública, cuando se llama a `POST https://<servicio>.onrender.com/api/v1/gestik/notificaciones/prueba` desde Swagger o `curl`, entonces responde 202 y el correo llega a la bandeja. Esto prueba que el puerto 2525 sale desde Render.
- **CA-03-12:** Dado el log de Render durante ese envío, entonces aparece el registro del envío con marca `-06:00`, sin credenciales, y sin `WARN` de conexión o autenticación.

## Fuera de alcance
- Los correos de orden de servicio, asignación de técnicos y entrega (`OrdenServicioCreadaEvent`, `TecnicosAsignadosEvent`, `EntregaCreadaEvent`): specs 08 y 09 los agregan al mismo listener.
- Reintentos, cola persistente, bitácora de correos enviados en la BD, adjuntos, plantillas por Thymeleaf.
- Limitar la frecuencia del endpoint de prueba y protegerlo con autenticación (spec 11, si se aprueba).
- Mailtrap como respaldo: solo se cambia el valor de las variables si Brevo falla; no hay código nuevo.

## Supuestos y preguntas abiertas
- **S1 — Nombre.** Se usa `EmailService` (nombre de CLAUDE.md §4.1 y §6.1), no «MailService».
- **S2 — 202 en vez de 201.** CLAUDE.md pide 201 para `POST`, pero aquí no se crea nada y el envío es asíncrono, así que se responde 202. Si prefieren 201, se cambia sin afectar al resto.
- **S3 — Resultado del envío.** Como es asíncrono, un 202 **no garantiza** que el correo salió. La confirmación es la bandeja y el log (`INFO` al enviar, `WARN` si falla). Es el costo de cumplir RN-03-01 y RN-03-02.
- **S4 — Eventos futuros.** Solo se crea `NotificacionPruebaEvent`. Los demás eventos nacen en las specs 08 y 09, con sus datos reales (folio, total, dirección); crearlos ahora serían clases sin uso.
- **S5 — Sin dependencias nuevas.** `spring-boot-starter-mail` ya está en el `pom.xml`. La plantilla se llena con un reemplazo de texto simple, no con Thymeleaf.
- **S6 — Pruebas.** Se agregan 3 pruebas pequeñas (CLAUDE.md §2.5 pide preguntar los extras): el servicio traga `MailException`; el HTML escapa el texto; el endpoint devuelve 400 con datos inválidos y 202 con datos válidos (con `EmailService` simulado). **Pendiente de tu visto bueno.**
- **S7 — Endpoint abierto.** Hasta que exista la spec 11, cualquiera con la URL puede pedir correos de prueba a cualquier destinatario, hasta el límite diario del plan gratuito de Brevo. Se mitiga con el tope de largo del texto y la plantilla fija que rotula el correo como «mensaje de prueba». Riesgo aceptado para el avance; conviene avisarle al profesor o proteger el endpoint después.
- **S8 — Credenciales de Brevo.** Ya existen en el `.env` local y en `application-local.properties`. Hay que verificar en Brevo que `MAIL_FROM` sea un remitente validado; si no lo es, el envío falla con `WARN`.
