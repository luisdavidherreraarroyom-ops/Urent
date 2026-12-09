USE PeaceAtHome;
GO

IF OBJECT_ID('dbo.RespuestasConvivencia', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.RespuestasConvivencia (
        id_respuesta INT IDENTITY(1,1) PRIMARY KEY,
        id_usuario INT NOT NULL UNIQUE,
        p1_horarios INT NOT NULL CHECK (p1_horarios BETWEEN 1 AND 5),
        p2_orden INT NOT NULL CHECK (p2_orden BETWEEN 1 AND 5),
        p3_visitas INT NOT NULL CHECK (p3_visitas BETWEEN 1 AND 5),
        p4_mascotas INT NOT NULL CHECK (p4_mascotas BETWEEN 1 AND 5),
        p5_fumar INT NOT NULL CHECK (p5_fumar BETWEEN 1 AND 5),
        fecha_actualizacion DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
        CONSTRAINT FK_RespuestasConvivencia_Usuario
            FOREIGN KEY (id_usuario) REFERENCES dbo.Usuario(id_usuario)
            ON DELETE CASCADE
    );
END
GO