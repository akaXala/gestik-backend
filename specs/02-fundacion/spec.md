# Spec 02 — Fundación y primer deploy
**Estado:** Borrador · **Rúbrica:** Despliegue en Render con URL pública (15), Swagger UI (10, base) · **Depende de:** Spec 01 (la BD ya existe y tiene datos)

## Objetivo
Dejar el esqueleto del backend funcionando de punta a punta: respuestas y errores comunes, configuración por variables de entorno, Swagger base, imagen Docker y una URL pública en Render que responda `/actuator/health` con la BD conectada. Todas las specs siguientes se construyen sobre esto y se prueban también en esa URL. Esta spec **no** crea endpoints de negocio.

## Historias de usuario
- Como equipo quiero una URL pública en Render que responda, para demostrar el despliegue y probar cada spec ahí desde el principio.
- Como desarrollador quiero un manejador global de errores y respuestas comunes, para que ningún controller tenga `try/catch` y toda la API responda con el mismo formato.
- Como profesor quiero abrir Swagger UI en la URL pública y ver el título, la versión y el servidor, para evaluar la documentación.
- Como equipo quiero que ningún secreto entre al repositorio ni a la imagen Docker, para cumplir CLAUDE.md §7.1.

## Requisitos funcionales
- **RF-02-01:** La clase principal DEBE estar en el paquete raíz `com.ipn.mx` (`GestikApplication`), de modo que el escaneo cubra `config`, `utilerias` y todos los módulos de las specs siguientes. El paquete actual `com.ipn.mx.gestikbackend` desaparece.
- **RF-02-02:** El proyecto DEBE compilar con la versión de Java definida en la decisión P1 y declarar la dependencia `springdoc-openapi-starter-webmvc-ui` (línea compatible con Boot 4).
- **RF-02-03:** DEBEN existir en `utilerias/dto` los records `MensajeResponse<T>(String mensaje, T datos)` y `ErrorResponse(LocalDateTime fecha, int estatus, String error, String mensaje, List<String> errores, String ruta)`, tal como en CLAUDE.md §4.3.
- **RF-02-04:** DEBE existir `ReglaNegocioException` (en `utilerias/exception`), que el servicio lanza cuando una regla de negocio no se cumple.
- **RF-02-05:** `GlobalExceptionHandler` (`@RestControllerAdvice`) DEBE traducir las excepciones según la tabla del contrato, siempre con cuerpo `ErrorResponse`. Los errores 500 inesperados se registran con `log.error` y **no** devuelven la traza ni datos internos al cliente.
- **RF-02-06:** `OpenApiConfig` DEBE definir título «GESTIK API», versión, descripción, contacto y dos servidores: local (`http://localhost:8080`) y Render (URL pública). Swagger UI DEBE servirse en `/documentacion/swagger-ui.html` y la documentación se limita a `/api/v1/**`.
- **RF-02-07:** `application.properties` (en el repo) DEBE contener solo `${VARIABLES}` y valores no sensibles: conexión a la BD (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`), `server.port=${PORT:8080}`, `spring.jpa.hibernate.ddl-auto=none`, `spring.jpa.open-in-view=false`, `spring.datasource.hikari.maximum-pool-size=5`, springdoc y Actuator.
- **RF-02-08:** Actuator DEBE exponer **solo** `health` (`management.endpoints.web.exposure.include=health`), sin detalles para el público. El indicador de correo DEBE quedar desactivado (`management.health.mail.enabled=false`) para que un SMTP caído no tumbe el health check.
- **RF-02-09:** `application-local.properties` (ya existe y está en `.gitignore`) DEBE seguir funcionando como perfil `local` sin tocar secretos del repo.
- **RF-02-10:** `./mvnw -q verify` DEBE pasar **sin variables de entorno ni acceso a la BD**. La prueba `contextLoads` actual necesita BD; se sustituye por una que arranque el contexto con un perfil `test` sin datasource, más una prueba del `GlobalExceptionHandler`.
- **RF-02-11:** DEBE existir un `Dockerfile` multi-stage (build con `maven:3.9-eclipse-temurin-<versión>`, ejecución con `eclipse-temurin:<versión>-jre`) con `JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75"`, que compile **sin tests ni BD** y exponga el puerto de `PORT`.
- **RF-02-12:** DEBE existir `.dockerignore` que deje fuera `.env`, `application-local.properties`, `target/`, `.git` y archivos del IDE, para que ningún secreto entre a la imagen.
- **RF-02-13:** La aplicación DEBE usar la zona horaria `America/Mexico_City` (variable `TZ` en el contenedor y/o configuración de la JVM), porque Render corre en UTC y las specs 08 y 09 validan fechas «de hoy».
- **RF-02-14:** `.env.example` DEBE listar todas las variables que usa la app y Render; no se agregan valores.
- **RF-02-15:** El servicio DEBE quedar desplegado en Render (plan Free, runtime Docker) desde `main`, con health check en `/actuator/health` y las variables de entorno cargadas en el panel de Render (acción del equipo).
- **RF-02-16:** La IP Allow List de YugabyteDB Aeon DEBE permitir las conexiones desde Render (acción del equipo).

## Reglas de negocio
- **RN-02-01:** Los controllers nunca capturan excepciones: todo error llega al `GlobalExceptionHandler`.
- **RN-02-02:** Una lista vacía no es un error (`200 []`); el `404` se reserva para recursos que no existen o están inactivos.
- **RN-02-03:** Ningún secreto en el repositorio, la imagen, los logs ni las respuestas de error (CLAUDE.md §7.1).
- **RN-02-04:** Los mensajes de error y de log están en español.
- **RN-02-05:** El servicio gratuito de Render se duerme tras ~15 min sin tráfico y la primera petición tarda cerca de 1 minuto: no es un fallo, y se documenta en el README (spec 12).

## Contrato de la API
Esta spec no agrega endpoints de negocio. Expone:

| Método | Ruta | Respuesta OK | Errores |
|---|---|---|---|
| GET | `/actuator/health` | 200 `{"status":"UP"}` (sin detalles) | 503 `{"status":"DOWN"}` si falla la BD |
| GET | `/documentacion/swagger-ui.html` | 200, Swagger UI | — |
| GET | `/v3/api-docs` | 200, OpenAPI JSON | — |

**Traducción de errores (`GlobalExceptionHandler`):**

| Excepción | HTTP | Contenido de `ErrorResponse` |
|---|---|---|
| `MethodArgumentNotValidException` | 400 | `errores = ["El campo <campo> <mensaje>"]` (uno por cada campo inválido) |
| `ReglaNegocioException` | 400 | `mensaje` = el de la excepción |
| `HttpMessageNotReadableException` | 400 | JSON mal formado o tipo inválido |
| `EntityNotFoundException` | 404 | `mensaje` = el de la excepción (p. ej. «El cliente 5 no existe») |
| `DataIntegrityViolationException` | 409 | causa específica legible |
| `MaxUploadSizeExceededException` | 413 | «El archivo excede el tamaño máximo permitido» |
| `DataAccessException` | 500 | causa más específica en `error` |
| `Exception` | 500 | mensaje genérico; detalle solo en el log |
| *Adicionales (S6)* `NoResourceFoundException` | 404 | ruta inexistente |
| *Adicionales (S6)* `HttpRequestMethodNotSupportedException` | 405 | método no permitido |
| *Adicionales (S6)* `MethodArgumentTypeMismatchException` | 400 | p. ej. `id` no numérico |

Forma de `ErrorResponse`: `{"fecha":"2026-12-02T10:15:30","estatus":404,"error":"Not Found","mensaje":"…","errores":[],"ruta":"/api/v1/gestik/clientes/5"}`.

## Criterios de aceptación
**Local**
- **CA-02-01:** Dado un entorno sin variables ni BD, cuando se ejecuta `./mvnw -q verify`, entonces termina sin errores y las pruebas (contexto y manejador de errores) pasan.
- **CA-02-02:** Dado el perfil `local`, cuando se levanta la app, entonces `GET /actuator/health` responde 200 `{"status":"UP"}` y el log de arranque no muestra contraseñas.
- **CA-02-03:** Dado Actuator, entonces `GET /actuator/env` y `/actuator/beans` responden 404 y `/actuator/health` no incluye `components` ni detalles.
- **CA-02-04:** Dado Swagger, cuando se abre `/documentacion/swagger-ui.html`, entonces carga y muestra «GESTIK API», versión, descripción, contacto y los servidores local y Render; `/v3/api-docs` responde 200.
- **CA-02-05:** Dada una ruta inexistente (`GET /api/v1/gestik/no-existe`), entonces responde 404 con cuerpo `ErrorResponse` completo (`fecha`, `estatus`=404, `error`, `mensaje`, `errores`, `ruta`).
- **CA-02-06:** Dada una prueba con un controller de prueba (solo en `src/test`), entonces cada excepción de la tabla produce su código y su cuerpo `ErrorResponse`; el de validación trae `errores` con el formato `El campo <campo> <mensaje>`; el 500 genérico no incluye la traza.
- **CA-02-07:** Dado el repositorio, entonces `git grep` de contraseñas o hosts de BD reales no encuentra coincidencias, y `application.properties` solo usa `${…}` para valores sensibles.

**Docker** *(requiere Docker Desktop encendido)*
- **CA-02-08:** Dado el `Dockerfile`, cuando se ejecuta `docker build -t gestik .`, entonces construye sin tests ni BD.
- **CA-02-09:** Dada la imagen, entonces su `.jar` no contiene `application-local.properties` ni `.env`, y `docker run --env-file .env -p 8080:8080 gestik` responde `UP` en `/actuator/health`.

**Render** *(URL pública)*
- **CA-02-10:** Dado el commit en `main`, cuando Render construye y despliega, entonces el build termina sin errores y el servicio queda `Live`.
- **CA-02-11:** Dada la URL pública, entonces `GET https://<servicio>.onrender.com/actuator/health` responde 200 `{"status":"UP"}` (incluye la conexión a la BD en la nube).
- **CA-02-12:** Dada la URL pública, entonces Swagger UI carga en `/documentacion/swagger-ui.html`, y su servidor «Render» coincide con la URL real.
- **CA-02-13:** Dado el log de Render, entonces las marcas de tiempo llevan el desfase de México (`-06:00`) y no aparece ninguna credencial.
- **CA-02-14:** Dado un servicio dormido, cuando llega la primera petición, entonces responde (con retraso) sin error y el health check no reinicia el servicio en bucle.

## Fuera de alcance
- Endpoints de negocio, entidades JPA y mappers (specs 04–10).
- Correo SMTP y sus propiedades `spring.mail.*` (spec 03).
- Seguridad y CORS (spec 11 / decisión posterior).
- README y `docs/ACCESOS.md` (spec 12).
- Paginación, caché, métricas adicionales o CI/CD distinto del auto-deploy de Render.

## Supuestos y preguntas abiertas
- **P1 — Versión de Java (requiere tu decisión).** CLAUDE.md pide **Java 21**; el `pom.xml` generado tiene `java.version=25`. *Recomendación:* bajar a **21** (LTS, la que dice CLAUDE.md y las imágenes `temurin:21`; compila bien con el JDK 25 local usando `--release`). Si prefieres 25, el Dockerfile usa imágenes de 25.
- **P2 — Rama base.** `spec/02-fundacion` se creó desde `spec/01-base-datos` (spec 01 aún no está en `main`). Al final se pedirá aprobación para hacer merge a `main` y `git push`; Render despliega solo desde `main`.
- **S1 — Paquete raíz.** Se mueve `GestikBackendApplication` a `com.ipn.mx.GestikApplication` (y su prueba), según CLAUDE.md §4.1. Es necesario para que se escaneen los paquetes `config`, `utilerias` y los módulos.
- **S2 — Boot 4.2.0.** CLAUDE.md dice 4.1.x, pero el proyecto ya está en 4.2.0 y compila; se queda en 4.2.0. Se anota la diferencia en el plan, no se cambia CLAUDE.md.
- **S3 — Dependencias.** Solo se agrega `springdoc-openapi-starter-webmvc-ui` (ya listada en CLAUDE.md §3). `spring-boot-devtools` ya estaba en el pom y se queda (Boot lo excluye del jar). No se agrega Spring Security (spec 11).
- **S4 — Propiedades de correo.** No se declaran `spring.mail.*` aquí: si `spring.mail.host` existe sin SMTP válido, Boot registra un indicador de salud de correo que podría poner `DOWN` el health. Se deja `management.health.mail.enabled=false` desde ahora y las propiedades entran con la spec 03.
- **S5 — Health incluye la BD.** El indicador `db` queda activo: demuestra la conexión a Yugabyte. Riesgo aceptado: si el Sandbox de Yugabyte está pausado o inalcanzable, el health responde 503 y Render reinicia el servicio. Alternativa si estorba: health sin BD (se decide en el plan).
- **S6 — Excepciones extra.** Además de la tabla de CLAUDE.md, se manejan ruta inexistente (404), método no permitido (405) y `id` no numérico (400); si no, caerían en el 500 genérico y parecerían fallas del servidor.
- **S7 — Swagger vacío.** Hasta la spec 04 no hay endpoints, así que Swagger UI mostrará «No operations defined»; es esperado.
- **S8 — Acciones del equipo en Render (🧑).** Crear el Web Service (plan Free, runtime Docker, rama `main`, health check `/actuator/health`, región **Virginia / US East**, cercana al cluster de Yugabyte en `us-east-1`), cargar `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` y `TZ` si hace falta, y agregar a la IP Allow List de Aeon las IPs de salida de Render (o `0.0.0.0/0`). Claude entrega el paso a paso en el plan.
- **S9 — Zona horaria de la BD.** La BD usa su propia zona (UTC) para los `DEFAULT CURRENT_DATE`; el backend envía las fechas explícitas desde Java en hora de México. Si apareciera una diferencia, se resuelve en las specs 08 y 09.
