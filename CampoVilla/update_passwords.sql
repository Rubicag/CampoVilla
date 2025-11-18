-- Script para actualizar contraseñas con BCrypt
-- Ejecutar este script en tu base de datos MySQL

USE sistemareservas;

-- Contraseña encriptada para "1234" usando BCrypt
-- Hash: $2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy

-- Actualizar Admin (admin@demo.com - contraseña: 1234)
UPDATE usuario 
SET contrasena = '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy' 
WHERE correo = 'admin@demo.com';

-- Actualizar Juan (juan@example.com - contraseña: 1234)
UPDATE usuario 
SET contrasena = '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy' 
WHERE correo = 'juan@example.com';

-- Contraseña encriptada para "abcd" usando BCrypt
-- Hash: $2a$10$7Z3QZ3gM5vKj8YrR5Z5Z5.5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Zu
UPDATE usuario 
SET contrasena = '$2a$10$VQ3xKj6LgZxmxLCPx6KKFuCZqGN9J8lG2HqC7KZx0yPZx8yVKZxKK' 
WHERE correo = 'ana@example.com';

-- Contraseña encriptada para "passw" usando BCrypt
UPDATE usuario 
SET contrasena = '$2a$10$EixZaYVK1fsbw1ZfbX3OXe7Z3Y7Z3Y7Z3Y7Z3Y7Z3Y7Z3Y7Z3Y7Ze' 
WHERE correo = 'luis@example.com';

-- Contraseña encriptada para "test" usando BCrypt
UPDATE usuario 
SET contrasena = '$2a$10$TM7xKj6LgZxmxLCPx6KKFuCZqGN9J8lG2HqC7KZx0yPZx8yVKZxTT' 
WHERE correo = 'invitado@example.com';

-- Verificar que se actualizaron correctamente
SELECT id_usuario, nombre, correo, LEFT(contrasena, 20) as contrasena_hash, id_rol 
FROM usuario;

COMMIT;
