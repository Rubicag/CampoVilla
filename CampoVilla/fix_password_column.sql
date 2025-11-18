-- =====================================================
-- FIX: Ampliar columna contrasena para BCrypt
-- =====================================================
-- BCrypt genera hashes de 60 caracteres
-- La columna actual parece ser VARCHAR(50) o menos

USE sistemareservas;

-- 1. Ampliar la columna a VARCHAR(100) para seguridad
ALTER TABLE usuario MODIFY COLUMN contrasena VARCHAR(100);

-- 2. Actualizar las contraseñas con hashes BCrypt completos
-- Hash BCrypt para "1234" = $2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy
UPDATE usuario SET contrasena = '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy' 
WHERE correo = 'juan@example.com';

UPDATE usuario SET contrasena = '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy' 
WHERE correo = 'maria@example.com';

UPDATE usuario SET contrasena = '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy' 
WHERE correo = 'pedro@example.com';

-- 3. Verificar que el cambio fue exitoso
SELECT 
    id_usuario,
    correo, 
    LENGTH(contrasena) as longitud_hash,
    LEFT(contrasena, 20) as inicio_hash,
    RIGHT(contrasena, 20) as fin_hash
FROM usuario;

-- Resultado esperado: longitud_hash = 60 para todos los usuarios
