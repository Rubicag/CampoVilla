-- Test de conexión y verificación de contraseñas
USE sistemareservas;

-- 1. Verificar que la base de datos existe y está activa
SELECT DATABASE() as base_datos_actual;

-- 2. Verificar todos los usuarios y sus contraseñas
SELECT 
    id_usuario,
    nombre,
    correo,
    SUBSTRING(contrasena, 1, 60) as hash_bcrypt,
    id_rol,
    fecha_registro
FROM usuario
ORDER BY id_usuario;

-- 3. Verificar específicamente juan@example.com
SELECT 
    correo,
    CASE 
        WHEN contrasena LIKE '$2a$%' THEN 'BCrypt Hash ✓'
        ELSE 'Texto Plano ✗'
    END as tipo_contrasena,
    LENGTH(contrasena) as longitud_hash
FROM usuario 
WHERE correo = 'juan@example.com';

-- 4. Contar usuarios con BCrypt vs texto plano
SELECT 
    CASE 
        WHEN contrasena LIKE '$2a$%' THEN 'BCrypt'
        ELSE 'Texto Plano'
    END as tipo,
    COUNT(*) as cantidad
FROM usuario
GROUP BY tipo;
