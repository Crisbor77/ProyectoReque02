-- ============================================================
-- SCRIPTS DE MIGRACIÓN - E-Park Mobile
-- Ejecutar UNA SOLA VEZ en la base de datos Azure SQL
-- Proyecto02RequeBD
-- ============================================================

-- ------------------------------------------------------------
-- 1. Agregar coordenadas GPS a la tabla Zonas
--    Requerido para: zonas cercanas, geolocalización (CU-04)
-- ------------------------------------------------------------
IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('Zonas') AND name = 'Latitud')
BEGIN
    ALTER TABLE Zonas ADD Latitud FLOAT NULL;
    PRINT 'Columna Latitud agregada a Zonas';
END

IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('Zonas') AND name = 'Longitud')
BEGIN
    ALTER TABLE Zonas ADD Longitud FLOAT NULL;
    PRINT 'Columna Longitud agregada a Zonas';
END

-- ------------------------------------------------------------
-- 2. Agregar hora de expiración a sesiones de parqueo
--    Requerido para: notificaciones push de vencimiento (CU-14)
--    NOTA: Ajustar el nombre de la tabla si es diferente
-- ------------------------------------------------------------
IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('SesionesParqueo') AND name = 'HoraExpiracion')
BEGIN
    ALTER TABLE SesionesParqueo ADD HoraExpiracion DATETIME NULL;
    PRINT 'Columna HoraExpiracion agregada a SesionesParqueo';
END

IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('SesionesParqueo') AND name = 'Notificado')
BEGIN
    ALTER TABLE SesionesParqueo ADD Notificado BIT DEFAULT 0;
    PRINT 'Columna Notificado agregada a SesionesParqueo';
END

-- ------------------------------------------------------------
-- 3. Tabla para tokens FCM de notificaciones push Android
--    Requerido para: enviar notificaciones a dispositivos (CU-14, CU-16)
-- ------------------------------------------------------------
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name = 'TokensFcm')
BEGIN
    CREATE TABLE TokensFcm (
        TokenFcmId          INT PRIMARY KEY IDENTITY(1,1),
        UsuarioConductorId  INT NOT NULL,
        Token               NVARCHAR(500) NOT NULL,
        FechaRegistro       DATETIME DEFAULT GETDATE(),
        CONSTRAINT FK_TokensFcm_Usuario FOREIGN KEY (UsuarioConductorId)
            REFERENCES UsuariosConductores(UsuarioConductorId)
    );
    PRINT 'Tabla TokensFcm creada';
END

-- ------------------------------------------------------------
-- 4. Verificar que la tabla de multas tenga la columna NumeroEspacio
--    (requerida por la consulta del comprobante en PagoRepository)
--    NOTA: Ajustar el nombre de la tabla si es diferente (Multas / MultasInfraccion)
-- ------------------------------------------------------------
-- Si la tabla de multas se llama diferente, ajustar aquí:
-- ALTER TABLE TuTablaDeMultas ADD NumeroEspacio INT NULL;

-- ------------------------------------------------------------
-- 5. Ejemplo: actualizar coordenadas de zonas existentes
--    (el admin debe ingresar las coordenadas reales desde la app)
--    Este es solo un ejemplo con coordenadas de Costa Rica
-- ------------------------------------------------------------
/*
UPDATE Zonas SET Latitud = 9.9281, Longitud = -84.0907 WHERE ZonaId = 1;  -- San José Centro
UPDATE Zonas SET Latitud = 9.8616, Longitud = -83.9200 WHERE ZonaId = 2;  -- Cartago Centro
*/

-- ------------------------------------------------------------
-- 6. Tabla para historial de cambios de tarifa por zona
--    Requerido para: mostrar historial en GestionTarifasAdmin (CU-Admin)
-- ------------------------------------------------------------
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name = 'HistorialTarifas')
BEGIN
    CREATE TABLE HistorialTarifas (
        HistorialId     INT PRIMARY KEY IDENTITY(1,1),
        ZonaId          INT NOT NULL,
        TarifaAnterior  DECIMAL(10,2) NOT NULL,
        TarifaNueva     DECIMAL(10,2) NOT NULL,
        FechaCambio     DATETIME DEFAULT GETDATE()
    );
    PRINT 'Tabla HistorialTarifas creada';
END

-- ------------------------------------------------------------
-- FIN DEL SCRIPT
-- ============================================================
PRINT 'Migración completada exitosamente';
