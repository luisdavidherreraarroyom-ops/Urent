USE PeaceAtHome;
GO

IF COL_LENGTH('dbo.Usuario', 'activo') IS NULL
BEGIN
    ALTER TABLE dbo.Usuario
    ADD activo BIT NOT NULL CONSTRAINT DF_Usuario_Activo DEFAULT 1;
END
GO

UPDATE dbo.Usuario SET activo = 1 WHERE activo IS NULL;
GO