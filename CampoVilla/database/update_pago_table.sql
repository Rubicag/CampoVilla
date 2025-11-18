-- Script para agregar columnas transaccion_id y comprobante a la tabla pago
-- Ejecutar este script si las columnas no existen

USE campovilla;

-- Verificar si las columnas ya existen antes de agregarlas
SET @db_name = 'campovilla';
SET @table_name = 'pago';

-- Agregar columna transaccion_id si no existe
SET @column_exists = (
    SELECT COUNT(*)
    FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = @db_name
    AND TABLE_NAME = @table_name
    AND COLUMN_NAME = 'transaccion_id'
);

SET @query = IF(@column_exists = 0,
    'ALTER TABLE pago ADD COLUMN transaccion_id VARCHAR(100) NULL COMMENT ''ID de transacción externa (MercadoPago, etc.)''',
    'SELECT ''La columna transaccion_id ya existe'' AS mensaje'
);

PREPARE stmt FROM @query;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Agregar columna comprobante si no existe
SET @column_exists = (
    SELECT COUNT(*)
    FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = @db_name
    AND TABLE_NAME = @table_name
    AND COLUMN_NAME = 'comprobante'
);

SET @query = IF(@column_exists = 0,
    'ALTER TABLE pago ADD COLUMN comprobante VARCHAR(200) NULL COMMENT ''Ruta del archivo de comprobante de pago''',
    'SELECT ''La columna comprobante ya existe'' AS mensaje'
);

PREPARE stmt FROM @query;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Agregar índice para transaccion_id (útil para búsquedas)
SET @index_exists = (
    SELECT COUNT(*)
    FROM INFORMATION_SCHEMA.STATISTICS
    WHERE TABLE_SCHEMA = @db_name
    AND TABLE_NAME = @table_name
    AND INDEX_NAME = 'idx_transaccion_id'
);

SET @query = IF(@index_exists = 0,
    'ALTER TABLE pago ADD INDEX idx_transaccion_id (transaccion_id)',
    'SELECT ''El índice idx_transaccion_id ya existe'' AS mensaje'
);

PREPARE stmt FROM @query;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Verificar resultado
SELECT 'Estructura de la tabla pago actualizada correctamente' AS resultado;

DESCRIBE pago;
