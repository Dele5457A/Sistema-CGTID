package utng.gtid232.adla.dao;

import utng.gtid232.adla.conexion.ConexionBD;
import utng.gtid232.adla.modelo.Reporte;
import utng.gtid232.adla.modelo.SesionUsuario;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase de acceso a datos (DAO) para la gestión de reportes de actividad.
 * Se encarga de consultar y combinar la información del inventario y los préstamos 
 * para generar las vistas de reportes en la interfaz del sistema.
 * 
 * <<fue hecha por Alan Palomino Mares>>
 */
public class ReporteDAO {

    /*
     * Obtiene y combina los registros tanto de inventario como de préstamos 
     * para llenar la tabla principal de reportes de actividad en la interfaz
     */
    public List<Reporte> obtenerReportesActividad() {
        List<Reporte> lista = new ArrayList<>();
        lista.addAll(obtenerInventarioParaReporte());
        lista.addAll(obtenerPrestamosParaReporte());
        return lista;
    }

    /*
     * Consulta los registros de la tabla Inventario en la base de datos y los 
     * transforma en objetos de tipo Reporte asociando su estado/condición actual
     */
    public List<Reporte> obtenerInventarioParaReporte() {
        List<Reporte> lista = new ArrayList<>();
        String sql = "SELECT ID_Material, Nombre_Material, Categoria, Estado FROM Inventario";
        
        String usuarioActivo = SesionUsuario.getUsuarioActual();
        String responsable = (usuarioActivo != null && !usuarioActivo.isEmpty()) ? usuarioActivo : "Sistema";
        String fechaActual = LocalDate.now().toString();
        String horaActual = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));

        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String id = rs.getString("ID_Material") != null ? rs.getString("ID_Material").trim() : "";
                String nombre = rs.getString("Nombre_Material") != null ? rs.getString("Nombre_Material").trim() : "";
                String categoria = rs.getString("Categoria") != null ? rs.getString("Categoria").trim() : "";
                String condicion = rs.getString("Estado") != null ? rs.getString("Estado").trim() : "Disponible";
                
                String detalle = "Inv: " + nombre + " [" + categoria + "]";
                
                lista.add(new Reporte(id, detalle, fechaActual, horaActual, condicion, responsable));
            }
        } catch (SQLException e) { 
            e.printStackTrace(); 
        }
        return lista;
    }

    /*
     * Consulta los registros de la tabla Prestamo en la base de datos y los 
     * mapea a objetos de tipo Reporte extrayendo la fecha y estado del préstamo
     */
    public List<Reporte> obtenerPrestamosParaReporte() {
        List<Reporte> lista = new ArrayList<>();
        String sql = "SELECT ID_Prestamo, ID_Material, Estado_Prestamo, Fecha_Prestamo FROM Prestamo";
        
        String usuarioActivo = SesionUsuario.getUsuarioActual();
        String responsable = (usuarioActivo != null && !usuarioActivo.isEmpty()) ? usuarioActivo : "Sistema";
        String horaActual = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));

        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String id = "PREST-" + (rs.getString("ID_Prestamo") != null ? rs.getString("ID_Prestamo").trim() : "");
                String idMaterial = rs.getString("ID_Material") != null ? rs.getString("ID_Material").trim() : "";
                String estado = rs.getString("Estado_Prestamo") != null ? rs.getString("Estado_Prestamo").trim() : "Activo";
                
                String detalle = "Préstamo Material ID: " + idMaterial;
                String fecha = rs.getDate("Fecha_Prestamo") != null ? rs.getDate("Fecha_Prestamo").toString() : "";
                
                lista.add(new Reporte(id, detalle, fecha, horaActual, estado, responsable));
            }
        } catch (SQLException e) { 
            e.printStackTrace(); 
        }
        return lista;
    }
}