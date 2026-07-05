-- =====================================================================
-- NutriAlerta - Esquema Relacional MySQL
-- Base de datos: nutrialerta
-- Autor: Rosario Cahuana Pari, Maria Fernanda Linares Limache
-- =====================================================================

CREATE DATABASE IF NOT EXISTS nutrialerta
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE nutrialerta;

-- =====================================================================
-- TABLA 1: usuarios (entidad principal)
-- =====================================================================
CREATE TABLE IF NOT EXISTS usuarios (
    id                INT AUTO_INCREMENT PRIMARY KEY,
    firebase_uid      VARCHAR(128) NOT NULL UNIQUE,
    nombre            VARCHAR(100) NOT NULL,
    email             VARCHAR(120) NOT NULL,
    fecha_nacimiento  DATE,
    sexo              VARCHAR(20),
    peso_kg           DECIMAL(5,2),
    altura_cm         INT,
    dieta             VARCHAR(50) DEFAULT 'normal',
    fecha_registro    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_firebase_uid (firebase_uid),
    INDEX idx_email (email)
) ENGINE=InnoDB;

-- =====================================================================
-- TABLA 2: condiciones_usuario (1 a N con usuarios)
-- Diabetes, hipertension, colesterol alto, etc.
-- =====================================================================
CREATE TABLE IF NOT EXISTS condiciones_usuario (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    usuario_id   INT NOT NULL,
    condicion    VARCHAR(50) NOT NULL,
    fecha_agregado TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE,
    UNIQUE KEY unique_condicion_usuario (usuario_id, condicion),
    INDEX idx_usuario (usuario_id)
) ENGINE=InnoDB;

-- =====================================================================
-- TABLA 3: alergias_usuario (1 a N con usuarios)
-- Gluten, lactosa, mani, mariscos, etc.
-- =====================================================================
CREATE TABLE IF NOT EXISTS alergias_usuario (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    usuario_id     INT NOT NULL,
    alergia        VARCHAR(50) NOT NULL,
    fecha_agregado TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE,
    UNIQUE KEY unique_alergia_usuario (usuario_id, alergia),
    INDEX idx_usuario (usuario_id)
) ENGINE=InnoDB;

-- =====================================================================
-- TABLA 4: preferencias_usuario (1 a N con usuarios)
-- Evitar azucar, evitar sodio, etc.
-- =====================================================================
CREATE TABLE IF NOT EXISTS preferencias_usuario (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    usuario_id     INT NOT NULL,
    preferencia    VARCHAR(50) NOT NULL,
    fecha_agregado TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE,
    UNIQUE KEY unique_preferencia_usuario (usuario_id, preferencia),
    INDEX idx_usuario (usuario_id)
) ENGINE=InnoDB;

-- =====================================================================
-- TABLA 5: consumos (1 a N con usuarios)
-- Historial cronologico de productos consultados
-- =====================================================================
CREATE TABLE IF NOT EXISTS consumos (
    id                INT AUTO_INCREMENT PRIMARY KEY,
    usuario_id        INT NOT NULL,
    codigo_barras     VARCHAR(30),
    nombre_producto   VARCHAR(200),
    marca             VARCHAR(100),
    imagen_url        VARCHAR(500),
    azucar_100g       DECIMAL(6,2),
    sodio_100g        DECIMAL(6,2),
    grasa_sat_100g    DECIMAL(6,2),
    calorias_100g     DECIMAL(6,2),
    veredicto_color   VARCHAR(20),
    fecha_consulta    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE,
    INDEX idx_usuario_fecha (usuario_id, fecha_consulta),
    INDEX idx_codigo (codigo_barras)
) ENGINE=InnoDB;

-- =====================================================================
-- TABLA 6: favoritos (1 a N con usuarios)
-- Productos marcados con estrella
-- =====================================================================
CREATE TABLE IF NOT EXISTS favoritos (
    id                INT AUTO_INCREMENT PRIMARY KEY,
    usuario_id        INT NOT NULL,
    codigo_barras     VARCHAR(30) NOT NULL,
    nombre_producto   VARCHAR(200),
    marca             VARCHAR(100),
    imagen_url        VARCHAR(500),
    nutriscore        VARCHAR(5),
    fecha_agregado    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE,
    UNIQUE KEY unique_favorito (usuario_id, codigo_barras),
    INDEX idx_usuario (usuario_id)
) ENGINE=InnoDB;

-- =====================================================================
-- VISTA: perfil_completo_usuario
-- Facilita consultar el perfil con todas sus relaciones
-- =====================================================================
CREATE OR REPLACE VIEW perfil_completo_usuario AS
SELECT
    u.id,
    u.firebase_uid,
    u.nombre,
    u.email,
    u.fecha_nacimiento,
    u.sexo,
    u.peso_kg,
    u.altura_cm,
    u.dieta,
    u.fecha_registro,
    GROUP_CONCAT(DISTINCT c.condicion SEPARATOR ',') AS condiciones,
    GROUP_CONCAT(DISTINCT a.alergia SEPARATOR ',') AS alergias,
    GROUP_CONCAT(DISTINCT p.preferencia SEPARATOR ',') AS preferencias
FROM usuarios u
LEFT JOIN condiciones_usuario c ON u.id = c.usuario_id
LEFT JOIN alergias_usuario a ON u.id = a.usuario_id
LEFT JOIN preferencias_usuario p ON u.id = p.usuario_id
GROUP BY u.id;

-- =====================================================================
-- DATOS DE EJEMPLO (opcional, para pruebas)
-- =====================================================================
-- INSERT INTO usuarios (firebase_uid, nombre, email, fecha_nacimiento, sexo, peso_kg, altura_cm, dieta)
-- VALUES ('demo-uid-001', 'Usuario Demo', 'demo@ejemplo.com', '2000-01-01', 'femenino', 60.5, 165, 'normal');
