mvn clean javafx:run
# Video 
https://youtu.be/NBwQ2SqhkK0
# Sistema de Gestión de Préstamos y Material del área de soporte técnico CGTID

Sistema de escritorio desarrollado en **JavaFX** y **Maven**, diseñado para la administración integral de inventarios, control de préstamos de equipo, gestión ambiental/kardex, administración de cuentas de usuario con diferentes niveles de privilegios y generación de reportes en Excel.
Grupo: GTID-232
---
## Integrantes
Omar Enrique Cano Gómez 
Número de Control: 1225100305 

Ángel Daniel Landeros Arredondo 
Número de Control: 1225100353 

Alan Palomino Mares 
Número de Control: 1225100350 

Daniel Delgado Torres  
Número de Control: 1225100294 

Ruben José Quintero Carrillo 
Número de Control: 1225100369

##  Planteamiento del Problema Real

En el área de soporte técnico del **Centro Global de Tecnologías de la Información (CGTID)**, las actividades de administración de inventarios, control de préstamos de herramientas y equipos tecnológicos solían llevarse a cabo mediante métodos manuales o registros dispersos (hojas de cálculo sin control centralizado y bitácoras en papel). 

Esta situación generaba problemáticas críticas como:
* **Falta de trazabilidad:** Dificultad para conocer en tiempo real qué usuario tiene asignado un equipo específico o el historial de préstamos.
* **Pérdida de material:** Inexistencia de un mecanismo de validación estricta y control de existencias en el inventario.
* **Vulnerabilidad en accesos:** Cuentas de usuario sin un esquema de autenticación seguro ni control diferenciado de privilegios (SuperUsuario vs. Operador).
* **Ausencia de reportes formales:** Retrasos en la recopilación de datos para auditorías o informes institucionales en formatos estandarizados ( Excel).

Para resolver esta problemática, se desarrolló este sistema de escritorio centralizado que automatiza los procesos, asegura la integridad de los datos mediante una base de datos relacional y aplica encriptación en las credenciales de acceso.

## Características del Sistema

- **Módulo de Inicio de Sesión y Registro:** Autenticación segura con encriptación BCrypt, control de visibilidad de contraseñas y validación de unicidad.
- **Control de Inventario:** Monitoreo y administración de stock de materiales y equipos.
- **Gestión de Préstamos:** Registro y seguimiento de asignaciones de equipo a usuarios.
- **Módulo Ambiental / Kardex:** Control y registro de movimientos de desecho ambiental y gestión de materiales.
- **Administración de Usuarios (SuperUsuario):** Panel exclusivo para cambiar roles, activar/inactivar cuentas y eliminar registros con protección de cuentas críticas (`admin`).
- **Generación de Reportes Excel:** Exportación dinámica de datos institucionales mediante iText y Apache POI.

---

## Tecnologías y Herramientas

- **Lenguaje:** Java (JDK 17 o superior)
- **Interfaz Gráfica:** JavaFX (FXML / CSS)
- **Gestor de Dependencias:** Maven
- **Base de Datos:** SQL Server / PostgreSQL / SQLite
- **Control de Versiones:** Git y GitHub
- **IDE Recomendado:** Visual Studio Code / IntelliJ IDEA

---

## Estructura del Proyecto

```text
Sistema-CGTID-main/
│
├── .github/
├── .vscode/
├── src/main/java/utng/gtid232/adla/
│   ├── conexion/       # Configuración de la conexión a la base de datos
│   ├── controlador/    # Controladores de vistas JavaFX (DesechoAmbiental, Inventario, Prestamos, Usuarios, etc.)
│   ├── dao/            # Clases de acceso a datos (DAOs)
│   ├── modelo/         # Clases POJO (Entidades y Reportes)
│   ├── util/           # Utilidades ( Generador de Excel con Apache POI, etc.)
│   ├── App.java        # Clase principal de ejecución
│   ├── Application.java
│   └── Main.java       # Lanzador principal de la aplicación
│
├── src/main/resources/ # Archivos FXML, hojas de estilo CSS y recursos gráficos (IMG)
├── ConexionDB.sql      # Scripts de configuración de base de datos
├── pom.xml             # Configuración de dependencias de Maven
└── README.md           # Documentación del proyecto
