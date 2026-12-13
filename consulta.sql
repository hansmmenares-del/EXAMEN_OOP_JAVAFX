
-- =========================================================
-- BASE DE DATOS: LABORATORIO DENTAL
-- Compatible con el proyecto Java cl.laboratoriodental
-- MariaDB
-- =========================================================

DROP DATABASE IF EXISTS laboratorio_dental;

CREATE DATABASE laboratorio_dental
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE laboratorio_dental;


-- =========================================================
-- 1. CLINICA
-- =========================================================

CREATE TABLE clinica (
    id INT PRIMARY KEY,
    razon_social VARCHAR(150) NOT NULL,
    direccion VARCHAR(200) NOT NULL,
    comuna VARCHAR(100) NOT NULL,
    telefono VARCHAR(30)
);


-- =========================================================
-- 2. DENTISTA
-- =========================================================

CREATE TABLE dentista (
    id INT PRIMARY KEY,
    clinica_id INT NOT NULL,
    nombre_completo VARCHAR(150) NOT NULL,
    telefono VARCHAR(30),

    CONSTRAINT uq_dentista_clinica
        UNIQUE (id, clinica_id),

    CONSTRAINT fk_dentista_clinica
        FOREIGN KEY (clinica_id)
        REFERENCES clinica(id)
);


-- =========================================================
-- 3. PACIENTE
-- =========================================================

CREATE TABLE paciente (
    id INT PRIMARY KEY,
    identificador_clinica VARCHAR(50) NOT NULL,
    nombre_completo VARCHAR(150) NOT NULL,

    CONSTRAINT uq_paciente_identificador
        UNIQUE (identificador_clinica)
);


-- =========================================================
-- 4. TRABAJADOR
-- =========================================================

CREATE TABLE trabajador (
    id INT PRIMARY KEY,
    nombre_completo VARCHAR(150) NOT NULL,
    funcion VARCHAR(30) NOT NULL,

    CONSTRAINT chk_trabajador_funcion
        CHECK (
            funcion IN (
                'TECNICO',
                'SECRETARIA',
                'ADMINISTRACION',
                'TRANSPORTE',
                'OTRO'
            )
        )
);


-- =========================================================
-- 5. TRABAJO DENTAL
-- =========================================================

CREATE TABLE trabajo_dental (
    id INT AUTO_INCREMENT PRIMARY KEY,

    codigo VARCHAR(10) NOT NULL UNIQUE,

    paciente_id INT NOT NULL,
    clinica_id INT NOT NULL,
    dentista_id INT NOT NULL,

    descripcion VARCHAR(255) NOT NULL,
    indicaciones_especiales VARCHAR(255),

    fecha_retiro DATETIME NOT NULL,

    responsable_retiro_tipo VARCHAR(20) NOT NULL,
    responsable_retiro_trabajador_id INT,
    responsable_retiro_nombre VARCHAR(150),
    responsable_retiro_telefono VARCHAR(30),

    tipo VARCHAR(20) NOT NULL,
    estado VARCHAR(30) NOT NULL DEFAULT 'RETIRADO',

    CONSTRAINT chk_codigo_trabajo
        CHECK (codigo REGEXP '^LAB-[0-9]{6}$'),

    CONSTRAINT chk_trabajo_tipo
        CHECK (tipo IN ('FIJA', 'REMOVIBLE')),

    CONSTRAINT chk_trabajo_estado
        CHECK (
            estado IN (
                'RETIRADO',
                'RECIBIDO',
                'REGISTRADO',
                'EN_PROCESO',
                'TERMINADO',
                'EN_SECRETARIA',
                'EN_DESPACHO',
                'ENTREGADO'
            )
        ),

    CONSTRAINT chk_responsable_tipo
        CHECK (
            responsable_retiro_tipo IN ('TRABAJADOR', 'EXTERNO')
        ),

    CONSTRAINT chk_responsable_datos
        CHECK (
            (
                responsable_retiro_tipo = 'TRABAJADOR'
                AND responsable_retiro_trabajador_id IS NOT NULL
                AND responsable_retiro_nombre IS NULL
            )
            OR
            (
                responsable_retiro_tipo = 'EXTERNO'
                AND responsable_retiro_trabajador_id IS NULL
                AND responsable_retiro_nombre IS NOT NULL
            )
        ),

    CONSTRAINT fk_trabajo_paciente
        FOREIGN KEY (paciente_id)
        REFERENCES paciente(id),

    CONSTRAINT fk_trabajo_clinica
        FOREIGN KEY (clinica_id)
        REFERENCES clinica(id),

    CONSTRAINT fk_trabajo_dentista_clinica
        FOREIGN KEY (dentista_id, clinica_id)
        REFERENCES dentista(id, clinica_id),

    CONSTRAINT fk_trabajo_trabajador
        FOREIGN KEY (responsable_retiro_trabajador_id)
        REFERENCES trabajador(id)
);


-- =========================================================
-- 6. PROTESIS FIJA
-- =========================================================

CREATE TABLE protesis_fija (
    trabajo_id INT PRIMARY KEY,

    material VARCHAR(30) NOT NULL,
    cantidad_unidades INT NOT NULL,
    valor_unitario DECIMAL(12,2) NOT NULL,

    CONSTRAINT chk_material
        CHECK (
            material IN (
                'ZIRCONIA',
                'DISILICATO_DE_LITIO',
                'METAL_PORCELANA'
            )
        ),

    CONSTRAINT chk_fija_cantidad
        CHECK (cantidad_unidades BETWEEN 1 AND 14),

    CONSTRAINT chk_fija_valor
        CHECK (valor_unitario >= 0),

    CONSTRAINT fk_fija_trabajo
        FOREIGN KEY (trabajo_id)
        REFERENCES trabajo_dental(id)
        ON DELETE CASCADE
);


-- =========================================================
-- 7. PROTESIS REMOVIBLE
-- =========================================================

CREATE TABLE protesis_removible (
    trabajo_id INT PRIMARY KEY,

    estructura VARCHAR(30) NOT NULL,
    cantidad_piezas INT NOT NULL,
    valor_unitario DECIMAL(12,2) NOT NULL,

    CONSTRAINT chk_estructura
        CHECK (estructura IN ('ACRILICA', 'METALICA')),

    CONSTRAINT chk_removible_cantidad
        CHECK (cantidad_piezas BETWEEN 1 AND 14),

    CONSTRAINT chk_removible_valor
        CHECK (valor_unitario >= 0),

    CONSTRAINT fk_removible_trabajo
        FOREIGN KEY (trabajo_id)
        REFERENCES trabajo_dental(id)
        ON DELETE CASCADE
);

CREATE TABLE trabajo_tecnico (
    trabajo_id INT NOT NULL,
    trabajador_id INT NOT NULL,

    PRIMARY KEY (trabajo_id, trabajador_id),

    CONSTRAINT fk_trabajo_tecnico_trabajo
        FOREIGN KEY (trabajo_id)
        REFERENCES trabajo_dental(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_trabajo_tecnico_trabajador
        FOREIGN KEY (trabajador_id)
        REFERENCES trabajador(id)
);

-- =========================================================
-- DATOS DE PRUEBA
-- =========================================================


-- ---------------------------------------------------------
-- CLINICAS
-- ---------------------------------------------------------

INSERT INTO clinica
    (id, razon_social, direccion, comuna, telefono)
VALUES
    (1, 'Clinica Dental Central',
        'Av. Providencia 1234', 'Providencia', '+56 2 2345 6789'),

    (2, 'Clinica Odontologica Norte',
        'Av. Independencia 890', 'Independencia', '+56 2 2987 6543');


-- ---------------------------------------------------------
-- DENTISTAS
-- ---------------------------------------------------------

INSERT INTO dentista
    (id, clinica_id, nombre_completo, telefono)
VALUES
    (1, 1, 'Dra. Camila Soto', '+56 9 8111 2222'),
    (2, 2, 'Dr. Rodrigo Muñoz', '+56 9 8333 4444');


-- ---------------------------------------------------------
-- PACIENTES
-- ---------------------------------------------------------

INSERT INTO paciente
    (id, identificador_clinica, nombre_completo)
VALUES
    (1, 'PAC-101', 'María González Pérez'),
    (2, 'PAC-102', 'Carlos Ramírez Díaz'),
    (3, 'PAC-103', 'Valentina Fernández Soto'),
    (4, 'PAC-104', 'Javier Morales Rojas'),
    (5, 'PAC-105', 'Daniela Castillo Pérez'),
    (6, 'PAC-106', 'Andrés Herrera Silva');


-- ---------------------------------------------------------
-- TRABAJADORES
-- ---------------------------------------------------------

INSERT INTO trabajador
    (id, nombre_completo, funcion)
VALUES
    (1, 'Juan Pérez', 'TRANSPORTE'),
    (2, 'Ana Torres', 'TECNICO'),
    (3, 'Laura Silva', 'SECRETARIA');


-- ---------------------------------------------------------
-- TRABAJOS DENTALES
-- ---------------------------------------------------------

INSERT INTO trabajo_dental (
    codigo,
    paciente_id,
    clinica_id,
    dentista_id,
    descripcion,
    indicaciones_especiales,
    fecha_retiro,
    responsable_retiro_tipo,
    responsable_retiro_trabajador_id,
    responsable_retiro_nombre,
    responsable_retiro_telefono,
    tipo,
    estado
)
VALUES
(
    'LAB-000001',
    1, 1, 1,
    'Corona dental posterior',
    'Verificar ajuste y oclusion',
    '2026-12-01 09:30:00',
    'TRABAJADOR', 1, NULL, NULL,
    'FIJA', 'RETIRADO'
),
(
    'LAB-000002',
    2, 2, 2,
    'Protesis removible parcial',
    'Revisar adaptacion',
    '2026-12-02 10:00:00',
    'EXTERNO', NULL, 'Servicio de transporte', '+56 9 8765 4321',
    'REMOVIBLE', 'RETIRADO'
),
(
    'LAB-000003',
    3, 1, 1,
    'Corona de zirconia',
    'Considerar tonalidad indicada',
    '2026-12-03 11:15:00',
    'TRABAJADOR', 1, NULL, NULL,
    'FIJA', 'RETIRADO'
),
(
    'LAB-000004',
    4, 2, 2,
    'Protesis removible completa',
    'Revisar estructura y estabilidad',
    '2026-12-04 12:00:00',
    'EXTERNO', NULL, 'Servicio de transporte', '+56 9 1234 5678',
    'REMOVIBLE', 'RETIRADO'
),
(
    'LAB-000005',
    5, 1, 1,
    'Corona metal porcelana',
    'Comprobar terminaciones',
    '2026-12-05 09:45:00',
    'TRABAJADOR', 1, NULL, NULL,
    'FIJA', 'RETIRADO'
),
(
    'LAB-000006',
    6, 2, 2,
    'Protesis removible parcial',
    'Verificar ajuste final',
    '2026-12-06 10:30:00',
    'EXTERNO', NULL, 'Servicio de transporte', '+56 9 9988 7766',
    'REMOVIBLE', 'RETIRADO'
);


-- ---------------------------------------------------------
-- DETALLES DE PROTESIS FIJA
-- ---------------------------------------------------------

INSERT INTO protesis_fija
    (trabajo_id, material, cantidad_unidades, valor_unitario)
VALUES
    (1, 'ZIRCONIA', 1, 85000),
    (3, 'DISILICATO_DE_LITIO', 1, 95000),
    (5, 'METAL_PORCELANA', 2, 65000);


-- ---------------------------------------------------------
-- DETALLES DE PROTESIS REMOVIBLE
-- ---------------------------------------------------------

INSERT INTO protesis_removible
    (trabajo_id, estructura, cantidad_piezas, valor_unitario)
VALUES
    (2, 'ACRILICA', 3, 25000),
    (4, 'METALICA', 1, 75000),
    (6, 'ACRILICA', 5, 20000);


-- =========================================================
-- CONSULTAS DE VERIFICACION
-- =========================================================

SELECT * FROM clinica;
SELECT * FROM dentista;
SELECT * FROM paciente;
SELECT * FROM trabajador;
SELECT * FROM trabajo_dental;
SELECT * FROM protesis_fija;
SELECT * FROM protesis_removible;


-- ---------------------------------------------------------
-- VISTA GENERAL DE LOS TRABAJOS
-- ---------------------------------------------------------

SELECT
    td.id,
    td.codigo,
    p.identificador_clinica,
    p.nombre_completo AS paciente,
    c.razon_social AS clinica,
    d.nombre_completo AS dentista,
    td.tipo,
    td.estado,
    td.fecha_retiro
FROM trabajo_dental td

INNER JOIN paciente p
    ON td.paciente_id = p.id

INNER JOIN clinica c
    ON td.clinica_id = c.id

INNER JOIN dentista d
    ON td.dentista_id = d.id

ORDER BY td.id DESC;
