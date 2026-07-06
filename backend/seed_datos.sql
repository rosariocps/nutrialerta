-- =====================================================================
-- Datos realistas para el panel CRUD de NutriAlerta
-- Simula usuarios de la UCSM con distintos perfiles medicos
-- =====================================================================

USE nutrialerta;

-- Eliminar el usuario de prueba "Rosario" que no tiene datos
DELETE FROM usuarios WHERE firebase_uid = 'prueba-uid-001';

-- =====================================================================
-- USUARIOS ADICIONALES
-- =====================================================================

INSERT INTO usuarios (firebase_uid, nombre, email, fecha_nacimiento, sexo, peso_kg, altura_cm, dieta) VALUES
('demo-uid-carlos-2026', 'Carlos Mendoza', 'carlos.mendoza@ucsm.edu.pe', '1978-03-15', 'masculino', 82.50, 172, 'normal'),
('demo-uid-sofia-2026', 'Sofia Ramirez', 'sofia.ramirez@ucsm.edu.pe', '1985-11-22', 'femenino', 63.20, 160, 'vegetariano'),
('demo-uid-luis-2026', 'Luis Torres', 'luis.torres@ucsm.edu.pe', '1969-07-08', 'masculino', 88.00, 175, 'normal');

-- =====================================================================
-- CONDICIONES MEDICAS
-- =====================================================================

-- Carlos: diabetico tipo 2
INSERT INTO condiciones_usuario (usuario_id, condicion)
    SELECT id, 'diabetes' FROM usuarios WHERE firebase_uid = 'demo-uid-carlos-2026';

-- Sofia: hipertensa
INSERT INTO condiciones_usuario (usuario_id, condicion)
    SELECT id, 'hipertension' FROM usuarios WHERE firebase_uid = 'demo-uid-sofia-2026';

-- Luis: colesterol alto y sobrepeso
INSERT INTO condiciones_usuario (usuario_id, condicion)
    SELECT id, 'colesterol_alto' FROM usuarios WHERE firebase_uid = 'demo-uid-luis-2026';
INSERT INTO condiciones_usuario (usuario_id, condicion)
    SELECT id, 'hipertension' FROM usuarios WHERE firebase_uid = 'demo-uid-luis-2026';

-- =====================================================================
-- ALERGIAS
-- =====================================================================

INSERT INTO alergias_usuario (usuario_id, alergia)
    SELECT id, 'mani' FROM usuarios WHERE firebase_uid = 'demo-uid-sofia-2026';
INSERT INTO alergias_usuario (usuario_id, alergia)
    SELECT id, 'lactosa' FROM usuarios WHERE firebase_uid = 'demo-uid-carlos-2026';

-- =====================================================================
-- PREFERENCIAS
-- =====================================================================

INSERT INTO preferencias_usuario (usuario_id, preferencia)
    SELECT id, 'bajo_azucar' FROM usuarios WHERE firebase_uid = 'demo-uid-carlos-2026';
INSERT INTO preferencias_usuario (usuario_id, preferencia)
    SELECT id, 'bajo_sodio' FROM usuarios WHERE firebase_uid = 'demo-uid-sofia-2026';
INSERT INTO preferencias_usuario (usuario_id, preferencia)
    SELECT id, 'bajo_grasa' FROM usuarios WHERE firebase_uid = 'demo-uid-luis-2026';
INSERT INTO preferencias_usuario (usuario_id, preferencia)
    SELECT id, 'bajo_sodio' FROM usuarios WHERE firebase_uid = 'demo-uid-luis-2026';

-- =====================================================================
-- FAVORITOS - Productos peruanos reales
-- =====================================================================

-- Carlos (diabetico) - marca productos sanos y de bajo azucar
INSERT INTO favoritos (usuario_id, codigo_barras, nombre_producto, marca, imagen_url, nutriscore) VALUES
    ((SELECT id FROM usuarios WHERE firebase_uid = 'demo-uid-carlos-2026'), '7751271050050', 'Leche evaporada Gloria light', 'Gloria', 'https://images.openfoodfacts.org/images/products/775/127/105/0050/front_es.jpg', 'b'),
    ((SELECT id FROM usuarios WHERE firebase_uid = 'demo-uid-carlos-2026'), '3560070614202', 'Copos de Avena Integral', 'Original', 'https://images.openfoodfacts.org/images/products/356/007/061/4202/front_es.jpg', 'a'),
    ((SELECT id FROM usuarios WHERE firebase_uid = 'demo-uid-carlos-2026'), '7754400001069', 'Arroz Field extra grano', 'Field', '', 'c');

-- Sofia (hipertensa vegetariana)
INSERT INTO favoritos (usuario_id, codigo_barras, nombre_producto, marca, imagen_url, nutriscore) VALUES
    ((SELECT id FROM usuarios WHERE firebase_uid = 'demo-uid-sofia-2026'), '8410184040747', 'Sabroz arroz integral', 'Sabroz', 'https://images.openfoodfacts.org/images/products/841/018/404/0747/front_es.jpg', 'b'),
    ((SELECT id FROM usuarios WHERE firebase_uid = 'demo-uid-sofia-2026'), '7751271050067', 'Yogurt griego natural', 'Gloria', '', 'a'),
    ((SELECT id FROM usuarios WHERE firebase_uid = 'demo-uid-sofia-2026'), '7750182001267', 'Frugos del Valle durazno', 'Frugos', 'https://images.openfoodfacts.org/images/products/775/018/200/1267/front_es.jpg', 'c');

-- Luis (colesterol + hipertension)
INSERT INTO favoritos (usuario_id, codigo_barras, nombre_producto, marca, imagen_url, nutriscore) VALUES
    ((SELECT id FROM usuarios WHERE firebase_uid = 'demo-uid-luis-2026'), '3560070614202', 'Copos de Avena Integral', 'Original', '', 'a'),
    ((SELECT id FROM usuarios WHERE firebase_uid = 'demo-uid-luis-2026'), '7754400001069', 'Arroz Field integral', 'Field', '', 'b');

-- =====================================================================
-- CONSUMOS - Historial cronologico realista
-- =====================================================================

-- Carlos - varias consultas en los ultimos 5 dias
INSERT INTO consumos (usuario_id, codigo_barras, nombre_producto, marca, azucar_100g, sodio_100g, grasa_sat_100g, calorias_100g, veredicto_color, fecha_consulta) VALUES
    ((SELECT id FROM usuarios WHERE firebase_uid = 'demo-uid-carlos-2026'), '7752232000117', 'Inca Kola', 'Corp Lindley', 11.20, 0.01, 0.00, 45.00, 'ROJO', DATE_SUB(NOW(), INTERVAL 5 DAY)),
    ((SELECT id FROM usuarios WHERE firebase_uid = 'demo-uid-carlos-2026'), '7750182004022', 'Chocolate Sublime', 'Nestle', 52.30, 0.10, 15.20, 545.00, 'ROJO', DATE_SUB(NOW(), INTERVAL 4 DAY)),
    ((SELECT id FROM usuarios WHERE firebase_uid = 'demo-uid-carlos-2026'), '3560070614202', 'Copos de Avena Integral', 'Original', 0.70, 0.02, 1.20, 366.00, 'VERDE', DATE_SUB(NOW(), INTERVAL 3 DAY)),
    ((SELECT id FROM usuarios WHERE firebase_uid = 'demo-uid-carlos-2026'), '7754400001069', 'Arroz Field extra grano', 'Field', 0.10, 0.00, 0.30, 365.00, 'VERDE', DATE_SUB(NOW(), INTERVAL 2 DAY)),
    ((SELECT id FROM usuarios WHERE firebase_uid = 'demo-uid-carlos-2026'), '7751271000239', 'Nescafe clasico', 'Nescafe', 0.00, 0.02, 0.10, 5.00, 'VERDE', DATE_SUB(NOW(), INTERVAL 1 DAY)),
    ((SELECT id FROM usuarios WHERE firebase_uid = 'demo-uid-carlos-2026'), '7751271050050', 'Leche evaporada Gloria light', 'Gloria', 4.80, 0.05, 1.10, 68.00, 'AMARILLO', DATE_SUB(NOW(), INTERVAL 6 HOUR)),
    ((SELECT id FROM usuarios WHERE firebase_uid = 'demo-uid-carlos-2026'), '3017620422003', 'Nutella', 'Ferrero', 56.30, 0.11, 10.60, 546.00, 'ROJO', DATE_SUB(NOW(), INTERVAL 2 HOUR));

-- Sofia - varias consultas
INSERT INTO consumos (usuario_id, codigo_barras, nombre_producto, marca, azucar_100g, sodio_100g, grasa_sat_100g, calorias_100g, veredicto_color, fecha_consulta) VALUES
    ((SELECT id FROM usuarios WHERE firebase_uid = 'demo-uid-sofia-2026'), '7751271004039', 'Alacena Mayonesa', 'Alacena', 3.20, 1.10, 7.50, 720.00, 'ROJO', DATE_SUB(NOW(), INTERVAL 4 DAY)),
    ((SELECT id FROM usuarios WHERE firebase_uid = 'demo-uid-sofia-2026'), '8410184040747', 'Sabroz arroz integral', 'Sabroz', 0.50, 0.30, 0.60, 358.00, 'VERDE', DATE_SUB(NOW(), INTERVAL 3 DAY)),
    ((SELECT id FROM usuarios WHERE firebase_uid = 'demo-uid-sofia-2026'), '7751271050067', 'Yogurt griego natural', 'Gloria', 4.10, 0.05, 3.20, 97.00, 'VERDE', DATE_SUB(NOW(), INTERVAL 2 DAY)),
    ((SELECT id FROM usuarios WHERE firebase_uid = 'demo-uid-sofia-2026'), '7752232000117', 'Inca Kola', 'Corp Lindley', 11.20, 0.01, 0.00, 45.00, 'AMARILLO', DATE_SUB(NOW(), INTERVAL 1 DAY)),
    ((SELECT id FROM usuarios WHERE firebase_uid = 'demo-uid-sofia-2026'), '7750182001267', 'Frugos del Valle durazno', 'Frugos', 8.50, 0.02, 0.00, 40.00, 'AMARILLO', DATE_SUB(NOW(), INTERVAL 8 HOUR)),
    ((SELECT id FROM usuarios WHERE firebase_uid = 'demo-uid-sofia-2026'), '7751271003001', 'Panetela San Luis', 'San Luis', 0.20, 0.42, 2.10, 355.00, 'AMARILLO', DATE_SUB(NOW(), INTERVAL 3 HOUR));

-- Luis - varias consultas
INSERT INTO consumos (usuario_id, codigo_barras, nombre_producto, marca, azucar_100g, sodio_100g, grasa_sat_100g, calorias_100g, veredicto_color, fecha_consulta) VALUES
    ((SELECT id FROM usuarios WHERE firebase_uid = 'demo-uid-luis-2026'), '7751271004039', 'Alacena Mayonesa', 'Alacena', 3.20, 1.10, 7.50, 720.00, 'ROJO', DATE_SUB(NOW(), INTERVAL 6 DAY)),
    ((SELECT id FROM usuarios WHERE firebase_uid = 'demo-uid-luis-2026'), '7750182004022', 'Chocolate Sublime', 'Nestle', 52.30, 0.10, 15.20, 545.00, 'ROJO', DATE_SUB(NOW(), INTERVAL 5 DAY)),
    ((SELECT id FROM usuarios WHERE firebase_uid = 'demo-uid-luis-2026'), '3560070614202', 'Copos de Avena Integral', 'Original', 0.70, 0.02, 1.20, 366.00, 'VERDE', DATE_SUB(NOW(), INTERVAL 3 DAY)),
    ((SELECT id FROM usuarios WHERE firebase_uid = 'demo-uid-luis-2026'), '7754400001069', 'Arroz Field integral', 'Field', 0.10, 0.00, 0.30, 356.00, 'VERDE', DATE_SUB(NOW(), INTERVAL 2 DAY)),
    ((SELECT id FROM usuarios WHERE firebase_uid = 'demo-uid-luis-2026'), '7751271050050', 'Leche evaporada Gloria light', 'Gloria', 4.80, 0.05, 1.10, 68.00, 'AMARILLO', DATE_SUB(NOW(), INTERVAL 1 DAY)),
    ((SELECT id FROM usuarios WHERE firebase_uid = 'demo-uid-luis-2026'), '7752232000117', 'Inca Kola', 'Corp Lindley', 11.20, 0.01, 0.00, 45.00, 'AMARILLO', DATE_SUB(NOW(), INTERVAL 5 HOUR)),
    ((SELECT id FROM usuarios WHERE firebase_uid = 'demo-uid-luis-2026'), '3017620422003', 'Nutella', 'Ferrero', 56.30, 0.11, 10.60, 546.00, 'ROJO', DATE_SUB(NOW(), INTERVAL 1 HOUR));
