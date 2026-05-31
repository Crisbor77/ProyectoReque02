CREATE TABLE ZonasParqueo (
    ZonaParqueoId INT IDENTITY(1,1) PRIMARY KEY,
    NombreZona VARCHAR(100) NOT NULL,
    TarifaPorHora DECIMAL(10,2) NOT NULL,
    EstadoActivo BIT DEFAULT 1
);

CREATE TABLE UsuariosConductores (
    UsuarioConductorId INT IDENTITY(1,1) PRIMARY KEY,
    NombreCompleto VARCHAR(150) NOT NULL,
    CorreoElectronico VARCHAR(100) UNIQUE NOT NULL,
    ContrasenaEncriptada VARCHAR(255) NOT NULL,
    FechaRegistro DATETIME DEFAULT GETDATE()
);

CREATE TABLE VehiculosRegistrados (
    VehiculoId INT IDENTITY(1,1) PRIMARY KEY,
    NumeroPlaca VARCHAR(20) UNIQUE NOT NULL,
    MarcaVehiculo VARCHAR(50) NOT NULL,
    ModeloVehiculo VARCHAR(50) NOT NULL,
    UsuarioConductorId INT NOT NULL,
    FOREIGN KEY (UsuarioConductorId) REFERENCES UsuariosConductores(UsuarioConductorId)
);

CREATE TABLE SesionesParqueo (
    SesionParqueoId INT IDENTITY(1,1) PRIMARY KEY,
    UsuarioConductorId INT NOT NULL,
    VehiculoId INT NOT NULL,
    ZonaParqueoId INT NOT NULL,
    FechaHoraInicio DATETIME NOT NULL,
    FechaHoraFin DATETIME,
    MontoTotal DECIMAL(10,2),
    EstadoSesion VARCHAR(20) NOT NULL,
    FOREIGN KEY (UsuarioConductorId) REFERENCES UsuariosConductores(UsuarioConductorId),
    FOREIGN KEY (VehiculoId) REFERENCES VehiculosRegistrados(VehiculoId),
    FOREIGN KEY (ZonaParqueoId) REFERENCES ZonasParqueo(ZonaParqueoId)
);
