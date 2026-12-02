# Tareas 02 — Fundación y primer deploy

Un commit por tarea; antes de cada commit, `./mvnw -q compile`.

- [x] T01 Agregar `springdoc` 3.2.1 al `pom.xml`; mover la clase principal a `com.ipn.mx.GestikApplication` y su prueba a `com.ipn.mx` con `git mv` (RF-02-01, RF-02-02) → `chore(proyecto): paquete raíz com.ipn.mx y dependencia springdoc [spec-02]`
- [x] T02 `MensajeResponse`, `ErrorResponse` y `ReglaNegocioException` en `utilerias` (RF-02-03, RF-02-04) → `feat(utilerias): respuestas comunes y excepción de reglas de negocio [spec-02]`
- [x] T03 `GlobalExceptionHandler` con la tabla de excepciones; en 409/500 solo la primera línea del mensaje del driver (RF-02-05, RN-02-01, RN-02-03) → `feat(utilerias): manejador global de excepciones [spec-02]`
- [x] T04 `application.properties` con variables de entorno, Actuator solo `health`, springdoc; `.env.example` con `PORT` y `RENDER_EXTERNAL_URL` (RF-02-07, RF-02-08, RF-02-09, RF-02-14) → `chore(config): propiedades por variables de entorno y actuator [spec-02]`
- [x] T05 `OpenApiConfig` con info, contacto y servidores local/Render (RF-02-06) → `feat(config): configuración base de OpenAPI y Swagger UI [spec-02]`
- [x] T06 Pruebas: `application-test.properties` y `GestikApplicationTests` sin BD; `GlobalExceptionHandlerTest` con controller de prueba (RF-02-10) → `test(utilerias): contexto sin BD y pruebas del manejador de errores [spec-02]`
- [x] T07 `Dockerfile` multi-stage (Java 25, usuario sin privilegios, zona horaria, `MaxRAMPercentage=75`) y `.dockerignore` (RF-02-11, RF-02-12, RF-02-13) → `chore(deploy): Dockerfile multi-stage y dockerignore para Render [spec-02]`
- [x] T08 Verificación local: CA-02-01 a CA-02-07 (`verify`, perfil `local`, `curl`) y registrar resultados
- [x] T09 Verificación Docker: CA-02-08 y CA-02-09 y registrar resultados
- [x] T10 **Pedir aprobación** y hacer merge de `spec/02-fundacion` a `main` + `git push` (Render despliega desde `main`)
- [x] T11 🧑 Crear el servicio en Render, cargar variables y abrir la IP Allow List de Aeon (RF-02-15, RF-02-16; pasos en `plan.md`)
- [x] T12 Verificar CA-02-10 a CA-02-14 en la URL pública, registrar resultados, estado `Verificada` y actualizar `ROADMAP.md` → `docs(spec): verificación de la fundación en Render [spec-02]`

## Resultado de la verificación
Local y Docker: 2026-12-01, Windows, JDK 25, Docker 29.7.2, BD en Yugabyte vía perfil `local` / `.env`.

| CA | Resultado | Evidencia (comando / respuesta) |
|---|---|---|
| CA-02-01 | OK | `env -u DB_URL -u DB_USERNAME -u DB_PASSWORD ./mvnw verify` → `Tests run: 12, Failures: 0, Errors: 0` (1 de contexto con perfil `test` + 11 del manejador), `BUILD SUCCESS` |
| CA-02-02 | OK | `./mvnw spring-boot:run -Dspring-boot.run.profiles=local` → `Started GestikApplication in 5.8 s`, `HikariPool-1 - Start completed`; `GET /actuator/health` → `200 {"groups":["liveness","readiness"],"status":"UP"}`; el log no contiene la contraseña de la BD (0 coincidencias) |
| CA-02-03 | OK | `/actuator/env`, `/beans`, `/info`, `/metrics` → 404; el health no incluye `components` |
| CA-02-04 | OK | `/documentacion/swagger-ui.html` → 302 a `/documentacion/swagger-ui/index.html` → 200; `/v3/api-docs` → `title: GESTIK API`, `version: 2.0.0`, descripción, contacto y 2 servidores (`http://localhost:8080` y `https://gestik-backend.onrender.com`) |
| CA-02-05 | OK | `GET /api/v1/gestik/no-existe` → `404 {"fecha":"…","estatus":404,"error":"Not Found","mensaje":"La ruta /api/v1/gestik/no-existe no existe","errores":[],"ruta":"/api/v1/gestik/no-existe"}` |
| CA-02-06 | OK | `GlobalExceptionHandlerTest`: 11 pruebas (validación, regla de negocio, JSON inválido, tipo inválido, 404 entidad, 404 ruta, 405, 409 sin filas del driver, 413, 500 con causa, 500 genérico sin detalle) |
| CA-02-07 | OK (por patrones) | `.env` y `application-local.properties` ignorados por git y no versionados; `git grep` de patrones de secretos (`jdbc:postgresql://<host>`, `smtp-relay`, `password=`, llaves) sin coincidencias reales (solo variables vacías de `mvnw`); en `application.properties` los datos sensibles son `${…}`. No se compararon los valores reales de `.env` contra el repo (el clasificador bloqueó cargarlos) |
| CA-02-08 | OK | `docker build -t gestik .` → exit 0, imagen 612 MB, sin tests ni BD |
| CA-02-09 | OK | `app.jar` de la imagen: 242 entradas, sin `application-local*` ni `.env`, solo `application.properties`, 6 clases propias y sin `ErroresPruebaController`. `docker run --env-file .env -p 8080:8080 gestik` → health `200 UP`, Swagger 200, 404 uniforme. Usuario `gestik` (uid 999) y `JAVA_TOOL_OPTIONS` con `-Duser.timezone=America/Mexico_City` (logs `-06:00` dentro del contenedor UTC) |
| CA-02-10 | OK | Render construyó la imagen desde `main` y el servicio quedó `Live`; en el log `Started GestikApplication in 84.293 seconds` (arranque en frío, JRE 25.0.5.1, Tomcat en el puerto 10000 que inyecta Render) |
| CA-02-11 | OK | `GET https://gestik-backend.onrender.com/actuator/health` → `200 {"groups":["liveness","readiness"],"status":"UP"}` (3 de 3, 0.24–0.33 s). Log: `HikariPool-1 - Start completed`, `Database version: 15.12`, catálogo `gestik/public` |
| CA-02-12 | OK | `/documentacion/swagger-ui.html` → 200 (con redirección); `/v3/api-docs` → `servers[0] = https://gestik-backend.onrender.com` («Servidor en Render»), `servers[1] = http://localhost:8080`; ruta inexistente → 404 con `ErrorResponse` propio |
| CA-02-13 | OK | Log de Render: todas las marcas de tiempo terminan en `-06:00` (`2026-12-01T23:52:10.915-06:00`…). No aparecen usuario, contraseña ni llaves. Hibernate sí imprime la URL JDBC (`us-east-1.<id-del-cluster>.aws.yugabyte.cloud:5433/gestik?sslmode=require`): es host y nombre de BD, no una credencial |
| CA-02-14 | OK | Con el servicio dormido, la primera petición lo despertó (arranque de ~84 s según el log) y respondió sin error, observado por el equipo. El log muestra un solo arranque, sin reinicios en bucle. Mi primer `curl` tras el despertar cortó con código 000 a los 19 s; los siguientes respondieron 200, así que el cliente debe reintentar o esperar ~1.5 min |

## Observaciones
- **Render:** el primer intento falló con `SocketTimeoutException` porque la IP Allow List de Aeon no incluía a Render; se resolvió agregando a la lista las *Outbound IP Addresses* de Render (rangos compartidos de la región). Si vuelve el timeout, revisar primero que Render no haya cambiado el rango.
- El arranque en frío tarda ~84 s (contexto de Spring 32 s, Hibernate/Hikari ~25 s): hay que avisarlo en el README y en `docs/ACCESOS.md`.
- **Memoria (riesgo de Render Free):** contenedor con `-m 512m`, tras ~90 peticiones: 257.5 MiB (50 %), `OOMKilled=false`, `UP`. No hace falta ajustar `MaxRAMPercentage` ni el GC por ahora.
- El `WARN` de SpringDoc («endpoint enabled by default») es informativo: Swagger debe estar activo en producción para la rúbrica.
- Los `ERROR` del log durante `verify` son los 500 provocados a propósito por las pruebas.
