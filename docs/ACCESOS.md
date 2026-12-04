# Accesos

Las contraseñas **no se guardan en este repositorio**: el equipo las entrega por separado.

| Acceso | Usuario | Alcance |
|---|---|---|
| Aplicación (Swagger y API) | `profesor` | Rol Administrador: toda la API |
| Base de datos (YugabyteDB, puerto 5433, SSL) | `profesor` | Solo lectura |
| Código | — | https://github.com/akaXala/gestik-backend |

El host de la base de datos se entrega junto con las contraseñas.

## Probar la API

1. Abrir https://gestik-backend.onrender.com/documentacion/swagger-ui.html (si el servicio estaba dormido, esperar 1 o 2 minutos).
2. Pulsar **Authorize** y escribir el usuario `profesor` y su contraseña.
3. `GET /api/v1/gestik/auth/me` → **Try it out** → **Execute**: responde el usuario y su rol.
4. Para probar el correo, `POST /api/v1/gestik/notificaciones/prueba` con una dirección propia. Si no aparece, revisar la carpeta de spam.

Con `curl`:

```bash
curl -u profesor https://gestik-backend.onrender.com/api/v1/gestik/clientes
```

## Consultar la base de datos

```bash
psql "host=<host> port=5433 dbname=gestik user=profesor sslmode=require"
```

## Nota para el equipo

El usuario `profesor` de la aplicación no está en `db/gestik.sql`. Si se vuelve a ejecutar el script, hay que crearlo de nuevo por la API y volver a cambiar las contraseñas de los usuarios sembrados.
