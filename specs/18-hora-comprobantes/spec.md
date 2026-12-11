# Spec 18 ⚡ — Hora de subida de los comprobantes en hora de México
**Estado:** Verificada · **Modo:** rápido · **Depende de:** spec 10 · Pedida por el usuario el 2026-12-10 (hallazgo de la spec 16).

# 1. Spec

## Objetivo
La fecha de subida de un comprobante (`archivos.fecha_subida`) la pone el `DEFAULT CURRENT_TIMESTAMP` de la BD. Esa función usa la zona de la conexión, que es la de la JVM. Por eso en Render, cuya JVM está en UTC, se guarda con 6 horas de más respecto a la hora de México; con el backend local sale bien. La spec 16 ya resolvió lo mismo para el historial poniendo la hora desde la aplicación. Esta spec hace lo mismo con los comprobantes.

## Requisitos funcionales
- RF-18-01: Al subir un comprobante a una orden o a una entrega, `fechaSubida` DEBE ser la hora actual de México (`America/Mexico_City`), sin importar la zona del servidor.
- RF-18-02: La respuesta del `POST …/archivos` y los listados `GET …/archivos` muestran esa misma hora.

## Reglas de negocio
- RN-18-01: La aplicación pone la hora; la BD ya no la decide. El `DEFAULT` de la columna se queda en el script como respaldo, sin cambios en el esquema.
- RN-18-02: Los comprobantes que ya existen no se modifican: no hay forma de distinguir los subidos desde Render de los subidos en local (decisión del usuario, 2026-12-10).

## Contrato de la API
Sin cambios: mismas rutas y mismo `ArchivoDTO`; solo cambia el valor de `fechaSubida` de los comprobantes nuevos.

## Criterios de aceptación
- CA-18-01: Con el backend corriendo en UTC (`-Duser.timezone=UTC`, local o Docker), un comprobante recién subido tiene la hora de México, igual que el reloj.
- CA-18-02: En Render, tras el merge, un comprobante recién subido tiene la hora de México.
- CA-18-03: `./mvnw -q verify` pasa, con una prueba de que el servicio pone la fecha de México.

## Fuera de alcance
Corregir los comprobantes existentes; cambiar el tipo de la columna a `TIMESTAMPTZ`; mostrar la hora de subida en el front.

## Supuestos
- S1 — No se tocan los existentes (decisión del usuario, 2026-12-10).

# 2. Plan
- `Archivo.fechaSubida`: la columna pasa a `insertable = true` (sigue `updatable = false`).
- `ArchivoServiceImpl.guardar`: pone `.fechaSubida(LocalDateTime.now(ZONA))` con `ZONA = America/Mexico_City`, igual que `HistorialServiceImpl`, y deja de hacer `entityManager.refresh` (ya no hace falta leer la fecha de la BD).
- Prueba en `ArchivoServiceImplTest`: la fecha guardada está a menos de un minuto de `LocalDateTime.now(America/Mexico_City)`.
- Sin cambios de base de datos.

# 3. Tareas
- [x] T01 Hora de México al subir comprobantes, con su prueba (RF-18-01, 02; RN-18-01) → `fix(archivo): guardar la hora de subida en hora de México [spec-18]`
- [x] T02 Sonar: 0 issues abiertos
- [x] T03 Verificar CA-18-01…03 (local en UTC → Docker → Render) y registrar el resultado

## Resultado de la verificación
Docker (contenedor en UTC, misma BD de Yugabyte), 2026-12-10, sesión de vendedor `amartinezh` (front en `localhost:4300` con proxy al contenedor). Datos: cliente ZZ-prueba-11 (1301), dirección 1201, orden TX-0029 (1001), comprobante 601.

| CA | Resultado | Evidencia |
|---|---|---|
| CA-18-01 | OK | El contenedor marca 02:02 UTC; el comprobante 601 se guardó `2026-12-10T20:02:54`, igual que el reloj de México (20:02:54), en la respuesta del `POST` y en el listado |
| CA-18-02 | OK | Render tras el merge de la PR #31: orden TX-0030 (ZZ-prueba-12), comprobante 602 guardado `2026-12-10T20:10:19`, igual que el reloj de México (20:10:19), en el `POST` y en el listado |
| CA-18-03 | OK | `./mvnw -q verify` 103/103 (`laFechaDeSubidaEsLaHoraDeMexico`); Sonar 0 issues (el gate solo marca `new_coverage`, que se ignora) |

Bajas (204): comprobante 601, orden 1001, dirección 1201, cliente 1301 (ZZ-prueba-11); en Render, comprobante 602, orden 1002, dirección 1202, cliente 1302 (ZZ-prueba-12).
