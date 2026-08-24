package utng.gtid232.adla.conexion;

import java.io.File;
import java.net.URISyntaxException;
import java.security.CodeSource;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/*
 * Conexión a base de datos EMBEBIDA (SQLite).
 */
public class ConexionBD {
    private static ConexionBD instancia;

    private static final String NOMBRE_ARCHIVO_BD = "sistema_cgtid.db";
    private static final String URL = "jdbc:sqlite:" + rutaArchivoBD();

    private Connection conexion;

    private ConexionBD() throws SQLException {
        this.conexion = DriverManager.getConnection(URL);
        try (Statement stmt = this.conexion.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        inicializarEsquema(this.conexion);
    }

    public static synchronized ConexionBD getInstancia() throws SQLException {
        if (instancia == null || instancia.conexion == null || instancia.conexion.isClosed()) {
            instancia = new ConexionBD();
        } else {
            // Asegurar que las llaves foráneas estén activas en la conexión existente
            try (Statement stmt = instancia.conexion.createStatement()) {
                stmt.execute("PRAGMA foreign_keys = ON;");
            }
        }
        return instancia;
    }

    public static Connection getConexion() throws SQLException {
        return getInstancia().conexion;
    }

    public static void cerrar() {
        try {
            if (instancia != null && instancia.conexion != null && !instancia.conexion.isClosed()) {
                instancia.conexion.close();
                System.out.println("Conexión a la base de datos cerrada exitosamente.");
            }
        } catch (SQLException e) {
            System.out.println("Error al cerrar conexión: " + e.getMessage());
        }
    }

    private static String rutaArchivoBD() {
        try {
            CodeSource codeSource = ConexionBD.class.getProtectionDomain().getCodeSource();
            if (codeSource != null) {
                File jarFile = new File(codeSource.getLocation().toURI());
                File carpeta = jarFile.isFile() ? jarFile.getParentFile() : jarFile;
                if (carpeta != null) {
                    return new File(carpeta, NOMBRE_ARCHIVO_BD).getAbsolutePath();
                }
            }
        } catch (URISyntaxException | SecurityException e) {
            System.err.println("No se pudo determinar la carpeta del .jar, se usará la carpeta actual: " + e.getMessage());
        }
        return NOMBRE_ARCHIVO_BD;
    }

    private static void inicializarEsquema(Connection con) throws SQLException {
        try (Statement stmt = con.createStatement()) {

            stmt.execute("CREATE TABLE IF NOT EXISTS Usuario (" +
                    "ID_Usuario INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "Nombre TEXT NOT NULL, " +
                    "Apellido TEXT, " +
                    "Usuario TEXT NOT NULL UNIQUE, " +
                    "Correo TEXT, " +
                    "Contraseña TEXT NOT NULL, " +
                    "Rol TEXT NOT NULL CHECK (Rol IN ('Administrador','Usuario')), " +
                    "Estado_Usuario TEXT NOT NULL DEFAULT 'Activo'" +
                    ");");

            stmt.execute("CREATE TABLE IF NOT EXISTS Inventario (" +
                    "ID_Material TEXT PRIMARY KEY, " +
                    "Nombre_Material TEXT NOT NULL, " +
                    "Categoria TEXT NOT NULL CHECK (Categoria IN ('Consumibles','No Consumibles')), " +
                    "Cantidad INTEGER NOT NULL, " +
                    "Estado TEXT NOT NULL CHECK (Estado IN ('Disponible','En uso','Mantenimiento','Baja'))" +
                    ");");

            stmt.execute("CREATE TABLE IF NOT EXISTS Prestamo (" +
                    "ID_Prestamo TEXT PRIMARY KEY, " +
                    "Usuario_Prestamo TEXT NOT NULL, " +
                    "Cantidad_Prestamo INTEGER NOT NULL, " +
                    "Fecha_Prestamo DATE NOT NULL, " +
                    "Fecha_Devolucion DATE, " +
                    "Estado_Prestamo TEXT NOT NULL CHECK (Estado_Prestamo IN ('Activo','Devuelto')), " +
                    "ID_Material TEXT NOT NULL, " +
                    "Condicion_Devolucion TEXT, " +
                    "FOREIGN KEY (ID_Material) REFERENCES Inventario (ID_Material)" +
                    ");");

            try {
                stmt.execute("ALTER TABLE Prestamo ADD COLUMN Condicion_Devolucion TEXT;");
            } catch (SQLException yaExiste) {
                // La columna ya existe
            }

            stmt.execute("CREATE TABLE IF NOT EXISTS Reporte (" +
                    "ID_Reporte INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "Detalle_Actividad TEXT NOT NULL, " +
                    "Fecha_Registro DATE NOT NULL, " +
                    "ID_Usuario INTEGER NOT NULL, " +
                    "ID_Prestamo TEXT NOT NULL, " +
                    "ID_Material TEXT NOT NULL, " +
                    "FOREIGN KEY (ID_Usuario) REFERENCES Usuario (ID_Usuario), " +
                    "FOREIGN KEY (ID_Prestamo) REFERENCES Prestamo (ID_Prestamo), " +
                    "FOREIGN KEY (ID_Material) REFERENCES Inventario (ID_Material)" +
                    ");");

            // NUEVA TABLA PARA DESECHOS AMBIENTALES
            stmt.execute("CREATE TABLE IF NOT EXISTS DesechoAmbiental (" +
                    "ID_Movimiento INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "ID_Material TEXT NOT NULL, " +
                    "Tipo_Accion TEXT NOT NULL CHECK (Tipo_Accion IN ('Baja Definitiva (Daño)','Reciclaje de Componentes','Envío a Confinamiento')), " +
                    "Cantidad_Kg REAL NOT NULL, " +
                    "Observaciones TEXT, " +
                    "Fecha_Registro DATE NOT NULL DEFAULT CURRENT_DATE, " +
                    "ID_Usuario INTEGER NOT NULL, " +
                    "FOREIGN KEY (ID_Material) REFERENCES Inventario (ID_Material), " +
                    "FOREIGN KEY (ID_Usuario) REFERENCES Usuario (ID_Usuario)" +
                    ");");
        }
    }

    public static void main(String[] args) {
        try {
            System.out.println("Probando conexión a la base de datos embebida (SQLite)...");
            Connection con = ConexionBD.getConexion();
            if (con != null && !con.isClosed()) {
                System.out.println("¡CONEXIÓN EXITOSA! Archivo de base de datos: " + rutaArchivoBD());
            }
            ConexionBD.cerrar();
        } catch (SQLException e) {
            System.err.println("Error en la conexión: " + e.getMessage());
            e.printStackTrace();
        }
    }
}