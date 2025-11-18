-- Tabla de Reseñas
CREATE TABLE IF NOT EXISTS resena (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT NOT NULL,
    id_cancha INT NOT NULL,
    id_reserva INT,
    calificacion INT NOT NULL CHECK (calificacion BETWEEN 1 AND 5),
    comentario TEXT,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_modificacion DATETIME,
    aprobada BOOLEAN NOT NULL DEFAULT FALSE,
    activa BOOLEAN NOT NULL DEFAULT TRUE,
    reportada BOOLEAN NOT NULL DEFAULT FALSE,
    motivo_reporte VARCHAR(500),
    respuesta_propietario TEXT,
    fecha_respuesta DATETIME,
    verificada BOOLEAN NOT NULL DEFAULT FALSE,
    FOREIGN KEY (id_usuario) REFERENCES usuario(id) ON DELETE CASCADE,
    FOREIGN KEY (id_cancha) REFERENCES cancha(id) ON DELETE CASCADE,
    FOREIGN KEY (id_reserva) REFERENCES reserva(id) ON DELETE SET NULL,
    INDEX idx_cancha (id_cancha),
    INDEX idx_usuario (id_usuario),
    INDEX idx_aprobada_activa (aprobada, activa),
    INDEX idx_fecha_creacion (fecha_creacion)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla de Promociones
CREATE TABLE IF NOT EXISTS promocion (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(200) NOT NULL,
    descripcion TEXT,
    tipo VARCHAR(20) NOT NULL CHECK (tipo IN ('DESCUENTO_PORCENTAJE', 'DESCUENTO_FIJO', '2X1', 'HORAS_GRATIS')),
    descuento_porcentaje DOUBLE,
    descuento_fijo DOUBLE,
    fecha_inicio DATE NOT NULL,
    fecha_fin DATE NOT NULL,
    hora_inicio VARCHAR(5),
    hora_fin VARCHAR(5),
    dias_semana VARCHAR(50), -- '1,2,3,4,5' para días laborables
    id_cancha INT,
    tipo_cancha VARCHAR(50),
    monto_minimo DOUBLE,
    usos_maximos INT,
    usos_por_usuario INT DEFAULT 1,
    usos_actuales INT DEFAULT 0,
    activa BOOLEAN NOT NULL DEFAULT TRUE,
    codigo_promocional VARCHAR(50) UNIQUE,
    requiere_codigo BOOLEAN NOT NULL DEFAULT FALSE,
    fecha_creacion DATETIME DEFAULT CURRENT_TIMESTAMP,
    creado_por VARCHAR(100),
    prioridad INT DEFAULT 1,
    FOREIGN KEY (id_cancha) REFERENCES cancha(id) ON DELETE CASCADE,
    INDEX idx_codigo (codigo_promocional),
    INDEX idx_fechas (fecha_inicio, fecha_fin),
    INDEX idx_activa (activa),
    INDEX idx_tipo (tipo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla para rastrear usos de promociones por usuario
CREATE TABLE IF NOT EXISTS promocion_uso (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_promocion INT NOT NULL,
    id_usuario INT NOT NULL,
    id_reserva INT,
    fecha_uso DATETIME DEFAULT CURRENT_TIMESTAMP,
    monto_descuento DOUBLE NOT NULL,
    FOREIGN KEY (id_promocion) REFERENCES promocion(id) ON DELETE CASCADE,
    FOREIGN KEY (id_usuario) REFERENCES usuario(id) ON DELETE CASCADE,
    FOREIGN KEY (id_reserva) REFERENCES reserva(id) ON DELETE SET NULL,
    INDEX idx_promocion_usuario (id_promocion, id_usuario),
    INDEX idx_fecha_uso (fecha_uso)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Insertar datos de ejemplo de reseñas (solo si existen usuarios y canchas)
INSERT INTO resena (id_usuario, id_cancha, calificacion, comentario, aprobada, verificada) 
SELECT 1, 1, 5, 'Excelente cancha, muy bien mantenida. El césped está en perfecto estado.', TRUE, TRUE
WHERE EXISTS (SELECT 1 FROM usuario WHERE id = 1) 
  AND EXISTS (SELECT 1 FROM cancha WHERE id = 1)
  AND NOT EXISTS (SELECT 1 FROM resena WHERE id_usuario = 1 AND id_cancha = 1);

INSERT INTO resena (id_usuario, id_cancha, calificacion, comentario, aprobada, verificada) 
SELECT 2, 1, 4, 'Muy buena experiencia. Solo mejoraría la iluminación nocturna.', TRUE, TRUE
WHERE EXISTS (SELECT 1 FROM usuario WHERE id = 2) 
  AND EXISTS (SELECT 1 FROM cancha WHERE id = 1)
  AND NOT EXISTS (SELECT 1 FROM resena WHERE id_usuario = 2 AND id_cancha = 1);

-- Insertar promociones de ejemplo
INSERT INTO promocion (nombre, descripcion, tipo, descuento_porcentaje, fecha_inicio, fecha_fin, activa, requiere_codigo, prioridad)
VALUES 
('Promoción de Bienvenida', 'Descuento para nuevos clientes', 'DESCUENTO_PORCENTAJE', 15.0, 
 CURDATE(), DATE_ADD(CURDATE(), INTERVAL 30 DAY), TRUE, FALSE, 2),
 
('Happy Hour', 'Descuento en horarios de menor demanda', 'DESCUENTO_PORCENTAJE', 20.0, 
 CURDATE(), DATE_ADD(CURDATE(), INTERVAL 90 DAY), TRUE, FALSE, 3);

-- Actualizar Happy Hour con horarios específicos
UPDATE promocion 
SET hora_inicio = '14:00', 
    hora_fin = '17:00',
    dias_semana = '1,2,3,4,5'
WHERE nombre = 'Happy Hour';

-- Insertar promoción con código
INSERT INTO promocion (nombre, descripcion, tipo, descuento_fijo, fecha_inicio, fecha_fin, 
                       codigo_promocional, requiere_codigo, activa, usos_maximos, prioridad)
VALUES 
('Verano 2025', 'Descuento especial de verano', 'DESCUENTO_FIJO', 20.0,
 CURDATE(), DATE_ADD(CURDATE(), INTERVAL 60 DAY), 
 'VERANO2025', TRUE, TRUE, 100, 5);

COMMIT;
