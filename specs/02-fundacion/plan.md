# Plan 02 — Fundación y primer deploy

## Archivos a crear / modificar
| Archivo | Acción |
|---|---|
| `pom.xml` | + `springdoc-openapi-starter-webmvc-ui` **3.2.1** (su POM padre es Boot 4.2.0, la misma versión del proyecto) |
| `src/main/java/com/ipn/mx/GestikApplication.java` | Mover desde `com/ipn/mx/gestikbackend/GestikBackendApplication.java` (`git mv`) y renombrar la clase |
| `src/main/java/com/ipn/mx/utilerias/dto/MensajeResponse.java`, `ErrorResponse.java` | Crear (records) |
| `src/main/java/com/ipn/mx/utilerias/exception/ReglaNegocioException.java`, `GlobalExceptionHandler.java` | Crear |
| `src/main/java/com/ipn/mx/config/OpenApiConfig.java` | Crear |
| `src/main/resources/application.properties` | Reescribir (solo `${VARIABLES}` y valores no sensibles) |
| `src/test/resources/application-test.properties` | Crear (arranque sin BD) |
| `src/test/java/com/ipn/mx/GestikApplicationTests.java` | Mover y adaptar (`@ActiveProfiles("test")`) |
| `src/test/java/com/ipn/mx/utilerias/exception/GlobalExceptionHandlerTest.java` + `ErroresPruebaController.java` | Crear (solo en `src/test`; no se empaquetan) |
| `Dockerfile`, `.dockerignore` | Crear |
| `.env.example` | + `PORT` y `RENDER_EXTERNAL_URL` (solo nombres) |

No hay entidades, repositorios ni endpoints de negocio.

## Modelo: entidades y mapeo JPA
No aplica. La BD solo se configura (datasource, `ddl-auto=none`, `open-in-view=false`, pool de 5).

## DTOs y validaciones
- `MensajeResponse<T>(String mensaje, T datos)` y `ErrorResponse(LocalDateTime fecha, int estatus, String error, String mensaje, List<String> errores, String ruta)`, ambos con `@Schema(description, example)` en cada campo para Swagger.
- `errores` nunca es `null`: lista vacía cuando no aplica.

## Lógica del manejador (`GlobalExceptionHandler`)
Un método privado `respuesta(HttpStatus, String error, String mensaje, List<String> errores, HttpServletRequest)` arma el `ErrorResponse` (fecha = `LocalDateTime.now()`, ruta = `getRequestURI()`). Un método `@ExceptionHandler` por excepción:

| Excepción | Estatus | `error` | `mensaje` |
|---|---|---|---|
| `MethodArgumentNotValidException` | 400 | «Bad Request» | «Datos inválidos»; `errores` = `"El campo " + campo + " " + mensaje` por cada `FieldError` |
| `ReglaNegocioException` | 400 | «Bad Request» | el de la excepción |
| `HttpMessageNotReadableException` | 400 | «Bad Request» | «El cuerpo de la petición no es un JSON válido o tiene un tipo incorrecto» (no se devuelve el detalle del parser) |
| `MethodArgumentTypeMismatchException` | 400 | «Bad Request» | «El parámetro '<nombre>' tiene un valor inválido» |
| `EntityNotFoundException` | 404 | «Not Found» | el de la excepción |
| `NoResourceFoundException` | 404 | «Not Found» | «La ruta <ruta> no existe» |
| `HttpRequestMethodNotSupportedException` | 405 | «Method Not Allowed» | «El método <X> no está permitido en esta ruta» |
| `DataIntegrityViolationException` | 409 | causa específica | «La operación viola una restricción de la base de datos» |
| `MaxUploadSizeExceededException` | 413 | «Payload Too Large» | «El archivo excede el tamaño máximo permitido» |
| `DataAccessException` | 500 | causa específica | «Error al acceder a la base de datos» |
| `Exception` | 500 | «Internal Server Error» | «Ocurrió un error inesperado»; `log.error` con la traza |

**Causa específica = solo la primera línea** de `getMostSpecificCause().getMessage()`. El driver de PostgreSQL agrega líneas `DETALLE:` con la fila completa que falló (se vio en la verificación de la spec 01, con valores y hashes); esas líneas **no** deben llegar al cliente (RN-02-03). Los demás manejadores registran con `log.warn`, sin traza.

Spring elige el manejador más específico, así que `DataIntegrityViolationException` (409) gana sobre su padre `DataAccessException` (500).

## Configuración
**`application.properties`:**
```
spring.application.name=gestik-backend
server.port=${PORT:8080}

spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.datasource.hikari.maximum-pool-size=5
spring.jpa.hibernate.ddl-auto=none
spring.jpa.open-in-view=false

springdoc.swagger-ui.path=/documentacion/swagger-ui.html
springdoc.paths-to-match=/api/v1/**

management.endpoints.web.exposure.include=health
management.endpoint.health.show-details=never
management.health.mail.enabled=false
app.url-render=${RENDER_EXTERNAL_URL:https://gestik-backend.onrender.com}
```
- El perfil `local` (`application-local.properties`, ya existente y fuera de Git) sobrescribe `spring.datasource.*` con valores reales; no se toca.
- `RENDER_EXTERNAL_URL` la inyecta Render solo; el valor por defecto es el nombre de servicio previsto y se confirma al crear el servicio.
- **Zona horaria:** `-Duser.timezone=America/Mexico_City` dentro de `JAVA_TOOL_OPTIONS` (en el Dockerfile). Es preferible a la variable `TZ`: no depende de que la imagen tenga `tzdata`. En local y en pruebas no se fuerza.

**`OpenApiConfig`:** `OpenAPI` con `Info` (título «GESTIK API», versión «2.0.0», descripción, contacto con nombre del equipo y materia, **sin correo**) y dos `Server`. El primero depende del entorno: si `RENDER_EXTERNAL_URL` existe, Render va primero (Swagger usa el primer servidor por defecto, así «Try it out» pega a la URL pública); si no, va primero el local.

## Pruebas (RF-02-10)
- `application-test.properties` excluye las autoconfiguraciones de `DataSource`, Hibernate y repositorios JPA con `spring.autoconfigure.exclude`. **En Boot 4 esas clases cambiaron de paquete** (`org.springframework.boot.jdbc.autoconfigure…`, `…hibernate.autoconfigure…`); los nombres exactos se leen del jar al implementar, no se inventan. **Plan B:** si el contexto sigue pidiendo BD, se elimina `contextLoads` y la cobertura la da la prueba del manejador (CA-02-01 sigue cumpliéndose).
- `GlobalExceptionHandlerTest`: `@WebMvcTest(ErroresPruebaController.class)` + `MockMvc`. El controller de prueba lanza cada excepción de la tabla; incluye un `POST` con un `record` validado (`@NotBlank`) para el 400 de validación y un `GET /{id}` con `Integer` para el de tipo. Aserciones: código, campos de `ErrorResponse`, y que el 500 genérico no contenga la traza ni el texto original. Una aserción extra: un `DataIntegrityViolationException` con mensaje de varias líneas devuelve solo la primera.
- Los imports de pruebas de Boot 4 (`@WebMvcTest`, `@MockitoBean`) se verifican al compilar.

## Dockerfile y .dockerignore
```
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline          # capa cacheable de dependencias
COPY src ./src
RUN mvn -q -B package -DskipTests            # sin tests: no hay BD ni variables en el build

FROM eclipse-temurin:25-jre
WORKDIR /app
RUN groupadd -r gestik && useradd -r -g gestik gestik
COPY --from=build /app/target/*.jar app.jar
USER gestik
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -Duser.timezone=America/Mexico_City"
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```
(Las dos imágenes con Java 25 existen en Docker Hub; se comprobó con `docker manifest inspect`.)

`.dockerignore`: `.git`, `.idea`, `target`, `.env`, `.env.*`, `**/application-local.properties`, `specs`, `docs`, `db`, `*.md`. Así ningún secreto entra al contexto de build.

## Decisiones técnicas (y alternativas descartadas)
| Decisión | Alternativa descartada | Motivo |
|---|---|---|
| `springdoc 3.2.1` | 3.0.x / 3.1.x | Su POM padre es Boot 4.2.0, exactamente el del proyecto |
| `-Duser.timezone` en `JAVA_TOOL_OPTIONS` | `ENV TZ` | No depende de `tzdata` de la imagen |
| Primera línea del mensaje del driver en 409/500 | Mensaje completo | Evita filtrar filas, valores y hashes al cliente |
| `RENDER_EXTERNAL_URL` para el servidor de Swagger | URL fija en el código | Render la define sola; no se cuela un nombre que podría diferir |
| Controller de prueba solo en `src/test` | Endpoint de demostración en `main` | No agrega superficie de API ni código muerto |
| Usuario sin privilegios en la imagen | Correr como `root` | Práctica mínima de seguridad, cuesta dos líneas |

## Riesgos
- **Nombres de clases de Boot 4:** autoconfiguraciones a excluir e imports de `@WebMvcTest`. Se mitiga leyendo el jar; plan B para `contextLoads` descrito arriba.
- **Memoria en Render Free (512 MB):** con `MaxRAMPercentage=75` el heap queda en ~384 MB. Si Render mata el proceso por falta de memoria, se prueba `-XX:+UseSerialGC` y bajar a 65 %.
- **Health con BD (S5):** si el Sandbox de Yugabyte está pausado, el health responde 503 y Render reinicia el servicio. Si estorba en la demo, se separa el health de la BD.
- **IP Allow List de Aeon:** si no incluye las IPs de Render el arranque falla al conectar. Se resuelve en la consola de Aeon (paso 5 de abajo).
- **Primera petición tras dormir (~1 min):** esperado en plan Free; en el health check de Render no debería provocar reinicios, se comprueba en CA-02-14.
- **Nombre del servicio en Render:** si `gestik-backend` ya está tomado, Render agrega un sufijo y cambia la URL; `RENDER_EXTERNAL_URL` lo absorbe en Swagger.

## Verificación (cómo se comprueba cada CA)
| CA | Cómo |
|---|---|
| 01 | Sin variables de BD: `./mvnw -q verify` (hay que ver las pruebas de contexto y de manejador pasar) |
| 02, 03 | `./mvnw spring-boot:run -Dspring-boot.run.profiles=local`; `curl /actuator/health`, `/actuator/env`, `/actuator/beans`; revisar el log de arranque |
| 04 | Abrir `/documentacion/swagger-ui.html` y `curl /v3/api-docs` (título, versión, contacto, 2 servidores) |
| 05 | `curl -i /api/v1/gestik/no-existe` → 404 con `ErrorResponse` |
| 06 | `GlobalExceptionHandlerTest` |
| 07 | `git grep` por el host y la contraseña de la BD (leídos de `.env`) en archivos versionados |
| 08, 09 | `docker build -t gestik .`; `docker run --env-file .env -p 8080:8080 gestik`; sacar el jar con `docker create` + `docker cp` y listarlo con `jar tf` buscando `application-local` y `.env` |
| 10–14 | Tras el deploy: `curl` a la URL pública (health, Swagger, 404), log de Render y una petición tras >15 min de inactividad |

## Pasos manuales para Render y Aeon (🧑 equipo)
Se hacen **después** de que el merge a `main` esté aprobado y subido (tarea T10).

1. **Render → New + → Web Service** → conectar el repositorio `gestik-backend` en GitHub (dar permiso si lo pide) → rama **`main`**.
2. **Name:** `gestik-backend` · **Language/Runtime:** *Docker* · **Region:** *Virginia (US East)* · **Instance Type:** *Free* · deja *Root Directory* vacío y *Dockerfile Path* `./Dockerfile`.
3. **Advanced → Health Check Path:** `/actuator/health` · *Auto-Deploy:* *On Commit*.
4. **Environment Variables:** `DB_URL` (`jdbc:postgresql://<host>:5433/gestik?sslmode=require`), `DB_USERNAME`, `DB_PASSWORD` (los mismos valores de tu `.env`). No pongas `PORT`: Render lo inyecta. Los `MAIL_*` se cargan en la spec 03.
5. **Yugabyte Aeon → Network Access → IP Allow List:** crear una lista que permita a Render y asociarla al cluster. Opción rápida para el Sandbox: `0.0.0.0/0` (CLAUDE.md lo permite); opción más estricta: las IPs de salida que Render muestra en *Service → Connect → Outbound*.
6. **Create Web Service** y observar *Logs*: el primer build tarda varios minutos. Cuando diga *Live*, pásame la URL.
