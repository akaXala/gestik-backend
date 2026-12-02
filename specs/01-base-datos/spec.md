# Spec 01 — Base de datos
**Estado:** Implementada · **Rúbrica:** BD en la nube con DDL y DML (10), Script SQL entregable (5) · **Depende de:** — (es la base de todas las demás)

## Objetivo
Dejar `db/gestik.sql` como la única fuente de verdad del esquema: 20 tablas, triggers y datos de prueba coherentes. El script debe ejecutarse completo en YugabyteDB Aeon (YSQL, PostgreSQL 15) y el profesor debe poder consultarlo con un rol de solo lectura. Esta spec no escribe nada de Java.

## Historias de usuario
- Como equipo quiero un script SQL que cree y llene la BD en la nube sin errores, para cumplir la rúbrica y para que las specs 04–10 tengan datos reales con los que probar.
- Como backend quiero que el esquema ya tenga `correo`, borrado lógico en órdenes/entregas y la tabla `archivos`, para no cambiar el esquema después (CLAUDE.md §2.5).
- Como profesor quiero un usuario de solo lectura, para revisar tablas y datos sin poder alterarlos.
- Como equipo quiero usuarios con hashes BCrypt, para que la spec 07 y la 11 funcionen sin migrar datos.

## Requisitos funcionales
Estado de partida: `db/gestik.sql` del primer avance (434 líneas, 19 tablas; con `archivos` serán 20; ver Supuesto S1).

- **RF-01-01:** `cliente` y `empleados` DEBEN tener la columna `correo VARCHAR(120)`, nullable, con `CHECK` de formato básico de correo.
- **RF-01-02:** `orden_servicio` DEBE tener `activo_orden BOOLEAN NOT NULL DEFAULT TRUE` y `formato_entrega` DEBE tener `activo_entrega BOOLEAN NOT NULL DEFAULT TRUE`.
- **RF-01-03:** DEBE existir la tabla `archivos` tal como está definida en CLAUDE.md §5.1 (punto 3), con `DROP TABLE IF EXISTS archivos CASCADE` al inicio del script, antes de las tablas que referencia.
- **RF-01-04:** El `DROP TABLE orden_detalles` y el `DROP TYPE estatus_orden_enum` DEBEN eliminarse del script (no existen en el modelo).
- **RF-01-05:** Todas las contraseñas de `usuarios` DEBEN guardarse como hashes BCrypt válidos (`$2a$`/`$2b$`, costo 10), compatibles con `BCryptPasswordEncoder` de Spring. Ninguna contraseña en claro en el script.
- **RF-01-06:** El script DEBE incluir el DML de prueba descrito en RN-01-04 a RN-01-08. **Ningún `INSERT` fija `folio`**: lo asigna el trigger.
- **RF-01-07:** El script DEBE crear el rol `profesor` con `LOGIN` y permisos solo de lectura: `CONNECT` a la BD, `USAGE` sobre el esquema `public` y `SELECT` sobre todas las tablas existentes. Debe poder ejecutarse más de una vez sin fallar (si el rol ya existe, no se vuelve a crear).
- **RF-01-08:** El script DEBE ser ejecutable de principio a fin con un solo comando `psql -f db/gestik.sql` contra una BD vacía **y** contra una BD que ya tenga una versión anterior (por los `DROP … IF EXISTS`).
- **RF-01-09:** El script DEBE ejecutarse en la BD `gestik` de YugabyteDB Aeon y el resultado DEBE verificarse con los criterios de aceptación.
- **RF-01-10:** Los cambios de esquema DEBEN quedar solo en `db/gestik.sql`; esta spec no crea migraciones ni código Java.

## Reglas de negocio
- **RN-01-01 (folios):** el folio lo asigna la BD con el trigger, con formato `TX-0001` / `PL-0001` según la sucursal del empleado responsable (orden) o del vendedor (entrega). El contador `folio_ultimo` de cada sucursal es compartido entre órdenes y entregas.
- **RN-01-02 (totales de orden):** `subtotal`, `iva` y `total` de `orden_servicio` los recalculan los triggers a partir de las filas hijas; `saldo` es columna generada.
- **RN-01-03 (totales de entrega):** `subtotal` lo calcula el trigger; `iva` y `total` los calcula la app. Como el DML se carga **sin app**, los valores de `iva` y `total` de las entregas de prueba DEBEN cumplir la misma fórmula de CLAUDE.md §5.4: `iva = round((subtotal − descuento + costo_envio) × tasa_iva, 2)` y `total = subtotal − descuento + costo_envio + iva`.
- **RN-01-04 (clientes):** ≥ 3 clientes con teléfono de 10 dígitos y `correo`; cada uno con ≥ 1 dirección (alguno con 2), con CP de 5 dígitos.
- **RN-01-05 (órdenes de servicio):** ≥ 3 órdenes, cada una con ≥ 1 pantalla, ≥ 1 material y ≥ 1 soporte, y ≥ 1 técnico en `asignar_tecnico`. Al menos una orden por sucursal (Texcoco y Plutarco), una con 2 técnicos y una con IVA > 0 en ambas tasas. Las direcciones pertenecen al cliente de la orden.
- **RN-01-06 (entregas):** ≥ 3 entregas, **una por cada tipo** (`Domicilio`, `Envio`, `Sucursal`), cada una con ≥ 1 renglón de detalle. `Sucursal` lleva `id_sucursal_entrega` y no dirección; `Domicilio` y `Envio` llevan dirección y no sucursal. Al menos una entrega por sucursal de salida.
- **RN-01-07 (empleados):** los 6 empleados actuales llevan `correo`; al menos 2 técnicos con correo (para la spec 03).
- **RN-01-08 (coherencia):** `estatus_pago` y `anticipo` son coherentes (p. ej. «Pagado» ⇒ `anticipo = total`, «Sin pagar» ⇒ `anticipo = 0`, «Anticipo» ⇒ `0 < anticipo < total`). Las fechas de entrega cumplen `fecha_entrega >= fecha`.
- **RN-01-09 (rol `profesor`):** solo lectura: ni `INSERT`, `UPDATE`, `DELETE` ni DDL. Su contraseña **no** aparece en el repositorio (CLAUDE.md §7.1); ver Supuesto S3.
- **RN-01-10 (hashes):** los hashes son datos de prueba, no secretos; las contraseñas en claro correspondientes se documentan después en `docs/ACCESOS.md` (spec 12).

## Contrato de la API
No aplica: esta spec no expone endpoints. Su «contrato» es el esquema de `db/gestik.sql`.

| Tabla | Cambio | Tipo |
|---|---|---|
| `cliente` | + `correo VARCHAR(120)` nullable con `CHECK` | RF-01-01 |
| `empleados` | + `correo VARCHAR(120)` nullable con `CHECK` | RF-01-01 |
| `orden_servicio` | + `activo_orden BOOLEAN NOT NULL DEFAULT TRUE` | RF-01-02 |
| `formato_entrega` | + `activo_entrega BOOLEAN NOT NULL DEFAULT TRUE` | RF-01-02 |
| `archivos` | tabla nueva (CLAUDE.md §5.1.3) | RF-01-03 |
| `usuarios` | `password_hash` pasa a BCrypt | RF-01-05 |
| — | rol `profesor` de solo lectura | RF-01-07 |

## Criterios de aceptación
Se comprueban con `psql` contra YugabyteDB Aeon.

- **CA-01-01:** Dado el script, cuando se ejecuta completo con `psql -f db/gestik.sql` sobre la BD `gestik`, entonces termina sin errores (código de salida 0, con `ON_ERROR_STOP=1`).
- **CA-01-02:** Dado `SELECT version();`, entonces la respuesta indica compatibilidad con **PostgreSQL 15** (no PG11).
- **CA-01-03:** Dado `\dt` (o `information_schema.tables`), entonces existen exactamente **20 tablas** de aplicación (las 19 del primer avance + `archivos`; ver S1) y `archivos` es una de ellas. No existe `orden_detalles` ni el tipo `estatus_orden_enum`.
- **CA-01-04:** Dado el catálogo de columnas, entonces `cliente.correo` y `empleados.correo` existen y aceptan `NULL`; `orden_servicio.activo_orden` y `formato_entrega.activo_entrega` existen con default `TRUE`.
- **CA-01-05:** Dado un `UPDATE cliente SET correo='no-es-correo'`, entonces falla por el `CHECK`.
- **CA-01-06:** Dado `SELECT folio FROM orden_servicio UNION ALL SELECT folio FROM formato_entrega`, entonces todos cumplen `^(TX|PL)-[0-9]{4}$`, son únicos, y el prefijo coincide con la sucursal del empleado responsable/vendedor.
- **CA-01-07:** Dada cada `orden_servicio`, entonces `subtotal` = suma de los `total` de pantallas + materiales + soportes, y `total` = `subtotal` + IVA según las tasas; `saldo = total − anticipo`.
- **CA-01-08:** Dada cada `formato_entrega`, entonces `subtotal` = suma de `importe` del detalle, y `iva`/`total` cumplen la fórmula de RN-01-03.
- **CA-01-09:** Dado `SELECT tipo_entrega, count(*) … GROUP BY 1`, entonces aparecen `Domicilio`, `Envio` y `Sucursal`, al menos una vez cada uno.
- **CA-01-10:** Dado un `INSERT` en `orden_servicio` o `formato_entrega` con una dirección de **otro** cliente, entonces el trigger lo rechaza con `La dirección … no pertenece al cliente …`.
- **CA-01-11:** Dado un `INSERT` de orden o entrega con un empleado sin sucursal, entonces falla con `no tiene sucursal asignada`.
- **CA-01-12:** Dado `SELECT nombre_usuario, left(password_hash,4) FROM usuarios`, entonces todos empiezan con `$2a$` o `$2b$` (60 caracteres), y no hay ninguno en claro (`1234abc`). Se verifica además que al menos un hash valida contra su contraseña de prueba con el codificador BCrypt.
- **CA-01-13:** Dado el rol `profesor` conectado a la BD en la nube, entonces `SELECT` sobre cualquier tabla funciona, y `INSERT`, `UPDATE`, `DELETE` y `CREATE TABLE` fallan por permisos.
- **CA-01-14:** Dado `INSERT` en `archivos` con `id_orden` e `id_entrega` ambos nulos o ambos informados, entonces falla por el `CHECK` de exclusividad.
- **CA-01-15:** Dado que el script se vuelve a ejecutar (previa confirmación del usuario, ver §Supuestos S2), entonces termina otra vez sin errores y deja los mismos conteos de filas.
- **CA-01-16:** Dado el repositorio, entonces `db/gestik.sql` no contiene contraseñas en claro, ni la del rol `profesor`, ni credenciales de conexión.

## Fuera de alcance
- Entidades JPA, repositorios y todo código Java (specs 04–10).
- Seguridad de la aplicación (spec 11) y `docs/ACCESOS.md` (spec 12); aquí solo se dejan los hashes.
- Migraciones incrementales (Flyway/Liquibase): el script se reejecuta completo.
- Índices adicionales, particiones, vistas o procedimientos fuera de lo que ya trae el script.
- Cambiar triggers existentes, salvo que una verificación demuestre un defecto (en ese caso se corrige aquí y se avisa).

## Supuestos y preguntas abiertas
- **S1 — Conteo de tablas.** CLAUDE.md §5.1 dice que el script del primer avance «ahora tiene 19 tablas»; el recuento real de `CREATE TABLE` es 19 **sin** `archivos`, así que el resultado final son **20**. *Supuesto:* CA-01-03 verifica 20. CLAUDE.md no se modifica; solo se anota la aclaración aquí.
- **S2 — Ejecución en la nube.** El script empieza con `DROP TABLE … CASCADE`. Primera ejecución sobre BD vacía: permitida con tu aprobación de esta spec. **Cualquier reejecución** (CA-01-15) es una acción destructiva sobre la BD en la nube y se pide confirmación explícita antes (CLAUDE.md §2.5).
- **S3 — Contraseña de `profesor`.** No puede ir en el repositorio. *Supuesto:* el script la recibe como variable de `psql` (`-v profesor_pwd=…`) y el valor real se entrega al profesor por fuera del repo / en `docs/ACCESOS.md` (spec 12). **Decidido (usuario):** variable de `psql`. Plan B solo si Aeon no permite `CREATE ROLE`.
- **S4 — Correos de prueba.** *Supuesto:* los correos de clientes y empleados de prueba usan el dominio `@example.com` para no publicar correos reales. **Decidido (usuario):** se queda `@example.com` y el equipo los cambia a mano antes de la demo de la spec 03.
- **S5 — Contraseñas de prueba.** *Supuesto:* se mantiene `1234abc` como contraseña en claro de todos los usuarios de prueba (documentada en `docs/ACCESOS.md`), pero con su hash BCrypt en el script. Distinta contraseña por rol es opcional.
- **S6 — Fechas del DML.** *Supuesto:* las fechas de las órdenes y entregas de prueba son fijas (en torno al 2026-12) y no relativas a `CURRENT_DATE`, para que el script dé el mismo resultado en cada ejecución.
- **S7 — Técnicos.** *Supuesto:* en `asignar_tecnico` solo se asignan empleados cuyo usuario tiene rol «Técnico» (empleados 1, 5 y 6); el esquema no lo exige, es solo coherencia del DML.
- **S8 — Límite de folios.** `folio_ultimo` tiene `CHECK (… <= 9999)`: tras 9999 documentos por sucursal el sistema dejaría de generar folios. Se deja así (queda muy por encima de un MiPyME y del alcance del curso).
