-- =====================================================================
-- Consumos de Ana Camones distribuidos en la semana
-- Del martes 30 de junio al domingo 5 de julio de 2026
-- =====================================================================

USE nutrialerta;

SET @ana_id = (SELECT id FROM usuarios WHERE nombre = 'Ana Camones' LIMIT 1);

-- =====================================================================
-- MARTES 30 DE JUNIO (4 productos)
-- =====================================================================
INSERT INTO consumos (usuario_id, codigo_barras, nombre_producto, marca, imagen_url,
                     azucar_100g, sodio_100g, grasa_sat_100g, calorias_100g, veredicto_color, fecha_consulta)
VALUES
(@ana_id, '3560070614202', 'Copos de Avena Integral', 'Original', '',
    0.70, 0.02, 1.20, 366.00, 'VERDE', '2026-06-30 08:15:00'),
(@ana_id, '8410184040747', 'Sabroz arroz integral', 'Sabroz', '',
    0.50, 0.30, 0.60, 358.00, 'VERDE', '2026-06-30 13:20:00'),
(@ana_id, '7750182001267', 'Frugos del Valle durazno', 'Frugos', '',
    8.50, 0.02, 0.00, 40.00, 'AMARILLO', '2026-06-30 16:00:00'),
(@ana_id, '7751271050067', 'Yogurt griego natural', 'Gloria', '',
    4.10, 0.05, 3.20, 97.00, 'VERDE', '2026-06-30 19:30:00');

-- =====================================================================
-- MIERCOLES 1 DE JULIO (3 productos)
-- =====================================================================
INSERT INTO consumos (usuario_id, codigo_barras, nombre_producto, marca, imagen_url,
                     azucar_100g, sodio_100g, grasa_sat_100g, calorias_100g, veredicto_color, fecha_consulta)
VALUES
(@ana_id, '7501000675203', 'Pan Bimbo Integral', 'Bimbo', '',
    5.20, 0.48, 1.30, 245.00, 'AMARILLO', '2026-07-01 08:00:00'),
(@ana_id, '7751560000029', 'Atun San Fernando en agua', 'San Fernando', '',
    0.00, 0.35, 0.50, 108.00, 'VERDE', '2026-07-01 13:45:00'),
(@ana_id, '7750182004022', 'Chocolate Sublime', 'Nestle', '',
    52.30, 0.10, 15.20, 545.00, 'ROJO', '2026-07-01 17:20:00');

-- =====================================================================
-- JUEVES 2 DE JULIO (4 productos)
-- =====================================================================
INSERT INTO consumos (usuario_id, codigo_barras, nombre_producto, marca, imagen_url,
                     azucar_100g, sodio_100g, grasa_sat_100g, calorias_100g, veredicto_color, fecha_consulta)
VALUES
(@ana_id, '7751271000239', 'Nescafe clasico', 'Nescafe', '',
    0.00, 0.02, 0.10, 5.00, 'VERDE', '2026-07-02 07:40:00'),
(@ana_id, '7754400001069', 'Arroz Field integral', 'Field', '',
    0.10, 0.00, 0.30, 356.00, 'VERDE', '2026-07-02 12:30:00'),
(@ana_id, '7752232000117', 'Inca Kola', 'Corp Lindley', '',
    11.20, 0.01, 0.00, 45.00, 'ROJO', '2026-07-02 15:15:00'),
(@ana_id, '5449000000996', 'Manzana verde', 'Natural', '',
    10.40, 0.00, 0.00, 52.00, 'VERDE', '2026-07-02 20:00:00');

-- =====================================================================
-- VIERNES 3 DE JULIO (3 productos)
-- =====================================================================
INSERT INTO consumos (usuario_id, codigo_barras, nombre_producto, marca, imagen_url,
                     azucar_100g, sodio_100g, grasa_sat_100g, calorias_100g, veredicto_color, fecha_consulta)
VALUES
(@ana_id, '7751271050050', 'Leche evaporada Gloria light', 'Gloria', '',
    4.80, 0.05, 1.10, 68.00, 'AMARILLO', '2026-07-03 08:20:00'),
(@ana_id, '7751560000067', 'Pollo San Fernando pechuga', 'San Fernando', '',
    0.00, 0.06, 1.00, 165.00, 'VERDE', '2026-07-03 13:30:00'),
(@ana_id, '7754500100013', 'Galleta Cua Cua', 'Nestle', '',
    35.10, 0.24, 12.40, 490.00, 'ROJO', '2026-07-03 19:45:00');

-- =====================================================================
-- SABADO 4 DE JULIO (4 productos)
-- =====================================================================
INSERT INTO consumos (usuario_id, codigo_barras, nombre_producto, marca, imagen_url,
                     azucar_100g, sodio_100g, grasa_sat_100g, calorias_100g, veredicto_color, fecha_consulta)
VALUES
(@ana_id, '7501000116430', 'Pan Bimbo blanco', 'Bimbo', '',
    6.80, 0.52, 1.10, 270.00, 'AMARILLO', '2026-07-04 09:15:00'),
(@ana_id, '8410184040747', 'Sabroz arroz integral', 'Sabroz', '',
    0.50, 0.30, 0.60, 358.00, 'VERDE', '2026-07-04 12:45:00'),
(@ana_id, '5449000000439', 'Coca Cola original', 'Coca Cola', '',
    10.60, 0.01, 0.00, 42.00, 'ROJO', '2026-07-04 16:00:00'),
(@ana_id, '3017620422003', 'Nutella', 'Ferrero', '',
    56.30, 0.11, 10.60, 546.00, 'ROJO', '2026-07-04 20:30:00');

-- =====================================================================
-- DOMINGO 5 DE JULIO (3 productos)
-- =====================================================================
INSERT INTO consumos (usuario_id, codigo_barras, nombre_producto, marca, imagen_url,
                     azucar_100g, sodio_100g, grasa_sat_100g, calorias_100g, veredicto_color, fecha_consulta)
VALUES
(@ana_id, '3560070614202', 'Copos de Avena Integral', 'Original', '',
    0.70, 0.02, 1.20, 366.00, 'VERDE', '2026-07-05 08:00:00'),
(@ana_id, '2000000012345', 'Palta natural', 'Natural', '',
    0.70, 0.01, 2.10, 160.00, 'VERDE', '2026-07-05 14:20:00'),
(@ana_id, '7751271003001', 'Panetela San Luis', 'San Luis', '',
    0.20, 0.42, 2.10, 355.00, 'AMARILLO', '2026-07-05 18:10:00');

-- =====================================================================
-- Verificar totales
-- =====================================================================
SELECT 'Total consumos de Ana' AS descripcion, COUNT(*) AS total
FROM consumos
WHERE usuario_id = @ana_id;

SELECT DATE(fecha_consulta) AS fecha,
       DAYNAME(fecha_consulta) AS dia_semana,
       COUNT(*) AS productos
FROM consumos
WHERE usuario_id = @ana_id
  AND fecha_consulta BETWEEN '2026-06-30' AND '2026-07-06'
GROUP BY DATE(fecha_consulta), DAYNAME(fecha_consulta)
ORDER BY fecha;
