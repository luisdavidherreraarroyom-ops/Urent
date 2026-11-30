-- =====================================================================
-- 04_alojamientos.sql
-- Urent: universidad cercana, tipos de alojamiento y estados en Propiedad
-- Se puede ejecutar varias veces sin errores. Ejecutar DESPUES de 03.
-- =====================================================================
USE PeaceAtHome;
GO

-- 1. Agregar columna id_universidad (universidad cercana al alojamiento)
IF COL_LENGTH('Propiedad', 'id_universidad') IS NULL
    ALTER TABLE Propiedad ADD id_universidad INT NULL;
GO

IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = 'FK_Propiedad_Universidad')
    ALTER TABLE Propiedad ADD CONSTRAINT FK_Propiedad_Universidad
        FOREIGN KEY (id_universidad) REFERENCES Universidad(id_universidad);
GO

-- 2. Normalizar valores antiguos de tipo y estado (si existieran registros previos)
UPDATE Propiedad
SET tipo = 'Apartaestudio'
WHERE tipo IS NULL OR tipo NOT IN ('Habitación', 'Apartaestudio', 'Compartido');

UPDATE Propiedad
SET estado = 'Disponible'
WHERE estado IS NULL OR estado NOT IN ('Disponible', 'Arrendado', 'Retirado');
GO

-- 3. Valores por defecto y restricciones para tipo y estado
IF NOT EXISTS (SELECT 1 FROM sys.default_constraints WHERE name = 'DF_Propiedad_estado')
    ALTER TABLE Propiedad ADD CONSTRAINT DF_Propiedad_estado DEFAULT 'Disponible' FOR estado;

IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = 'CK_Propiedad_tipo')
    ALTER TABLE Propiedad ADD CONSTRAINT CK_Propiedad_tipo
        CHECK (tipo IN ('Habitación', 'Apartaestudio', 'Compartido'));

IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = 'CK_Propiedad_estado')
    ALTER TABLE Propiedad ADD CONSTRAINT CK_Propiedad_estado
        CHECK (estado IN ('Disponible', 'Arrendado', 'Retirado'));
GO

-- 4. Verificacion
SELECT COLUMN_NAME, DATA_TYPE, IS_NULLABLE
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_NAME = 'Propiedad';
GO