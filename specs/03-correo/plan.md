# Plan 03 — Correo (SMTP, HTML, asíncrono y por eventos)

## Archivos a crear / modificar
| Archivo | Acción | Qué lleva |
|---|---|---|
| `src/main/resources/application.properties` | modificar | `spring.mail.*`, timeouts, `app.mail.remitente`, pool de tareas |
| `src/test/resources/application-test.properties` | modificar | host, usuario, clave y remitente ficticios para arrancar sin variables |
| `.env.example` | sin cambios | ya lista `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_FROM` |
| `config/AsyncConfig.java` | crear | `@Configuration @EnableAsync` |
| `utilerias/CorreoUtil.java` | crear | `enmascarar(String)`: `tito@gmail.com` → `t***@gmail.com` |
| `utilerias/service/EmailService.java` | crear | interfaz: `enviarHtml(destinatario, asunto, cuerpoHtml)` |
| `utilerias/service/impl/EmailServiceImpl.java` | crear | arma y envía el mensaje; captura los fallos |
| `resources/templates/correo/base.html` | crear | plantilla con `{{titulo}}` y `{{mensaje}}` |
| `notificacion/PlantillaCorreo.java` | crear | carga la plantilla una vez y la rellena con texto escapado |
| `notificacion/event/NotificacionPruebaEvent.java` | crear | `record(destinatario, asunto, mensaje)` |
| `notificacion/NotificacionListener.java` | crear | recibe el evento y manda el correo en otro hilo |
| `notificacion/service/NotificacionService.java` y `impl/NotificacionServiceImpl.java` | crear | publican el evento |
| `notificacion/dto/NotificacionPruebaDTO.java` | crear | entrada del endpoint, validada |
| `notificacion/controller/NotificacionController.java` | crear | `POST /api/v1/gestik/notificaciones/prueba` con Swagger |
| `src/test/.../EmailServiceImplTest`, `PlantillaCorreoTest`, `NotificacionControllerTest` | crear | las 3 pruebas aprobadas (S6) |

No se toca el `pom.xml`: `spring-boot-starter-mail` y sus pruebas ya están.

## Modelo
Sin entidades ni tablas. Esta spec no toca la BD.

## DTOs y validaciones
```java
public record NotificacionPruebaDTO(
    @NotBlank @Email @Size(max = 120)                          String destinatario,
    @NotBlank @Size(max = 150) @Pattern(regexp = "^[^\\r\\n]*$") String asunto,
    @NotBlank @Size(max = 1000)                                String mensaje) {}
```
- Mensajes en español («no puede estar vacío», «debe ser un correo válido», «no puede tener saltos de línea»…).
- `@Pattern` en `asunto` bloquea saltos de línea para que nadie inyecte cabeceras SMTP.
- `@Schema` con ejemplo válido en cada campo (`destinatario` queda como ejemplo `alumno@example.com`; quien prueba lo cambia).
- El `mensaje` sí puede tener saltos de línea: se convierten en `<br>` **después** de escapar.

## Lógica (paso a paso)
**Camino de una petición**
1. `NotificacionController.enviarPrueba` recibe el DTO ya validado y llama a `NotificacionService.enviarPrueba`.
2. El servicio publica `NotificacionPruebaEvent` con `ApplicationEventPublisher` y devuelve el texto «Correo de prueba en cola para t***@gmail.com». El controller responde **202**.
3. En otro hilo (`correo-1`, `correo-2`…), `NotificacionListener` recibe el evento. Usa `@Async` y `@TransactionalEventListener(AFTER_COMMIT, fallbackExecution = true)`; sin transacción abierta, el listener corre igual.
4. El listener pide a `PlantillaCorreo.base("Correo de prueba", mensaje)` el HTML y llama a `EmailService.enviarHtml`.
5. `EmailServiceImpl` crea el `MimeMessage`, pone remitente («GESTIK» + `app.mail.remitente`), destinatario, asunto y cuerpo HTML UTF-8, y lo envía.
6. Si todo sale bien: `log.info("Correo enviado a t***@gmail.com")`. Si falla `MailException` o el armado del mensaje: `log.warn` con una línea de la causa y no se relanza nada.

**`PlantillaCorreo.base(titulo, mensaje)`**: lee `templates/correo/base.html` una sola vez (`ClassPathResource.getContentAsString`). Reemplaza primero `{{titulo}}` y **al final** `{{mensaje}}`, ambos con `HtmlUtils.htmlEscape`; así el texto del usuario se inserta al último y no se vuelve a interpretar. El HTML usa estilos en línea y tablas simples (lo que soportan los clientes de correo), con el encabezado «GESTIK» y un pie «Mensaje de prueba generado automáticamente».

**Configuración (`application.properties`)**
```properties
spring.mail.host=${MAIL_HOST}
spring.mail.port=${MAIL_PORT:2525}
spring.mail.username=${MAIL_USERNAME}
spring.mail.password=${MAIL_PASSWORD}
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
spring.mail.properties.mail.smtp.starttls.required=true
spring.mail.properties.mail.smtp.connectiontimeout=5000
spring.mail.properties.mail.smtp.timeout=5000
spring.mail.properties.mail.smtp.writetimeout=5000
app.mail.remitente=${MAIL_FROM}
spring.task.execution.pool.core-size=2
spring.task.execution.pool.max-size=4
spring.task.execution.pool.queue-capacity=50
spring.task.execution.thread-name-prefix=correo-
```
- Sin valor por defecto en host, usuario, clave y remitente: si faltan, la app no arranca (igual que la BD), en lugar de fallar en silencio al enviar.
- Tu `application-local.properties` ya define `spring.mail.*` y `app.mail.remitente`, y esos valores **ganan** sobre los `${…}`. El resto (auth, STARTTLS, timeouts) lo aporta `application.properties`. No hay que editar tu archivo local.

## Decisiones técnicas (y alternativas descartadas)
- **Plantilla con reemplazo de texto en lugar de Thymeleaf:** una dependencia más (CLAUDE.md pide preguntar) para dos variables. Si en las specs 08 y 09 la plantilla crece, se reconsidera.
- **`@Async` sobre el listener, no sobre `EmailService`:** el evento ya separa el hilo; y `EmailService` queda simple y probable.
- **Pool de tareas por propiedades y no con un bean `ThreadPoolTaskExecutor`:** Boot ya crea el ejecutor y `@EnableAsync` lo usa; evita código.
- **`fallbackExecution = true`:** sin esto, un evento publicado fuera de una transacción se descarta en silencio (el endpoint de prueba no la tiene).
- **El servicio devuelve el texto y el controller arma el `MensajeResponse`:** mantiene la regla «el servicio no conoce HTTP».
- **Correo no se registra en la BD** (descartado, fuera de alcance): evita tocar el esquema.

## Riesgos
- **Brevo rechaza el remitente** si `MAIL_FROM` no está validado: el envío falla con `WARN` y 202 igual. Se comprueba en el primer envío real.
- **Cola llena:** si más de 54 correos esperan a la vez, Spring rechaza la tarea y el endpoint daría 500. En una prueba manual es inalcanzable; se anota.
- **Primer envío tras dormir en Render:** la app tarda ~85 s en despertar; el correo sale después. No es un fallo.
- **Endpoint abierto (S7):** se mitiga con topes de largo y plantilla fija; la protección real, en la spec 11.
- **Credenciales en `application-local.properties`:** están en `.gitignore`; antes de cada commit se revisa `git status`.

## Verificación
| CA | Cómo |
|---|---|
| 01 | `env -u …` + `./mvnw -q verify` sin variables (incluye las 3 pruebas nuevas) |
| 02 | Arrancar con perfil `local` y `GET /actuator/health` |
| 03 | **Tú, desde tu IDE**: `POST` con tu correo y revisar la bandeja y el log |
| 04 | `curl` con destinatario inválido, asunto vacío y mensaje largo |
| 05 | **Tú**: mensaje con `<script>alert(1)</script>` y revisar el correo recibido |
| 06, 07 | Yo, arrancando la app con `SPRING_MAIL_PASSWORD` o `SPRING_MAIL_HOST` erróneos (no sale ningún correo real) |
| 08 | `/v3/api-docs` y Swagger UI |
| 09 | `git grep` de patrones de secretos + revisar el log |
| 10 | `docker build` y `docker run --env-file .env`, después el mismo `POST` |
| 11, 12 | Tras cargar `MAIL_*` en Render y hacer el merge: `POST` a la URL pública y revisar el log de Render |

## Cómo se usa el endpoint (para quien prueba)
Con la app corriendo, el **destinatario es el campo `destinatario` del JSON**; no se configura en ningún archivo.
- **Swagger:** `http://localhost:8080/documentacion/swagger-ui.html` → sección de notificaciones → `POST /api/v1/gestik/notificaciones/prueba` → *Try it out* → cambiar `destinatario` por el correo donde quieres recibirlo → *Execute*.
- **curl:**
  ```bash
  curl -X POST http://localhost:8080/api/v1/gestik/notificaciones/prueba \
    -H "Content-Type: application/json" \
    -d '{"destinatario":"tu-correo@gmail.com","asunto":"Prueba GESTIK","mensaje":"Hola, esto es una prueba."}'
  ```
- **En el IDE:** ejecutar `GestikApplication` con el perfil activo `local` (IntelliJ: *Run → Edit Configurations → Active profiles: `local`*; VS Code: argumento `--spring.profiles.active=local`).
- **Resultado:** el 202 solo dice «en cola»; la prueba real es que el correo llegue (revisa también *Spam*) y el log diga `Correo enviado a t***@…`.
