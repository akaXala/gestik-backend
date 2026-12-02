# GESTIK Backend

API REST del sistema gestor de folios para una MiPyME con dos sucursales: Texcoco (`TX`) y Plutarco (`PL`). Proyecto de la materia *Web Client and Backend Development Framework* (ESCOM-IPN, 7CM2).

## Requisitos
- **Java 25**
- Maven (incluido: `./mvnw`)
- Docker (opcional)
- Base de datos YugabyteDB (YSQL, compatible con PostgreSQL 15); el esquema está en [`db/gestik.sql`](db/gestik.sql)

## Configuración
La aplicación lee las variables listadas en [`.env.example`](.env.example). Los valores nunca se suben al repositorio: usa un archivo `.env` o `src/main/resources/application-local.properties` (ambos ignorados por git).

## Ejecución
```bash
./mvnw -q verify                                          # compilar y probar (no necesita BD)
./mvnw spring-boot:run -Dspring-boot.run.profiles=local   # correr en local
docker build -t gestik . && docker run --env-file .env -p 8080:8080 gestik
```

## Direcciones
| | Local | Render |
|---|---|---|
| Swagger UI | http://localhost:8080/documentacion/swagger-ui.html | https://gestik-backend.onrender.com/documentacion/swagger-ui.html |
| Health | http://localhost:8080/actuator/health | https://gestik-backend.onrender.com/actuator/health |

El plan gratuito de Render duerme el servicio tras unos 15 minutos sin tráfico; la primera petición puede tardar cerca de un minuto.
