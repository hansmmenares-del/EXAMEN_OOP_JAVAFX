CREATE DATABASE laboratorio_dental
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE laboratorio_dental;

CREATE TABLE IF NOT EXISTS clinica (
    id INT PRIMARY KEY,
    razon_social VARCHAR(150) NOT NULL,
    direccion VARCHAR(200) NOT NULL,
    comuna VARCHAR(100) NOT NULL,
    telefono VARCHAR(30)
);
CREATE TABLE IF NOT EXISTS dentista (
    id INT PRIMARY KEY,
    clinica_id INT NOT NULL,
    nombre_completo VARCHAR(150) NOT NULL,
    telefono VARCHAR(30),
    CONSTRAINT fk_dentista_clinica
        FOREIGN KEY (clinica_id) REFERENCES clinica(id)
        ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS paciente (
    id INT PRIMARY KEY,
    identificador_clinica VARCHAR(50) NOT NULL,
    nombre_completo VARCHAR(150) NOT NULL
);
CREATE TABLE IF NOT EXISTS trabajador (
    id INT PRIMARY KEY,
    nombre_completo VARCHAR(150) NOT NULL,
    funcion VARCHAR(30) NOT NULL
);
CREATE TABLE IF NOT EXISTS trabajo_dental (
    id INT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(20) NOT NULL UNIQUE,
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
    CONSTRAINT fk_trabajo_paciente
        FOREIGN KEY (paciente_id) REFERENCES paciente(id),
    CONSTRAINT fk_trabajo_clinica
        FOREIGN KEY (clinica_id) REFERENCES clinica(id),
    CONSTRAINT fk_trabajo_dentista
        FOREIGN KEY (dentista_id) REFERENCES dentista(id),
    CONSTRAINT fk_trabajo_trabajador
        FOREIGN KEY (responsable_retiro_trabajador_id) REFERENCES trabajador(id)
);
CREATE TABLE IF NOT EXISTS protesis_fija (
    trabajo_id INT PRIMARY KEY,
    material VARCHAR(30) NOT NULL,
    cantidad_unidades INT NOT NULL,
    valor_unitario DECIMAL(12, 2) NOT NULL,
    CONSTRAINT fk_fija_trabajo
        FOREIGN KEY (trabajo_id) REFERENCES trabajo_dental(id)
        ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS protesis_removible (
    trabajo_id INT PRIMARY KEY,
    estructura VARCHAR(30) NOT NULL,
    cantidad_piezas INT NOT NULL,
    valor_unitario DECIMAL(12, 2) NOT NULL,
    CONSTRAINT fk_removible_trabajo
        FOREIGN KEY (trabajo_id) REFERENCES trabajo_dental(id)
        ON DELETE CASCADE
);

INSERT IGNORE INTO clinica (id, razon_social, direccion, comuna, telefono) VALUES
(1, 'Clínica Dental Central', 'Av. Providencia 1234', 'Providencia', '+56 2 2345 6789'),
(2, 'Clínica Odontológica Norte', 'Av. Independencia 890', 'Independencia', '+56 2 2987 6543');
INSERT IGNORE INTO dentista (id, clinica_id, nombre_completo, telefono) VALUES
(1, 1, 'Dra. Camila Soto', '+56 9 8111 2222'),
(2, 2, 'Dr. Rodrigo Muñoz', '+56 9 8333 4444');
INSERT IGNORE INTO paciente (id, identificador_clinica, nombre_completo) VALUES
(1, 'PAC-101', 'María González Pérez'),
(2, 'PAC-102', 'Carlos Ramírez Díaz');
INSERT IGNORE INTO trabajador (id, nombre_completo, funcion) VALUES
(1, 'Juan Pérez', 'TRANSPORTE'),
(2, 'Ana Torres', 'TECNICO'),
(3, 'Laura Silva', 'SECRETARIA');