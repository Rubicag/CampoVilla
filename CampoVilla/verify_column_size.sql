-- =====================================================
-- VERIFICACIÓN: Estructura de la tabla usuario
-- =====================================================

USE sistemareservas;

-- 1. Ver la estructura completa de la tabla
DESCRIBE usuario;

-- 2. Ver específicamente la columna contrasena
SHOW COLUMNS FROM usuario LIKE 'contrasena';

-- 3. Ver el tamaño actual de los datos
SELECT 
    id_usuario,
    correo, 
    LENGTH(contrasena) as longitud_actual,
    contrasena
FROM usuario;

-- RESULTADO ESPERADO:
-- La columna 'contrasena' debe ser VARCHAR(100) o mayor
-- La longitud_actual debe ser 60 para cada usuario
-- Si ves números menores (como 31, 50, etc.), la columna es muy corta
