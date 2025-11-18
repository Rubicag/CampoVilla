-- Script para verificar y corregir el estado de las canchas

-- 1. Ver todas las canchas y sus estados actuales
SELECT id_cancha, nombre, estado, precio_hora 
FROM cancha;

-- 2. Actualizar todas las canchas existentes a estado "Disponible"
UPDATE cancha 
SET estado = 'Disponible' 
WHERE estado IS NULL OR estado != 'Disponible';

-- 3. Verificar que se actualizaron correctamente
SELECT id_cancha, nombre, estado, precio_hora 
FROM cancha;

-- 4. Si no hay canchas, insertar canchas de ejemplo
INSERT INTO cancha (id_tipo_cancha, id_tamano, nombre, ubicacion, precio_hora, estado)
SELECT 1, 1, 'Cancha Norte', 'Sector Norte', 50.00, 'Disponible'
WHERE NOT EXISTS (SELECT 1 FROM cancha WHERE nombre = 'Cancha Norte');

INSERT INTO cancha (id_tipo_cancha, id_tamano, nombre, ubicacion, precio_hora, estado)
SELECT 1, 1, 'Cancha Sur', 'Sector Sur', 70.00, 'Disponible'
WHERE NOT EXISTS (SELECT 1 FROM cancha WHERE nombre = 'Cancha Sur');

-- 5. Verificación final
SELECT id_cancha, nombre, estado, precio_hora 
FROM cancha 
WHERE estado = 'Disponible';
