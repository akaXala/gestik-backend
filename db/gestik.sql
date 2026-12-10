-- ---------------------------------------------------------------------
-- GESTIK: esquema, triggers y datos de prueba (YugabyteDB / PostgreSQL 15)
-- Uso (psql >= 13):
--   psql "host=... port=5433 dbname=gestik user=... sslmode=require" \
--        -v ON_ERROR_STOP=1 -v profesor_pwd=<contraseña del rol profesor> -f db/gestik.sql
-- ATENCIÓN: borra y recrea todas las tablas.
-- ---------------------------------------------------------------------
\if :{?profesor_pwd}
\else
    \echo 'Falta la variable profesor_pwd (contraseña del rol profesor). Usa: psql ... -v profesor_pwd=<contraseña> -f db/gestik.sql'
    \quit
\endif

DROP TABLE IF EXISTS historial_folio           CASCADE;
DROP TABLE IF EXISTS archivos                  CASCADE;
DROP TABLE IF EXISTS formato_entrega_detalle   CASCADE;
DROP TABLE IF EXISTS formato_entrega           CASCADE;
DROP TABLE IF EXISTS asignar_tecnico           CASCADE;
DROP TABLE IF EXISTS orden_servicio_soporte    CASCADE;
DROP TABLE IF EXISTS orden_servicio_material   CASCADE;
DROP TABLE IF EXISTS orden_servicio_pantalla   CASCADE;
DROP TABLE IF EXISTS orden_servicio            CASCADE;
DROP TABLE IF EXISTS productos                 CASCADE;
DROP TABLE IF EXISTS categoria_producto        CASCADE;
DROP TABLE IF EXISTS direcciones               CASCADE;
DROP TABLE IF EXISTS cliente                   CASCADE;
DROP TABLE IF EXISTS disponibilidad_soporte    CASCADE;
DROP TABLE IF EXISTS estatus_pago              CASCADE;
DROP TABLE IF EXISTS medio_contacto            CASCADE;
DROP TABLE IF EXISTS metodo_pago               CASCADE;
DROP TABLE IF EXISTS empleados                 CASCADE;
DROP TABLE IF EXISTS sucursales                CASCADE;
DROP TABLE IF EXISTS usuarios                  CASCADE;
DROP TABLE IF EXISTS roles                     CASCADE;
DROP TYPE  IF EXISTS tipo_entrega_enum  CASCADE;

CREATE TYPE tipo_entrega_enum  AS ENUM ('Domicilio', 'Envio', 'Sucursal');

-- ---------------------------------------------------------------------
-- CATÁLOGOS
-- ---------------------------------------------------------------------
CREATE TABLE sucursales (
    id_sucursal     SERIAL PRIMARY KEY,
    nombre          VARCHAR(120) NOT NULL UNIQUE,
    prefijo_folio   CHAR(2) NOT NULL UNIQUE CHECK (prefijo_folio ~ '^[A-Z]{2}$'),  -- TX, PL
    folio_ultimo    INT NOT NULL DEFAULT 0 CHECK (folio_ultimo BETWEEN 0 AND 9999), -- contador compartido
    activo_sucursal BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE metodo_pago (            -- "Forma de pago"
    id_metodo     SERIAL PRIMARY KEY,
    tipo          VARCHAR(50) NOT NULL UNIQUE,
    activo_metodo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE medio_contacto (         -- "Medio de contacto / medio de venta" (servicio y entregas)
    id_medio_contacto SERIAL PRIMARY KEY,
    nombre            VARCHAR(50) NOT NULL UNIQUE,
    activo            BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE estatus_pago (           -- Pagado / Sin pagar / ...
    id_estatus_pago SERIAL PRIMARY KEY,
    nombre          VARCHAR(30) NOT NULL UNIQUE
);

CREATE TABLE disponibilidad_soporte ( -- "Disponibilidad" de soportes (servicio)
    id_disponibilidad SERIAL PRIMARY KEY,
    nombre            VARCHAR(30) NOT NULL UNIQUE
);

CREATE TABLE categoria_producto (     -- filtro y combo del catálogo de productos
    id_categoria     SERIAL PRIMARY KEY,
    nombre           VARCHAR(100) NOT NULL UNIQUE,
    activo_categoria BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE productos (              -- pantalla "Catálogo de Productos"; alimenta los datalist
    id_producto     SERIAL PRIMARY KEY,
    nombre          VARCHAR(100) NOT NULL UNIQUE,
    precio          NUMERIC(10,2) NOT NULL CHECK (precio > 0),
    activo_producto BOOLEAN NOT NULL DEFAULT TRUE,
    id_categoria    INT NOT NULL REFERENCES categoria_producto(id_categoria)
);
CREATE INDEX idx_productos_categoria ON productos(id_categoria);

-- ---------------------------------------------------------------------
-- SEGURIDAD Y PERSONAL
-- ---------------------------------------------------------------------
CREATE TABLE roles (
    id_rol     SERIAL PRIMARY KEY,
    nombre_rol VARCHAR(50) NOT NULL UNIQUE,
    activo_rol BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE usuarios (
    id_usuario     SERIAL PRIMARY KEY,
    nombre_usuario VARCHAR(50)  NOT NULL UNIQUE,
    password_hash  VARCHAR(250) NOT NULL,
    activo_usuario BOOLEAN NOT NULL DEFAULT TRUE,
    id_rol         INT NOT NULL REFERENCES roles(id_rol)
);

CREATE TABLE empleados (
    id_empleado     SERIAL PRIMARY KEY,
    nombre          VARCHAR(75) NOT NULL,
    activo_empleado BOOLEAN NOT NULL DEFAULT TRUE,
    correo          VARCHAR(120) CHECK (correo ~ '^[^@[:space:]]+@[^@[:space:]]+\.[^@[:space:]]+$'),  -- destinatario de notificaciones
    id_sucursal     INT REFERENCES sucursales(id_sucursal),           -- antes era texto
    id_usuario      INT UNIQUE REFERENCES usuarios(id_usuario)        -- opcional: instaladores sin login
);

-- ---------------------------------------------------------------------
-- CLIENTES Y DIRECCIONES
-- ---------------------------------------------------------------------
CREATE TABLE cliente (
    id_cliente     SERIAL PRIMARY KEY,
    nombre         VARCHAR(150) NOT NULL,            -- el formulario captura un solo "Nombre completo"
    empresa        VARCHAR(100),
    telefono       VARCHAR(10) NOT NULL CHECK (telefono ~ '^[0-9]{10}$'),
    correo         VARCHAR(120) CHECK (correo ~ '^[^@[:space:]]+@[^@[:space:]]+\.[^@[:space:]]+$'),  -- destinatario de notificaciones
    activo_cliente BOOLEAN NOT NULL DEFAULT TRUE
);
CREATE INDEX idx_cliente_telefono ON cliente(telefono);

CREATE TABLE direcciones (
    id_direccion     SERIAL PRIMARY KEY,
    direccion        VARCHAR(150) NOT NULL,          -- "Calle y número"
    colonia          VARCHAR(75)  NOT NULL,
    ciudad           VARCHAR(75)  NOT NULL,          -- ciudad o alcaldía
    cp               VARCHAR(5)   NOT NULL CHECK (cp ~ '^[0-9]{5}$'),
    referencias      VARCHAR(250),                   -- opcional en el formulario
    activo_direccion BOOLEAN NOT NULL DEFAULT TRUE,
    id_cliente       INT NOT NULL REFERENCES cliente(id_cliente)
);

-- ---------------------------------------------------------------------
-- REGISTRO DE SERVICIO (instalación)
-- ---------------------------------------------------------------------
CREATE TABLE orden_servicio (
    id_orden              SERIAL PRIMARY KEY,
    folio                 VARCHAR(7) NOT NULL UNIQUE CHECK (folio ~ '^[A-Z]{2}-[0-9]{4}$'),  -- lo asigna el trigger
    fecha_creacion        DATE NOT NULL DEFAULT CURRENT_DATE,
    fecha_instalacion     DATE NOT NULL,
    hora_instalacion      TIME NOT NULL,
    observaciones         VARCHAR(500),
    activo_orden          BOOLEAN NOT NULL DEFAULT TRUE,   -- borrado lógico

    -- IVA (cada sección tiene su tasa; ej. 0.16)
    iva_servicio_tasa     NUMERIC(5,4) NOT NULL DEFAULT 0 CHECK (iva_servicio_tasa >= 0),
    iva_material_tasa     NUMERIC(5,4) NOT NULL DEFAULT 0 CHECK (iva_material_tasa >= 0),

    -- Totales (los recalcula el trigger a partir de las filas)
    subtotal              NUMERIC(12,2) NOT NULL DEFAULT 0,
    iva                   NUMERIC(12,2) NOT NULL DEFAULT 0,
    total                 NUMERIC(12,2) NOT NULL DEFAULT 0,
    anticipo              NUMERIC(12,2) NOT NULL DEFAULT 0 CHECK (anticipo >= 0),
    saldo                 NUMERIC(12,2) GENERATED ALWAYS AS (total - anticipo) STORED,

    id_cliente            INT NOT NULL REFERENCES cliente(id_cliente),
    id_direccion          INT NOT NULL REFERENCES direcciones(id_direccion),
    id_medio_contacto     INT NOT NULL REFERENCES medio_contacto(id_medio_contacto),
    id_empleado           INT NOT NULL REFERENCES empleados(id_empleado),   -- empleado responsable
    id_estatus_pago       INT NOT NULL REFERENCES estatus_pago(id_estatus_pago),
    id_metodo             INT NOT NULL REFERENCES metodo_pago(id_metodo),
    id_disponibilidad     INT REFERENCES disponibilidad_soporte(id_disponibilidad)
);

-- "Datos de servicio": tamaño de pantalla x tipo de instalación
CREATE TABLE orden_servicio_pantalla (
    id_pantalla      SERIAL PRIMARY KEY,
    id_orden         INT NOT NULL REFERENCES orden_servicio(id_orden) ON DELETE CASCADE,
    tamano_pantallas VARCHAR(10) NOT NULL CHECK (tamano_pantallas IN ('32-43','49-55','65-75','85+')),
    muro_firme       NUMERIC(10,2) NOT NULL DEFAULT 0 CHECK (muro_firme  >= 0),
    plafon_falso     NUMERIC(10,2) NOT NULL DEFAULT 0 CHECK (plafon_falso >= 0),
    techo            NUMERIC(10,2) NOT NULL DEFAULT 0 CHECK (techo       >= 0),
    desmontaje       NUMERIC(10,2) NOT NULL DEFAULT 0 CHECK (desmontaje  >= 0),
    total            NUMERIC(10,2) GENERATED ALWAYS AS (muro_firme + plafon_falso + techo + desmontaje) STORED
);

-- "Material de instalación y otros servicios"
CREATE TABLE orden_servicio_material (
    id_material     SERIAL PRIMARY KEY,
    id_orden        INT NOT NULL REFERENCES orden_servicio(id_orden) ON DELETE CASCADE,
    id_producto     INT REFERENCES productos(id_producto) ON DELETE SET NULL,  -- NULL si se escribió libre o se eliminó del catálogo
    descripcion     VARCHAR(150) NOT NULL,
    cantidad        INT NOT NULL CHECK (cantidad > 0),
    precio_unitario NUMERIC(10,2) NOT NULL CHECK (precio_unitario >= 0),
    total           NUMERIC(12,2) GENERATED ALWAYS AS (cantidad * precio_unitario) STORED
);

-- "Soportes / pedestales para pantallas"
CREATE TABLE orden_servicio_soporte (
    id_soporte      SERIAL PRIMARY KEY,
    id_orden        INT NOT NULL REFERENCES orden_servicio(id_orden) ON DELETE CASCADE,
    descripcion     VARCHAR(20) NOT NULL CHECK (descripcion IN ('Fijo','Inclinable','Articulado','Pedestal','Techo')),
    cantidad        INT NOT NULL CHECK (cantidad > 0),
    precio_unitario NUMERIC(10,2) NOT NULL CHECK (precio_unitario >= 0),
    total           NUMERIC(12,2) GENERATED ALWAYS AS (cantidad * precio_unitario) STORED
);

-- Instaladores (uno o varios por orden)
CREATE TABLE asignar_tecnico (
    id_orden    INT NOT NULL REFERENCES orden_servicio(id_orden) ON DELETE CASCADE,
    id_empleado INT NOT NULL REFERENCES empleados(id_empleado),
    PRIMARY KEY (id_orden, id_empleado)
);

-- ---------------------------------------------------------------------
-- FORMATO DE ENTREGA
-- ---------------------------------------------------------------------
CREATE TABLE formato_entrega (
    id_entrega          SERIAL PRIMARY KEY,
    folio               VARCHAR(7) NOT NULL UNIQUE CHECK (folio ~ '^[A-Z]{2}-[0-9]{4}$'),  -- lo asigna el trigger
    fecha               DATE NOT NULL DEFAULT CURRENT_DATE,
    tipo_entrega        tipo_entrega_enum NOT NULL,
    fecha_entrega       DATE NOT NULL,
    observaciones       VARCHAR(500),
    activo_entrega      BOOLEAN NOT NULL DEFAULT TRUE,   -- borrado lógico

    -- Montos
    subtotal            NUMERIC(12,2) NOT NULL DEFAULT 0,      -- lo recalcula el trigger
    descuento           NUMERIC(12,2) NOT NULL DEFAULT 0 CHECK (descuento >= 0),
    costo_envio         NUMERIC(12,2) NOT NULL DEFAULT 0 CHECK (costo_envio >= 0),
    tasa_iva            NUMERIC(5,4)  NOT NULL DEFAULT 0.16 CHECK (tasa_iva >= 0),
    iva                 NUMERIC(12,2) NOT NULL DEFAULT 0,      -- lo calcula la app
    total               NUMERIC(12,2) NOT NULL DEFAULT 0,      -- lo calcula la app
    anticipo            NUMERIC(12,2) NOT NULL DEFAULT 0 CHECK (anticipo >= 0),
    saldo               NUMERIC(12,2) GENERATED ALWAYS AS (total - anticipo) STORED,

    id_cliente          INT NOT NULL REFERENCES cliente(id_cliente),
    id_vendedor         INT NOT NULL REFERENCES empleados(id_empleado),
    id_medio_contacto   INT NOT NULL REFERENCES medio_contacto(id_medio_contacto),
    id_sucursal_salida  INT NOT NULL REFERENCES sucursales(id_sucursal),
    id_sucursal_entrega INT REFERENCES sucursales(id_sucursal),   -- solo si tipo = 'Sucursal'
    id_direccion        INT REFERENCES direcciones(id_direccion),  -- solo si Domicilio / Envio
    id_metodo           INT NOT NULL REFERENCES metodo_pago(id_metodo),
    id_estatus_pago     INT NOT NULL REFERENCES estatus_pago(id_estatus_pago),

    CHECK (fecha_entrega >= fecha),
    CHECK (
        (tipo_entrega = 'Sucursal'  AND id_sucursal_entrega IS NOT NULL AND id_direccion IS NULL)
     OR (tipo_entrega <> 'Sucursal' AND id_direccion IS NOT NULL AND id_sucursal_entrega IS NULL)
    )
);

CREATE TABLE formato_entrega_detalle (
    id_detalle      SERIAL PRIMARY KEY,
    id_entrega      INT NOT NULL REFERENCES formato_entrega(id_entrega) ON DELETE CASCADE,
    id_producto     INT REFERENCES productos(id_producto) ON DELETE SET NULL,  -- NULL si se escribió libre o se eliminó del catálogo
    descripcion     VARCHAR(150) NOT NULL,
    cantidad        INT NOT NULL CHECK (cantidad > 0),
    precio_unitario NUMERIC(10,2) NOT NULL CHECK (precio_unitario >= 0),
    importe         NUMERIC(12,2) GENERATED ALWAYS AS (cantidad * precio_unitario) STORED
);

-- ---------------------------------------------------------------------
-- ARCHIVOS (comprobantes de una orden o de una entrega; en la BD porque
-- el disco de Render es efímero)
-- ---------------------------------------------------------------------
CREATE TABLE archivos (
    id_archivo      SERIAL PRIMARY KEY,
    nombre_original VARCHAR(255) NOT NULL,
    tipo_mime       VARCHAR(100) NOT NULL,
    tamano_bytes    BIGINT       NOT NULL CHECK (tamano_bytes > 0),
    hash_sha256     CHAR(64)     NOT NULL,
    contenido       BYTEA        NOT NULL,
    fecha_subida    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    id_orden        INT REFERENCES orden_servicio(id_orden)    ON DELETE CASCADE,
    id_entrega      INT REFERENCES formato_entrega(id_entrega) ON DELETE CASCADE,
    id_empleado     INT REFERENCES empleados(id_empleado),
    activo_archivo  BOOLEAN NOT NULL DEFAULT TRUE,
    CHECK ((id_orden IS NOT NULL) <> (id_entrega IS NOT NULL))   -- pertenece a una orden o a una entrega, no a ambas
);

-- Historial de cambios de los folios (spec 16): quién cambió qué y cuándo.
-- Sin ON DELETE CASCADE: las bajas son lógicas y el historial no se borra.
CREATE TABLE historial_folio (
    id_historial SERIAL PRIMARY KEY,
    id_orden     INT REFERENCES orden_servicio(id_orden),
    id_entrega   INT REFERENCES formato_entrega(id_entrega),
    id_usuario   INT         NOT NULL REFERENCES usuarios(id_usuario),
    fecha        TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    accion       VARCHAR(20) NOT NULL CHECK (accion IN ('Creación', 'Edición', 'Técnicos', 'Cliente', 'Dirección')),
    cambios      JSONB       NOT NULL DEFAULT '[]',   -- [{"campo": "...", "antes": "...", "despues": "..."}]
    CHECK ((id_orden IS NOT NULL) <> (id_entrega IS NOT NULL))
);

-- ---------------------------------------------------------------------
-- ÍNDICES
-- ---------------------------------------------------------------------
CREATE INDEX idx_direcciones_cliente  ON direcciones(id_cliente);
CREATE INDEX idx_os_cliente           ON orden_servicio(id_cliente);
CREATE INDEX idx_os_fecha_instalacion ON orden_servicio(fecha_instalacion);
CREATE INDEX idx_fe_cliente           ON formato_entrega(id_cliente);
CREATE INDEX idx_fe_fecha_entrega     ON formato_entrega(fecha_entrega);
CREATE INDEX idx_historial_orden      ON historial_folio(id_orden);
CREATE INDEX idx_historial_entrega    ON historial_folio(id_entrega);

-- ---------------------------------------------------------------------
-- TRIGGERS
-- ---------------------------------------------------------------------

-- 1. La dirección debe pertenecer al cliente (sirve para ambas tablas)
CREATE OR REPLACE FUNCTION validar_direccion_cliente()
RETURNS TRIGGER AS $$
DECLARE
    v_dueno INT;
BEGIN
    IF NEW.id_direccion IS NULL THEN
        RETURN NEW;              -- entrega en sucursal: no hay dirección
    END IF;

    SELECT id_cliente INTO v_dueno
    FROM direcciones WHERE id_direccion = NEW.id_direccion;

    IF v_dueno IS DISTINCT FROM NEW.id_cliente THEN
        RAISE EXCEPTION 'La dirección % no pertenece al cliente %', NEW.id_direccion, NEW.id_cliente;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER tg_validar_direccion_servicio
BEFORE INSERT OR UPDATE ON orden_servicio
FOR EACH ROW EXECUTE FUNCTION validar_direccion_cliente();

CREATE TRIGGER tg_validar_direccion_entrega
BEFORE INSERT OR UPDATE ON formato_entrega
FOR EACH ROW EXECUTE FUNCTION validar_direccion_cliente();

-- 2. Recalcular subtotal / IVA / total de la orden de servicio
CREATE OR REPLACE FUNCTION recalcular_orden_servicio()
RETURNS TRIGGER AS $$
DECLARE
    v_id   INT;
    v_serv NUMERIC(12,2);
    v_mat  NUMERIC(12,2);
    v_sop  NUMERIC(12,2);
BEGIN
    IF TG_OP = 'DELETE' THEN v_id := OLD.id_orden; ELSE v_id := NEW.id_orden; END IF;

    SELECT COALESCE(SUM(total),0) INTO v_serv FROM orden_servicio_pantalla WHERE id_orden = v_id;
    SELECT COALESCE(SUM(total),0) INTO v_mat  FROM orden_servicio_material WHERE id_orden = v_id;
    SELECT COALESCE(SUM(total),0) INTO v_sop  FROM orden_servicio_soporte  WHERE id_orden = v_id;

    UPDATE orden_servicio
    SET subtotal = v_serv + v_mat + v_sop,
        iva      = ROUND(v_serv * iva_servicio_tasa, 2) + ROUND(v_mat * iva_material_tasa, 2),
        total    = v_serv + v_mat + v_sop
                   + ROUND(v_serv * iva_servicio_tasa, 2) + ROUND(v_mat * iva_material_tasa, 2)
    WHERE id_orden = v_id;

    RETURN NULL;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER tg_total_pantallas AFTER INSERT OR UPDATE OR DELETE ON orden_servicio_pantalla
FOR EACH ROW EXECUTE FUNCTION recalcular_orden_servicio();
CREATE TRIGGER tg_total_materiales AFTER INSERT OR UPDATE OR DELETE ON orden_servicio_material
FOR EACH ROW EXECUTE FUNCTION recalcular_orden_servicio();
CREATE TRIGGER tg_total_soportes AFTER INSERT OR UPDATE OR DELETE ON orden_servicio_soporte
FOR EACH ROW EXECUTE FUNCTION recalcular_orden_servicio();
-- Si cambia la tasa de IVA en la cabecera, se recalcula también
CREATE TRIGGER tg_total_cambio_iva AFTER UPDATE OF iva_servicio_tasa, iva_material_tasa ON orden_servicio
FOR EACH ROW EXECUTE FUNCTION recalcular_orden_servicio();

-- 3. Recalcular subtotal del formato de entrega
CREATE OR REPLACE FUNCTION recalcular_subtotal_entrega()
RETURNS TRIGGER AS $$
DECLARE
    v_id INT;
BEGIN
    IF TG_OP = 'DELETE' THEN v_id := OLD.id_entrega; ELSE v_id := NEW.id_entrega; END IF;

    UPDATE formato_entrega
    SET subtotal = COALESCE((SELECT SUM(importe) FROM formato_entrega_detalle WHERE id_entrega = v_id), 0)
    WHERE id_entrega = v_id;

    RETURN NULL;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER tg_subtotal_entrega AFTER INSERT OR UPDATE OR DELETE ON formato_entrega_detalle
FOR EACH ROW EXECUTE FUNCTION recalcular_subtotal_entrega();

-- 4. Folio según la sucursal del empleado (TX-0001 Texcoco, PL-0001 Plutarco)
CREATE OR REPLACE FUNCTION siguiente_folio(p_id_empleado INT)
RETURNS VARCHAR AS $$
DECLARE
    v_prefijo CHAR(2);
    v_numero  INT;
BEGIN
    UPDATE sucursales s
    SET folio_ultimo = s.folio_ultimo + 1
    FROM empleados e
    WHERE e.id_empleado = p_id_empleado
      AND e.id_sucursal = s.id_sucursal
    RETURNING s.prefijo_folio, s.folio_ultimo INTO v_prefijo, v_numero;

    IF v_prefijo IS NULL THEN
        RAISE EXCEPTION 'El empleado % no tiene sucursal asignada; no se puede generar el folio', p_id_empleado;
    END IF;

    RETURN v_prefijo || '-' || LPAD(v_numero::text, 4, '0');
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE FUNCTION asignar_folio_servicio()
RETURNS TRIGGER AS $$
BEGIN
    IF NEW.folio IS NULL THEN
        NEW.folio := siguiente_folio(NEW.id_empleado);          -- empleado responsable
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE FUNCTION asignar_folio_entrega()
RETURNS TRIGGER AS $$
BEGIN
    IF NEW.folio IS NULL THEN
        NEW.folio := siguiente_folio(NEW.id_vendedor);          -- quien realizó la venta
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER tg_folio_servicio BEFORE INSERT ON orden_servicio
FOR EACH ROW EXECUTE FUNCTION asignar_folio_servicio();
CREATE TRIGGER tg_folio_entrega BEFORE INSERT ON formato_entrega
FOR EACH ROW EXECUTE FUNCTION asignar_folio_entrega();
-- ---------------------------------------------------------------------
-- DATOS INICIALES
-- ---------------------------------------------------------------------
INSERT INTO sucursales (nombre, prefijo_folio) VALUES
    ('Sucursal Texcoco',  'TX'),
    ('Sucursal Plutarco', 'PL');   
INSERT INTO estatus_pago (nombre) VALUES ('Pagado'), ('Anticipo'), ('Sin pagar');
INSERT INTO disponibilidad_soporte (nombre) VALUES ('Llevar y cobrar soporte'), ('Llevar soporte'), ('Cliente cuenta con soporte');
INSERT INTO metodo_pago (tipo) VALUES ('Efectivo'), ('Transferencia'), ('Tarjeta Debito'), ('Tarjeta de Credito');
INSERT INTO medio_contacto (nombre) VALUES ('Mostrador'), ('WhatsApp'), ('Teléfono'), ('Facebook');
INSERT INTO roles (nombre_rol) VALUES ('Administrador'), ('Técnico'), ('Vendedor');
INSERT INTO categoria_producto (nombre) VALUES ('Soportes Fijos'), ('Soportes Movibles'), ('Soportes de Techo'),('Soportes WorkStation'),('Paquete soporte'),('Instalacion');
INSERT INTO productos (nombre, precio, id_categoria) VALUES
    ('NB-X200', 199.99, 2),
	('NB-X400', 249.99, 2),
	('NB-P4', 499.99, 2),
	('NB-P5', 699.99, 2),
	('NB-P6', 999.99, 2),
	('NB-P65', 1599.99, 2),
    ('MK-1442', 99.99, 1),
	('MK-RO57', 149.99, 1),
    ('MK-C45', 199.99, 1),
	('NB-C2T', 349.99, 1),
    ('NB-C3T', 399.99, 1),
	('STH-3780INC', 649.99, 1),
    ('MK-3260T', 599.99, 3),
	('NB-560-15T', 1099.99, 3),
	('MK-4085T', 5499.99, 3),
    ('INST. LED 42" a 55"', 600.00, 6),
	('INST. LED 60" a 75"', 1000.00, 6)
	;

-- Contraseñas: hashes BCrypt (costo 10) de prueba; las vigentes no se documentan en el repositorio (docs/ACCESOS.md).
INSERT INTO usuarios (nombre_usuario, password_hash, id_rol) VALUES
    -- Sucursal Texcoco
    ('jperezp',     '$2b$10$3QeawXBktXWd7rh4u.6/ke5BVz4DgqqA2ImOxS8tHxfHN9/AaLj2O', 2),
    ('amartinezh',  '$2b$10$T3h.qRkpezT/Y477Q3FknePa6xogsomxdLW2RRT0S0cUbnk9YRcOC', 3),
    ('rhernandezg', '$2b$10$NsEZzMmtnrtBdKFrS1r3ku037rY5Dx8T0CKBL9I0FoZXwrpq6C2R2', 1),

    -- Sucursal Plutarco
    ('mlopezg',     '$2b$10$111eVNEiywYtxtROyzXmYO1fAl42ivDUVUI..ny2i6Q2MzZYBc85a', 3),
    ('lramirezs',   '$2b$10$mII3.IqYBpAEzCpv5kvW7.9.83hXyHrG7YPbt4yrnzgTFnclIB2HC', 2),
    ('sfloresm',    '$2b$10$J3K5sdJ/edK8vJ2.L8mfTOSNEiR/nsCOp.J5iH5yhgOncJN2e8FZi', 2);

-- Correos de prueba con @example.com: cambiarlos por uno real antes de probar el envío (spec 03)
INSERT INTO empleados (nombre, activo_empleado, correo, id_sucursal, id_usuario) VALUES
    -- Sucursal Texcoco (id_sucursal = 1)
    ('Juan Pérez',        TRUE, 'juan.perez@example.com',        1, 1),
    ('Ana Martínez',      TRUE, 'ana.martinez@example.com',      1, 2),
    ('Roberto Hernández', TRUE, 'roberto.hernandez@example.com', 1, 3),

    -- Sucursal Plutarco (id_sucursal = 2)
    ('María López',       TRUE, 'maria.lopez@example.com',       2, 4),
    ('Luis Ramírez',      TRUE, 'luis.ramirez@example.com',      2, 5),
    ('Sofía Flores',      TRUE, 'sofia.flores@example.com',      2, 6);

-- ---------------------------------------------------------------------
-- DATOS DE PRUEBA: clientes y direcciones
-- ---------------------------------------------------------------------
INSERT INTO cliente (nombre, empresa, telefono, correo) VALUES
    ('Carlos Ramírez Soto',    NULL,                     '5512345678', 'carlos.ramirez@example.com'),   -- id 1
    ('Laura Gómez Pineda',     'Restaurante La Palma',   '5587654321', 'laura.gomez@example.com'),      -- id 2
    ('Miguel Ángel Torres Díaz', NULL,                   '5555123456', 'miguel.torres@example.com');    -- id 3

INSERT INTO direcciones (direccion, colonia, ciudad, cp, referencias, id_cliente) VALUES
    ('Av. Hidalgo 120',            'Centro',          'Texcoco',          '56100', 'Casa azul, portón negro',        1),  -- id 1
    ('Calle Nezahualcóyotl 45',    'La Conchita',     'Texcoco',          '56130', 'Oficina, segundo piso',          1),  -- id 2
    ('Av. Plutarco Elías Calles 880', 'Granjas México', 'Iztacalco',      '08400', 'Frente al parque',               2),  -- id 3
    ('Calle Morelos 33',           'San Mateo',       'Texcoco',          '56170', NULL,                             3);  -- id 4

-- ---------------------------------------------------------------------
-- DATOS DE PRUEBA: órdenes de servicio
-- Sin folio: lo asigna el trigger según la sucursal del empleado responsable
-- (el orden de inserción fija TX-0001, PL-0001, TX-0002). Los hijos localizan
-- a su orden por folio, así no se fijan ids y los SERIAL quedan sincronizados.
-- ---------------------------------------------------------------------
INSERT INTO orden_servicio (fecha_creacion, fecha_instalacion, hora_instalacion, observaciones,
        iva_servicio_tasa, iva_material_tasa,
        id_cliente, id_direccion, id_medio_contacto, id_empleado, id_estatus_pago, id_metodo, id_disponibilidad)
VALUES ('2026-12-01', '2026-12-08', '10:00', 'Instalar en sala; llamar 30 min antes',
        0.16, 0.16, 1, 1, 2, 2, 1, 2, 1);                       -- TX-0001: Carlos, Ana, WhatsApp, Pagado

INSERT INTO orden_servicio (fecha_creacion, fecha_instalacion, hora_instalacion, observaciones,
        iva_servicio_tasa, iva_material_tasa,
        id_cliente, id_direccion, id_medio_contacto, id_empleado, id_estatus_pago, id_metodo, id_disponibilidad)
VALUES ('2026-12-01', '2026-12-10', '16:00', 'Restaurante: instalar antes de abrir',
        0, 0, 2, 3, 3, 4, 2, 1, 2);                             -- PL-0001: Laura, María, Teléfono, Anticipo

INSERT INTO orden_servicio (fecha_creacion, fecha_instalacion, hora_instalacion, observaciones,
        iva_servicio_tasa, iva_material_tasa,
        id_cliente, id_direccion, id_medio_contacto, id_empleado, id_estatus_pago, id_metodo, id_disponibilidad)
VALUES ('2026-12-02', '2026-12-12', '12:30', NULL,
        0, 0.16, 3, 4, 1, 3, 3, 3, 3);                          -- TX-0002: Miguel, Roberto, Mostrador, Sin pagar

INSERT INTO orden_servicio_pantalla (id_orden, tamano_pantallas, muro_firme, plafon_falso, techo, desmontaje)
SELECT o.id_orden, v.tam, v.muro, v.plafon, v.techo, v.desm
FROM (VALUES
    ('TX-0001', '49-55', 600.00,    0.00,    0.00,   0.00),
    ('TX-0001', '65-75', 0.00,   1000.00,    0.00, 300.00),
    ('PL-0001', '85+',   0.00,      0.00, 1500.00,   0.00),
    ('PL-0001', '32-43', 500.00,    0.00,    0.00,   0.00),
    ('TX-0002', '65-75', 1000.00,   0.00,    0.00, 200.00)
) AS v(folio, tam, muro, plafon, techo, desm)
JOIN orden_servicio o ON o.folio = v.folio;

-- id_producto sale del catálogo si el nombre coincide; NULL si es descripción libre
INSERT INTO orden_servicio_material (id_orden, id_producto, descripcion, cantidad, precio_unitario)
SELECT o.id_orden, p.id_producto, v.descr, v.cant, v.precio
FROM (VALUES
    ('TX-0001', 'MK-RO57',  'Soporte auxiliar MK-RO57',  1, 149.99),
    ('TX-0001', NULL,       'Cable HDMI 3 m',            2, 120.00),
    ('PL-0001', NULL,       'Cable HDMI 5 m',            2, 150.00),
    ('TX-0002', NULL,       'Canaleta de 2 m',           3,  85.50)
) AS v(folio, prod, descr, cant, precio)
JOIN orden_servicio o ON o.folio = v.folio
LEFT JOIN productos p ON p.nombre = v.prod;

INSERT INTO orden_servicio_soporte (id_orden, descripcion, cantidad, precio_unitario)
SELECT o.id_orden, v.descr, v.cant, v.precio
FROM (VALUES
    ('TX-0001', 'Fijo',       1,  99.99),
    ('TX-0001', 'Inclinable', 1, 199.99),
    ('PL-0001', 'Techo',      2, 599.99),
    ('PL-0001', 'Pedestal',   1, 999.99),
    ('TX-0002', 'Articulado', 1, 349.99)
) AS v(folio, descr, cant, precio)
JOIN orden_servicio o ON o.folio = v.folio;

-- Técnicos (empleados 1, 5 y 6 tienen rol Técnico); PL-0001 lleva dos
INSERT INTO asignar_tecnico (id_orden, id_empleado)
SELECT o.id_orden, v.id_empleado
FROM (VALUES
    ('TX-0001', 1),
    ('PL-0001', 5),
    ('PL-0001', 6),
    ('TX-0002', 1)
) AS v(folio, id_empleado)
JOIN orden_servicio o ON o.folio = v.folio;

-- El anticipo depende del total que dejaron los triggers: Pagado = total, Anticipo = mitad, Sin pagar = 0
UPDATE orden_servicio
SET anticipo = CASE id_estatus_pago
                   WHEN 1 THEN total
                   WHEN 2 THEN ROUND(total / 2, 2)
                   ELSE 0
               END;

-- ---------------------------------------------------------------------
-- DATOS DE PRUEBA: formatos de entrega (uno por tipo)
-- Folios esperados: TX-0003 (Domicilio), PL-0002 (Envio), TX-0004 (Sucursal)
-- ---------------------------------------------------------------------
INSERT INTO formato_entrega (fecha, tipo_entrega, fecha_entrega, observaciones, descuento, costo_envio, tasa_iva,
        id_cliente, id_vendedor, id_medio_contacto, id_sucursal_salida, id_sucursal_entrega, id_direccion, id_metodo, id_estatus_pago)
VALUES ('2026-12-01', 'Domicilio', '2026-12-03', 'Entregar por la tarde',
        0, 150.00, 0.16, 1, 2, 2, 1, NULL, 1, 2, 1);             -- TX-0003: Carlos, Ana, Pagado

INSERT INTO formato_entrega (fecha, tipo_entrega, fecha_entrega, observaciones, descuento, costo_envio, tasa_iva,
        id_cliente, id_vendedor, id_medio_contacto, id_sucursal_salida, id_sucursal_entrega, id_direccion, id_metodo, id_estatus_pago)
VALUES ('2026-12-02', 'Envio', '2026-12-05', 'Envío por paquetería',
        100.00, 250.00, 0.16, 2, 4, 3, 2, NULL, 3, 3, 2);        -- PL-0002: Laura, María, Anticipo

INSERT INTO formato_entrega (fecha, tipo_entrega, fecha_entrega, observaciones, descuento, costo_envio, tasa_iva,
        id_cliente, id_vendedor, id_medio_contacto, id_sucursal_salida, id_sucursal_entrega, id_direccion, id_metodo, id_estatus_pago)
VALUES ('2026-12-03', 'Sucursal', '2026-12-09', 'Recoge en Plutarco',
        0, 0, 0.16, 3, 2, 1, 1, 2, NULL, 1, 3);                 -- TX-0004: Miguel, Ana, Sin pagar

-- Descripción y precio salen del catálogo de productos
INSERT INTO formato_entrega_detalle (id_entrega, id_producto, descripcion, cantidad, precio_unitario)
SELECT f.id_entrega, p.id_producto, p.nombre, v.cant, p.precio
FROM (VALUES
    ('TX-0003', 'NB-X200',  1),
    ('TX-0003', 'MK-1442',  2),
    ('PL-0002', 'NB-P4',    2),
    ('PL-0002', 'NB-C2T',   1),
    ('TX-0004', 'MK-3260T', 1)
) AS v(folio, producto, cant)
JOIN formato_entrega f ON f.folio = v.folio
JOIN productos p       ON p.nombre = v.producto;

-- El subtotal ya lo dejó el trigger; iva y total los calcula la app, aquí con la misma fórmula (RN-IVA-entrega)
UPDATE formato_entrega
SET iva = ROUND((subtotal - descuento + costo_envio) * tasa_iva, 2);

UPDATE formato_entrega
SET total = subtotal - descuento + costo_envio + iva;

-- Anticipo según estatus: Pagado = total, Anticipo = mitad, Sin pagar = 0
UPDATE formato_entrega
SET anticipo = CASE id_estatus_pago
                   WHEN 1 THEN total
                   WHEN 2 THEN ROUND(total / 2, 2)
                   ELSE 0
               END;

-- ---------------------------------------------------------------------
-- ROL DE SOLO LECTURA PARA EL PROFESOR
-- La contraseña llega por la variable de psql profesor_pwd (nunca va en el repo).
-- Va al final porque al recrear las tablas se pierden los permisos anteriores.
-- ---------------------------------------------------------------------
SELECT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'profesor') AS existe_profesor \gset
\if :existe_profesor
    ALTER ROLE profesor LOGIN PASSWORD :'profesor_pwd';
\else
    CREATE ROLE profesor LOGIN PASSWORD :'profesor_pwd';
\endif

SELECT current_database() AS bd_actual \gset
GRANT CONNECT ON DATABASE :"bd_actual" TO profesor;
GRANT USAGE   ON SCHEMA public TO profesor;
GRANT SELECT  ON ALL TABLES IN SCHEMA public TO profesor;
