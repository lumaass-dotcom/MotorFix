-- MotorFix - Script de base de datos (MySQL 8). Ejecutar COMPLETO en MySQL Workbench.
-- Modelo normalizado hasta 3FN (ver docs/MER_normalizado.md)
CREATE DATABASE IF NOT EXISTS motorfix CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE motorfix;

DROP TABLE IF EXISTS vehiculo_repuesto;
DROP TABLE IF EXISTS vehiculo_reparacion;
DROP TABLE IF EXISTS vehiculo;
DROP TABLE IF EXISTS repuesto_modelo;
DROP TABLE IF EXISTS repuesto;

CREATE TABLE repuesto (
    codigo            VARCHAR(20)   NOT NULL,
    nombre            VARCHAR(100)  NOT NULL,
    stock             INT           NOT NULL,
    disponible_tienda BOOLEAN       NOT NULL,
    precio            DECIMAL(12,2) NOT NULL,
    CONSTRAINT pk_repuesto PRIMARY KEY (codigo),
    CONSTRAINT ck_repuesto_stock  CHECK (stock >= 0),
    CONSTRAINT ck_repuesto_precio CHECK (precio > 0)
);

-- Atributo multivaluado "modelosCompatibles" -> tabla propia (1FN)
CREATE TABLE repuesto_modelo (
    codigo_repuesto VARCHAR(20) NOT NULL,
    modelo          VARCHAR(50) NOT NULL,
    CONSTRAINT pk_repuesto_modelo PRIMARY KEY (codigo_repuesto, modelo),
    CONSTRAINT fk_rm_repuesto FOREIGN KEY (codigo_repuesto) REFERENCES repuesto (codigo) ON DELETE CASCADE
);

-- Superclase abstracta VehiculoEnServicio (atributos comunes)
CREATE TABLE vehiculo (
    patente            VARCHAR(10)   NOT NULL,
    marca              VARCHAR(50)   NOT NULL,
    modelo             VARCHAR(50)   NOT NULL,
    dueno_nombre       VARCHAR(100)  NOT NULL,
    problema_reportado VARCHAR(255)  NOT NULL,
    costo_estimado     DECIMAL(12,2) NOT NULL,
    fecha_limite       DATE          NOT NULL,
    CONSTRAINT pk_vehiculo PRIMARY KEY (patente),
    CONSTRAINT ck_vehiculo_costo CHECK (costo_estimado > 0)
);

-- Subclase VehiculoReparacion (PK = FK hacia vehiculo)
CREATE TABLE vehiculo_reparacion (
    patente         VARCHAR(10) NOT NULL,
    tipo_servicio   VARCHAR(60) NOT NULL,
    horas_mano_obra INT         NOT NULL,
    CONSTRAINT pk_veh_reparacion PRIMARY KEY (patente),
    CONSTRAINT fk_vr_vehiculo FOREIGN KEY (patente) REFERENCES vehiculo (patente) ON DELETE CASCADE,
    CONSTRAINT ck_vr_horas CHECK (horas_mano_obra >= 0)
);

-- Subclase VehiculoConRepuestos: referencia (asociacion) al repuesto, sin duplicar sus datos
CREATE TABLE vehiculo_repuesto (
    patente         VARCHAR(10) NOT NULL,
    codigo_repuesto VARCHAR(20) NOT NULL,
    CONSTRAINT pk_veh_repuesto PRIMARY KEY (patente),
    CONSTRAINT fk_vp_vehiculo FOREIGN KEY (patente) REFERENCES vehiculo (patente) ON DELETE CASCADE,
    CONSTRAINT fk_vp_repuesto FOREIGN KEY (codigo_repuesto) REFERENCES repuesto (codigo)
);

-- ---------- Datos de ejemplo ----------
INSERT INTO repuesto (codigo, nombre, stock, disponible_tienda, precio) VALUES
('FIL-001', 'Filtro de aceite',              25, TRUE,   8990),
('FRE-014', 'Pastillas de freno delanteras',  0, FALSE, 32990),
('BAT-120', 'Bateria 12V 60Ah',               6, TRUE,  74990),
('BUJ-009', 'Juego de bujias',               12, TRUE,  21990);

INSERT INTO repuesto_modelo (codigo_repuesto, modelo) VALUES
('FIL-001','Corolla'), ('FIL-001','Yaris'), ('FIL-001','Hilux'),
('FRE-014','Sentra'),  ('FRE-014','Versa'), ('FRE-014','Corolla'),
('BAT-120','Hilux'),   ('BAT-120','Ranger'),('BAT-120','D-Max'),
('BUJ-009','Accent'),  ('BUJ-009','Rio'),   ('BUJ-009','Cerato');

INSERT INTO vehiculo VALUES
('ABCD12','Toyota', 'Corolla','Juan Perez', 'Ruido en suspension delantera', 85000,'2027-01-15'),
('WXYZ34','Nissan', 'Sentra', 'Maria Soto', 'Check engine encendido',        60000,'2027-01-20'),
('KLMN56','Toyota', 'Hilux',  'Pedro Rojas','Bateria descargada',            10000,'2027-01-10'),
('QRST78','Hyundai','Accent', 'Ana Diaz',   'Cambio de bujias',               8000,'2027-01-12');

INSERT INTO vehiculo_reparacion VALUES
('ABCD12','Suspension',3),
('WXYZ34','Diagnostico electronico',2);

INSERT INTO vehiculo_repuesto VALUES
('KLMN56','BAT-120'),
('QRST78','BUJ-009');
