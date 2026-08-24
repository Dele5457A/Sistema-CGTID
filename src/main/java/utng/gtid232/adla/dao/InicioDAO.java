package utng.gtid232.adla.dao;

import utng.gtid232.adla.conexion.ConexionBD;
import utng.gtid232.adla.modelo.Inicio;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Clase de acceso a datos para la pantalla de inicio del sistema.
 * 
 * <<fue hecha por Omar Enrique Cano Gómez>>
 */
public class InicioDAO {

    public Inicio obtenerDatos() {
        int totalEquipos = 0;
        int prestamosActivos = 0;
        int stockMinimo = 0;

        String sqlInventario = "SELECT IFNULL(SUM(Cantidad), 0) AS Total FROM Inventario";
        
        String sqlPrestamos = "SELECT COUNT(*) AS Total FROM Prestamo";
        String sqlStockMinimo = "SELECT COUNT(*) AS Total FROM Inventario WHERE Cantidad <= 10";

        try (Connection con = ConexionBD.getInstancia().getConexion();
             Statement stmt = con.createStatement()) {

            try (ResultSet rsInv = stmt.executeQuery(sqlInventario)) {
                if (rsInv.next()) {
                    totalEquipos = rsInv.getInt("Total");
                }
            }

            try (ResultSet rsPrest = stmt.executeQuery(sqlPrestamos)) {
                if (rsPrest.next()) {
                    prestamosActivos = rsPrest.getInt("Total");
                }
            }

            try (ResultSet rsStock = stmt.executeQuery(sqlStockMinimo)) {
                if (rsStock.next()) {
                    stockMinimo = rsStock.getInt("Total");
                }
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener los datos de inicio desde la BD: " + e.getMessage());
        }

        return new Inicio(totalEquipos, prestamosActivos, stockMinimo);
    }
}