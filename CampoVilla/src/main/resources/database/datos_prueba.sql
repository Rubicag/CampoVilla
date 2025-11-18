-- ================================================
-- SCRIPT DE DATOS DE PRUEBA PARA CAMPO VILLA
-- ================================================
-- Este script inserta datos de ejemplo para probar el sistema

-- Limpiar datos existentes (CUIDADO: esto borra todos los datos)
-- SET FOREIGN_KEY_CHECKS = 0;
-- TRUNCATE TABLE pago;
-- TRUNCATE TABLE reserva;
-- TRUNCATE TABLE cancha;
-- SET FOREIGN_KEY_CHECKS = 1;

-- ================================================
-- 1. INSERTAR CANCHAS DE PRUEBA
-- ================================================
INSERT INTO cancha (nombre, descripcion, estado, precio_hora, id_tipo_cancha, id_tamano_cancha) 
VALUES 
('Cancha Principal', 'Cancha de fútbol profesional con césped sintético de última generación', 'Disponible', 80.00, 1, 1),
('Cancha Norte', 'Cancha de fútbol 7 con iluminación nocturna', 'Disponible', 60.00, 1, 2),
('Cancha Sur', 'Cancha de fútbol 5 ideal para partidos rápidos', 'Disponible', 45.00, 1, 3),
('Cancha Indoor', 'Cancha techada con césped sintético premium', 'Disponible', 90.00, 1, 1)
ON DUPLICATE KEY UPDATE nombre=nombre;

-- ================================================
-- 2. INSERTAR RESERVAS DE PRUEBA
-- ================================================
-- Reservas de hoy y próximos días
INSERT INTO reserva (id_usuario, id_cancha, fecha_reserva, hora_inicio, hora_fin, estado, observaciones) 
VALUES 
-- Reservas de hoy
(1, 1, CURDATE(), '08:00:00', '09:00:00', 'Confirmada', 'Partido matutino'),
(2, 2, CURDATE(), '10:00:00', '11:00:00', 'Confirmada', 'Entrenamiento'),
(1, 3, CURDATE(), '15:00:00', '16:00:00', 'Pendiente', 'Partido familiar'),
(2, 1, CURDATE(), '18:00:00', '19:00:00', 'Confirmada', 'Liga interna'),

-- Reservas de mañana
(1, 2, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '09:00:00', '10:00:00', 'Confirmada', 'Partido regular'),
(2, 3, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '14:00:00', '15:00:00', 'Pendiente', 'Reserva pendiente'),
(1, 4, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '17:00:00', '18:00:00', 'Confirmada', 'Indoor'),

-- Reservas de esta semana
(2, 1, DATE_ADD(CURDATE(), INTERVAL 2 DAY), '10:00:00', '11:00:00', 'Confirmada', 'Miércoles'),
(1, 2, DATE_ADD(CURDATE(), INTERVAL 3 DAY), '16:00:00', '17:00:00', 'Confirmada', 'Jueves'),
(2, 3, DATE_ADD(CURDATE(), INTERVAL 4 DAY), '11:00:00', '12:00:00', 'Pendiente', 'Viernes'),
(1, 4, DATE_ADD(CURDATE(), INTERVAL 5 DAY), '19:00:00', '20:00:00', 'Confirmada', 'Sábado'),
(2, 1, DATE_ADD(CURDATE(), INTERVAL 6 DAY), '09:00:00', '10:00:00', 'Confirmada', 'Domingo'),

-- Reservas del mes pasado (para estadísticas históricas)
(1, 1, DATE_SUB(CURDATE(), INTERVAL 5 DAY), '10:00:00', '11:00:00', 'Completada', 'Finalizada'),
(2, 2, DATE_SUB(CURDATE(), INTERVAL 10 DAY), '15:00:00', '16:00:00', 'Completada', 'Finalizada'),
(1, 3, DATE_SUB(CURDATE(), INTERVAL 15 DAY), '18:00:00', '19:00:00', 'Completada', 'Finalizada'),
(2, 4, DATE_SUB(CURDATE(), INTERVAL 20 DAY), '14:00:00', '15:00:00', 'Cancelada', 'Cliente canceló'),
(1, 1, DATE_SUB(CURDATE(), INTERVAL 25 DAY), '11:00:00', '12:00:00', 'Completada', 'Finalizada')
ON DUPLICATE KEY UPDATE estado=estado;

-- ================================================
-- 3. INSERTAR PAGOS DE PRUEBA
-- ================================================
-- Obtener los IDs de las reservas insertadas
SET @reserva1 = (SELECT id_reserva FROM reserva WHERE id_usuario=1 AND fecha_reserva=CURDATE() AND hora_inicio='08:00:00' LIMIT 1);
SET @reserva2 = (SELECT id_reserva FROM reserva WHERE id_usuario=2 AND fecha_reserva=CURDATE() AND hora_inicio='10:00:00' LIMIT 1);
SET @reserva4 = (SELECT id_reserva FROM reserva WHERE id_usuario=2 AND fecha_reserva=CURDATE() AND hora_inicio='18:00:00' LIMIT 1);

INSERT INTO pago (id_reserva, monto, metodo_pago, estado, fecha_pago, comprobante) 
VALUES 
-- Pagos completados
(@reserva1, 80.00, 'Efectivo', 'Pagado', CURDATE(), 'COMP-001'),
(@reserva2, 60.00, 'Tarjeta', 'Pagado', CURDATE(), 'COMP-002'),
(@reserva4, 80.00, 'Transferencia', 'Completado', CURDATE(), 'COMP-003'),

-- Pagos pendientes
((SELECT id_reserva FROM reserva WHERE id_usuario=1 AND fecha_reserva=CURDATE() AND hora_inicio='15:00:00' LIMIT 1), 
 45.00, 'Efectivo', 'Pendiente', CURDATE(), NULL),

-- Pagos de reservas futuras
((SELECT id_reserva FROM reserva WHERE id_usuario=1 AND fecha_reserva=DATE_ADD(CURDATE(), INTERVAL 1 DAY) AND hora_inicio='09:00:00' LIMIT 1), 
 60.00, 'Tarjeta', 'Pagado', CURDATE(), 'COMP-004'),
 
((SELECT id_reserva FROM reserva WHERE id_usuario=1 AND fecha_reserva=DATE_ADD(CURDATE(), INTERVAL 1 DAY) AND hora_inicio='17:00:00' LIMIT 1), 
 90.00, 'Transferencia', 'Pagado', CURDATE(), 'COMP-005'),

-- Pagos históricos
((SELECT id_reserva FROM reserva WHERE id_usuario=1 AND fecha_reserva=DATE_SUB(CURDATE(), INTERVAL 5 DAY) LIMIT 1), 
 80.00, 'Efectivo', 'Pagado', DATE_SUB(CURDATE(), INTERVAL 5 DAY), 'COMP-H001'),
 
((SELECT id_reserva FROM reserva WHERE id_usuario=2 AND fecha_reserva=DATE_SUB(CURDATE(), INTERVAL 10 DAY) LIMIT 1), 
 60.00, 'Tarjeta', 'Pagado', DATE_SUB(CURDATE(), INTERVAL 10 DAY), 'COMP-H002'),
 
((SELECT id_reserva FROM reserva WHERE id_usuario=1 AND fecha_reserva=DATE_SUB(CURDATE(), INTERVAL 15 DAY) LIMIT 1), 
 45.00, 'Transferencia', 'Pagado', DATE_SUB(CURDATE(), INTERVAL 15 DAY), 'COMP-H003')
ON DUPLICATE KEY UPDATE estado=estado;

-- ================================================
-- VERIFICACIÓN
-- ================================================
SELECT '✅ DATOS DE PRUEBA INSERTADOS CORRECTAMENTE' AS Resultado;
SELECT CONCAT('Total de Canchas: ', COUNT(*)) AS Info FROM cancha;
SELECT CONCAT('Total de Reservas: ', COUNT(*)) AS Info FROM reserva;
SELECT CONCAT('Total de Pagos: ', COUNT(*)) AS Info FROM pago;
SELECT CONCAT('Reservas de Hoy: ', COUNT(*)) AS Info FROM reserva WHERE fecha_reserva = CURDATE();
SELECT CONCAT('Ingresos Totales: $', SUM(monto)) AS Info FROM pago WHERE estado IN ('Pagado', 'Completado');
