USE master;
GO

ALTER DATABASE DB_Gestion SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
GO
DROP DATABASE IF EXISTS DB_Gestion;
GO

CREATE DATABASE DB_Gestion;
GO
USE DB_Gestion;
GO

-- 1. TABLA USUARIO
CREATE TABLE dbo.Usuario ( 
    ID_Usuario INT IDENTITY(1,1) NOT NULL CONSTRAINT PK_ID_Usuario PRIMARY KEY, 
    Nombre VARCHAR(50) NOT NULL, 
    Apellido VARCHAR(50) NOT NULL, 
    Usuario VARCHAR(10) NOT NULL, 
    Correo VARCHAR(50) NOT NULL, 
    Contraseña VARCHAR(60) NOT NULL, 
    Rol VARCHAR(15) NOT NULL,      
    Estado_Usuario VARCHAR(10) NOT NULL, 
    CONSTRAINT CK_Rol_Valido CHECK (Rol IN ('Administrador', 'Usuario'))
);

-- 2. TABLA INVENTARIO
CREATE TABLE dbo.Inventario ( 
    ID_Material CHAR(10) NOT NULL CONSTRAINT PK_ID_Material PRIMARY KEY, 
    Nombre_Material VARCHAR(50) NOT NULL, 
    Categoria VARCHAR(50) NOT NULL, 
    Cantidad INT NOT NULL, 
    Estado CHAR(15) NOT NULL,  
    CONSTRAINT CK_Estado_Valores CHECK (Estado IN ('Disponible', 'En uso', 'Mantenimiento', 'Baja')), 
    CONSTRAINT CK_Categoria_Valores CHECK (Categoria IN ('Consumibles', 'No Consumibles'))
);

-- 3. TABLA PRESTAMO
CREATE TABLE dbo.Prestamo ( 
    ID_Prestamo CHAR(10) NOT NULL CONSTRAINT PK_ID_Prestamo PRIMARY KEY, 
    Usuario_Prestamo VARCHAR(10) NOT NULL, 
    Cantidad_Prestamo INT NOT NULL, 
    Fecha_Prestamo DATE NOT NULL, 
    Fecha_Devolucion DATE NOT NULL, 
    Estado_Prestamo CHAR(10) NOT NULL, 
    ID_Material CHAR(10) NOT NULL, 
    CONSTRAINT CK_EstadoPrestamo CHECK (Estado_Prestamo IN ('Activo', 'Devuelto')), 
    CONSTRAINT FK_ID_Material FOREIGN KEY (ID_Material) REFERENCES dbo.Inventario (ID_Material)
);

-- 4. TABLA REPORTE (Corregida con IDENTITY y campos Hora/Condicion directos)
CREATE TABLE dbo.Reporte ( 
    ID_Reporte INT IDENTITY(1,1) NOT NULL CONSTRAINT PK_ID_Reporte PRIMARY KEY, 
    Detalle_Actividad VARCHAR(100) NOT NULL, 
    Fecha_Registro DATE NOT NULL DEFAULT GETDATE(), 
    Hora TIME NULL,
    Condicion VARCHAR(50) NULL,
    ID_Usuario INT NOT NULL, 
    ID_Prestamo CHAR(10) NOT NULL,  
    ID_Material CHAR(10) NOT NULL,  
    CONSTRAINT FK_ID_Usuario FOREIGN KEY (ID_Usuario) REFERENCES dbo.Usuario (ID_Usuario), 
    CONSTRAINT FK_Reporte_Prestamo FOREIGN KEY (ID_Prestamo) REFERENCES dbo.Prestamo (ID_Prestamo), 
    CONSTRAINT FK_ID_Material_Rep FOREIGN KEY (ID_Material) REFERENCES dbo.Inventario (ID_Material)
);

-- 5. TABLA DESECHO AMBIENTAL
CREATE TABLE dbo.DesechoAmbiental (
    ID_Movimiento INT IDENTITY(1,1) NOT NULL CONSTRAINT PK_ID_Movimiento PRIMARY KEY,
    ID_Material CHAR(10) NOT NULL,
    Tipo_Accion VARCHAR(50) NOT NULL,
    Cantidad_Kg DECIMAL(10,2) NOT NULL,
    Observaciones VARCHAR(255) NULL,
    Fecha_Registro DATE NOT NULL DEFAULT GETDATE(),
    ID_Usuario INT NOT NULL,
    
    CONSTRAINT FK_Desecho_Inventario FOREIGN KEY (ID_Material) REFERENCES dbo.Inventario (ID_Material),
    CONSTRAINT FK_Desecho_Usuario FOREIGN KEY (ID_Usuario) REFERENCES dbo.Usuario (ID_Usuario),
    CONSTRAINT CK_TipoAccion_Valores CHECK (Tipo_Accion IN ('Baja Definitiva (Daño)', 'Reciclaje de Componentes', 'Envío a Confinamiento'))
);
GO

-- CONSULTA CORREGIDA PARA EL KARDEX EN FXML
SELECT 
    d.ID_Movimiento AS [ID Mov.],
    RTRIM(d.ID_Material) AS [Código],
    i.Nombre_Material AS [Nombre Equipo],
    d.Tipo_Accion AS [Acción],
    d.Cantidad_Kg AS [Cantidad (kg)],
    d.Fecha_Registro AS [Fecha],
    i.Categoria AS [Consumible]
FROM dbo.DesechoAmbiental d
INNER JOIN dbo.Inventario i ON RTRIM(d.ID_Material) = RTRIM(i.ID_Material);
GO
   
select *
from dbo.Usuario