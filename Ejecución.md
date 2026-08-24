========================================================================
GUÍA DE INSTALACIÓN Y EJECUCIÓN - SISTEMA DE GESTIÓN CGTID
========================================================================

Existen dos formas de poner en marcha el sistema: mediante la versión 
portable (.exe) o desde el código fuente con Maven (Modo Desarrollador).


------------------------------------------------------------------------
OPCIÓN A: EJECUCIÓN DIRECTA (VERSIÓN PORTABLE .EXE)
------------------------------------------------------------------------
Si dispones del paquete compilado portable:
1. Descomprime el archivo o carpeta portable en tu equipo.
2. Navega a la ruta del directorio principal:
   ...\Sistema-CGTID-main-portable\Sistema-CGTID-main\app_principal\SistemaCGTID\
   ![alt text](image.png)
3. Ejecuta directamente el archivo "SistemaCGTID.exe" ubicado en la raíz 
   de esa carpeta para iniciar la interfaz gráfica de inmediato.

   O bien, puedes iniciar el sistema directamente desde el acceso directo:
   ![alt text](image-1.png)


------------------------------------------------------------------------
OPCIÓN B: MODO DESARROLLADOR (CÓDIGO FUENTE CON MAVEN Y JAVAFX)
------------------------------------------------------------------------

PRERREQUISITOS:
- Java JDK 17 o superior instalado en el equipo.
- Apache Maven configurado en las variables de entorno.
- Un manejador de base de datos relacional compatible (SQL Server o PostgreSQL).

PASOS DE INSTALACIÓN:

1. Clonar o descargar el repositorio en tu equipo local.

2. Configurar la Base de Datos:
   - Abre tu gestor de base de datos (SQL Server o PostgreSQL).
   - Ejecuta el script provisto en el archivo "ConexionDB.sql" (ubicado en 
     la raíz del proyecto) para crear la estructura de tablas y las 
     relaciones iniciales. 
   - *Nota de restablecimiento:* Si en algún momento necesitas borrar los 
     datos y comenzar completamente desde cero, basta con volver a ejecutar 
     este script de limpieza y creación en tu base de datos.
   - Verifica los parámetros de conexión en la clase correspondiente dentro 
     del paquete "utng.gtid232.adla.conexion".

3. Compilar y Ejecutar el Proyecto:
   - Abre una terminal en la carpeta raíz del proyecto (donde se encuentra 
     el archivo "pom.xml").
   - Ejecuta el siguiente comando de Maven para compilar las dependencias 
     y lanzar la aplicación JavaFX:
     
     mvn clean javafx:run
     ![alt text](image-2.png)
========================================================================