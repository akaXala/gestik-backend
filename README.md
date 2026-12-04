# GESTIK — Backend

API REST de un gestor de folios para una MiPyME con dos sucursales, Texcoco (`TX`) y Plutarco (`PL`). Maneja folios de **servicio** (instalación de pantallas) y folios de **entrega** (venta y entrega de productos), además de clientes, catálogo, personal, archivos y notificaciones por correo.

Web Client and Backend Development Framework · ESCOM-IPN · grupo 7CM2
**Equipo:** Arath Jiménez Xala y Karina Pozos Cabrera.

## URL pública

| Qué | URL |
|---|---|
| API | https://gestik-backend.onrender.com/api/v1/gestik |
| Swagger UI | https://gestik-backend.onrender.com/documentacion/swagger-ui.html |
| Health | https://gestik-backend.onrender.com/actuator/health |

> El plan gratuito de Render duerme el servicio tras unos 15 minutos sin tráfico: la primera petición puede tardar de 1 a 2 minutos.

Toda la API pide usuario y contraseña (HTTP Basic). Ver [docs/ACCESOS.md](docs/ACCESOS.md).

## Tecnologías

Java 25 · Spring Boot 4 (Web MVC, Data JPA, Validation, Security, Mail, Actuator) · springdoc-openapi · YugabyteDB (YSQL, PostgreSQL 15) · Maven · Docker · Render · Brevo (SMTP, puerto 2525).

## Módulos

Rutas bajo `/api/v1/gestik`:

| Módulo | Rutas |
|---|---|
| Sesión | `/auth/me` |
| Catálogos | `/sucursales`, `/metodos-pago`, `/medios-contacto`, `/estatus-pago`, `/disponibilidades`, `/roles` |
| Productos | `/categorias-producto`, `/productos` |
| Clientes | `/clientes`, `/clientes/{id}/direcciones` |
| Personal | `/empleados`, `/usuarios` |
| Órdenes de servicio | `/ordenes-servicio`, `/ordenes-servicio/{id}/tecnicos` |
| Entregas | `/entregas` |
| Archivos (JPG, PNG o PDF, 5 MB) | `/ordenes-servicio/{id}/archivos`, `/entregas/{id}/archivos`, `/archivos/{id}` |
| Correo | `/notificaciones/prueba` |

### Permisos por rol

| Recurso | Administrador | Vendedor | Técnico |
|---|---|---|---|
| Sesión | sí | sí | sí |
| Catálogos, productos y empleados | todo | leer | leer |
| Usuarios, roles y correo de prueba | todo | no | no |
| Clientes, órdenes y entregas | todo | todo | leer |
| Archivos | todo | todo | leer y subir |

## Base de datos

El script completo (esquema, triggers, datos de prueba y rol de solo lectura) está en [db/gestik.sql](db/gestik.sql). **Borra y recrea las tablas.**

```bash
psql "host=<host> port=5433 dbname=gestik user=<usuario> sslmode=require" \
     -v ON_ERROR_STOP=1 -v profesor_pwd=<contraseña> -f db/gestik.sql
```

## Variables de entorno

Los nombres están en [.env.example](.env.example). Ningún secreto se guarda en el repositorio.

| Variable | Descripción |
|---|---|
| `DB_URL` | `jdbc:postgresql://<host>:5433/gestik?sslmode=require` |
| `DB_USERNAME`, `DB_PASSWORD` | Credenciales de la base |
| `MAIL_HOST`, `MAIL_PORT` | Servidor SMTP (en Render, puerto 2525) |
| `MAIL_USERNAME`, `MAIL_PASSWORD` | Credenciales SMTP |
| `MAIL_FROM` | Remitente verificado |
| `PORT` | Opcional, 8080 por defecto |
| `RENDER_EXTERNAL_URL` | La define Render |

## Ejecución

Requiere JDK 25 (o solo Docker).

**Con Maven:** definir las variables de entorno y ejecutar

```bash
./mvnw spring-boot:run
```

Como alternativa, crear `src/main/resources/application-local.properties` (ignorado por git) con `spring.datasource.*`, `spring.mail.*` y `app.mail.remitente`, y usar `./mvnw spring-boot:run -Dspring-boot.run.profiles=local`. Las variables `DB_*` y `MAIL_*` que ese archivo no sustituya deben seguir definidas.

**Con Docker:** copiar `.env.example` a `.env`, llenarlo (borrando `PORT` y `RENDER_EXTERNAL_URL` si quedan vacías) y ejecutar

```bash
docker build -t gestik .
docker run --env-file .env -p 8080:8080 gestik
```

Swagger local: http://localhost:8080/documentacion/swagger-ui.html

**Pruebas:** `./mvnw verify` (no necesitan base de datos).

## Proceso

Desarrollo guiado por especificaciones: cada funcionalidad tiene su spec, plan, tareas y resultado de verificación en [specs/](specs/ROADMAP.md).
