CREATE DATABASE IF NOT EXISTS senticare_db CHARACTER SET utf8mb4;
USE senticare_db;

CREATE TABLE pacientes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    apellido VARCHAR(100) NOT NULL,
    edad INT NOT NULL,
    numero_historia VARCHAR(50) UNIQUE NOT NULL,
    diagnostico TEXT,
    estado ENUM('ACTIVO','ALTA','FALLECIDO') DEFAULT 'ACTIVO',
    creado_por VARCHAR(128) NOT NULL,  -- UID Firebase
    fecha_ingreso DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE escalas_flacc (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    paciente_id BIGINT NOT NULL,
    cara TINYINT NOT NULL CHECK (cara BETWEEN 0 AND 2),
    piernas TINYINT NOT NULL CHECK (piernas BETWEEN 0 AND 2),
    actividad TINYINT NOT NULL CHECK (actividad BETWEEN 0 AND 2),
    llanto TINYINT NOT NULL CHECK (llanto BETWEEN 0 AND 2),
    consolabilidad TINYINT NOT NULL CHECK (consolabilidad BETWEEN 0 AND 2),
    puntaje_total TINYINT NOT NULL,
    observaciones TEXT,
    registrado_por VARCHAR(128) NOT NULL,
    fecha DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (paciente_id) REFERENCES pacientes(id)
);

CREATE TABLE escalas_rass (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    paciente_id BIGINT NOT NULL,
    puntuacion TINYINT NOT NULL CHECK (puntuacion BETWEEN -5 AND 4),
    descripcion VARCHAR(200) NOT NULL,
    observaciones TEXT,
    registrado_por VARCHAR(128) NOT NULL,
    fecha DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (paciente_id) REFERENCES pacientes(id)
);

CREATE TABLE escalas_comfort_b (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    paciente_id BIGINT NOT NULL,
    alerta TINYINT NOT NULL CHECK (alerta BETWEEN 1 AND 5),
    calma TINYINT NOT NULL CHECK (calma BETWEEN 1 AND 5),
    responsiva_respiratoria TINYINT NOT NULL CHECK (responsiva_respiratoria BETWEEN 1 AND 5),
    llanto TINYINT NOT NULL CHECK (llanto BETWEEN 1 AND 5),
    movimiento TINYINT NOT NULL CHECK (movimiento BETWEEN 1 AND 5),
    tension_muscular TINYINT NOT NULL CHECK (tension_muscular BETWEEN 1 AND 5),
    tension_facial TINYINT NOT NULL CHECK (tension_facial BETWEEN 1 AND 5),
    puntaje_total TINYINT NOT NULL,
    observaciones TEXT,
    registrado_por VARCHAR(128) NOT NULL,
    fecha DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (paciente_id) REFERENCES pacientes(id)
);